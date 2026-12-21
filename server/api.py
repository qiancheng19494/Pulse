import hashlib, hmac, json, os, re, secrets, sqlite3, sys, time
from http.server import HTTPServer, BaseHTTPRequestHandler
from contextlib import closing
DB=os.getenv('PULSE_DB','pulse.db')
def init():
    with closing(sqlite3.connect(DB)) as c:
        c.executescript("""
        CREATE TABLE IF NOT EXISTS goals(a TEXT,b TEXT,week INTEGER,issuer TEXT,target INTEGER,accepted INTEGER,ref TEXT,PRIMARY KEY(a,b));
        CREATE TABLE IF NOT EXISTS weekly(sender TEXT,recipient TEXT,week INTEGER,days INTEGER,cheer INTEGER DEFAULT 0,PRIMARY KEY(sender,recipient));
        CREATE TABLE IF NOT EXISTS invites(owner TEXT PRIMARY KEY, digest BLOB UNIQUE, expires INTEGER);
        CREATE TABLE IF NOT EXISTS pairs(a TEXT,b TEXT,PRIMARY KEY(a,b));
        CREATE TABLE IF NOT EXISTS cards(sender TEXT,recipient TEXT,body TEXT,expires INTEGER,PRIMARY KEY(sender,recipient));
        CREATE TABLE IF NOT EXISTS users(name TEXT PRIMARY KEY,salt BLOB,pw BLOB,admin INTEGER DEFAULT 0,rev INTEGER DEFAULT 0,blob TEXT);
        CREATE TABLE IF NOT EXISTS sessions(id BLOB PRIMARY KEY,name TEXT,expires INTEGER);
        CREATE TABLE IF NOT EXISTS emails(name TEXT PRIMARY KEY,address TEXT UNIQUE NOT NULL);
        CREATE TABLE IF NOT EXISTS verification(dest BLOB PRIMARY KEY,name TEXT,kind TEXT,proof BLOB,expires INTEGER,tries INTEGER);
        CREATE TABLE IF NOT EXISTS notes(id INTEGER PRIMARY KEY,name TEXT,msg TEXT,done INTEGER DEFAULT 0);
        """)
def require(cond,msg='请求格式错误'):
    if not cond: raise ValueError(msg)
def secret(p,s):
    return hashlib.pbkdf2_hmac('sha256',p.encode(),s,600000)
# Email identities are optional. Older clients continue to use username login.
def mail_ready():
    return all(os.getenv('PULSE_'+k) for k in ('SMTP_HOST','SMTP_USER','SMTP_PASSWORD','MAIL_FROM')) and len(os.getenv('PULSE_OTP_SECRET',''))>=32

def send_code(address,code,kind):
    import smtplib,ssl
    from email.message import EmailMessage
    msg=EmailMessage()
    msg['From']=os.environ['PULSE_MAIL_FROM']
    msg['To']=address
    msg['Subject']='律动 Pulse 验证码'
    title={'signup':'注册','bind':'绑定邮箱','reset':'重置登录密码'}[kind]
    msg.set_content(f'你正在申请{title}，验证码为 {code}，10 分钟内有效。请勿转发。若不是你本人操作，请忽略。')
    with smtplib.SMTP_SSL(os.environ['PULSE_SMTP_HOST'],int(os.getenv('PULSE_SMTP_PORT','465')),timeout=8,context=ssl.create_default_context()) as smtp:
        smtp.login(os.environ['PULSE_SMTP_USER'],os.environ['PULSE_SMTP_PASSWORD'])
        smtp.send_message(msg)

def mail_action(c,d,token,now):
    q=c.execute
    op=d.get('op')
    if op=='status':return dict(enabled=mail_ready())
    require(mail_ready(),'邮箱服务未配置，请使用用户名登录')
    name,address,kind=d.get('name'),d.get('email'),d.get('kind')
    require(isinstance(name,str) and re.fullmatch('[a-z0-9_]{4,24}',name))
    require(isinstance(address,str) and len(address)<=254 and re.fullmatch(r'[a-z0-9_+.-]{1,64}@[a-z0-9.-]+\.[a-z]{2,63}',address))
    require(kind in ('signup','bind','reset') and op in ('request','verify'))
    if kind=='bind':
        sid=hashlib.sha256(token.encode()).digest()
        require(q('select 1 from sessions where id=? and name=?',(sid,name)).fetchone(),'请重新登录')
    key=os.environ['PULSE_OTP_SECRET'].encode()
    def digest(value):
        return hmac.digest(key,value.encode(),'sha256')
    dest=digest('address:'+address)
    q('delete from verification where expires<=?',(now,))
    if op=='request':
        prior=q('select expires from verification where dest=?',(dest,)).fetchone()
        require(not prior or prior[0]<=now+540,'请等一分钟再请求验证码')
        code='%06d'%secrets.randbelow(1000000)
        proof=digest('|'.join([kind,name,address,code]))
        match=q('select 1 from emails where name=? and address=?',(name,address)).fetchone()
        # Give the same response for an unknown username/email pair.
        if kind!='reset' or match:
            try:send_code(address,code,kind)
            except Exception:raise ValueError('验证码暂时无法发送，请稍后再试') from None
            q('insert or replace into verification values(?,?,?,?,?,?)',(dest,name,kind,proof,now+600,5))
        return dict(requested=True)
    code,pw=d.get('code'),d.get('password')
    require(isinstance(code,str) and re.fullmatch('[0-9]{6}',code))
    require(isinstance(pw,str) and 10<=len(pw)<=100)
    row=q('select proof,tries from verification where dest=? and name=? and kind=?',(dest,name,kind)).fetchone()
    error='验证码无效或已过期'
    require(row and row[1]>0,error)
    if not hmac.compare_digest(row[0],digest('|'.join([kind,name,address,code]))):
        q('update verification set tries=tries-1 where dest=?',(dest,))
        c.commit() # Failed attempts must survive the error response.
        raise ValueError(error)
    if kind=='reset':
        require(q('select 1 from emails where name=? and address=?',(name,address)).fetchone(),error)
        salt=secrets.token_bytes(16)
        q('update users set salt=?, pw=? where name=?',(salt,secret(pw,salt),name))
        q('delete from sessions where name=?',(name,))
    else:
        if kind=='signup':
            require(q('select count(*) from users').fetchone()[0]<150,'公测名额已满')
            salt=secrets.token_bytes(16)
            require(q('insert or ignore into users(name,salt,pw) values(?,?,?)',(name,salt,secret(pw,salt))).rowcount,'用户名已占用')
        else:
            u=q('select salt,pw from users where name=?',(name,)).fetchone()
            require(u and hmac.compare_digest(secret(pw,u[0]),u[1]),'登录密码不正确')
        require(q('insert or ignore into emails values(?,?)',(name,address)).rowcount,'账户或邮箱已经绑定')
    q('delete from verification where name=? or dest=?',(name,dest))
    return dict(verified=True)

def process(action,d,token):
    now=int(time.time())
    require(isinstance(d,dict))
    with closing(sqlite3.connect(DB)) as c,c:
        q=c.execute
        q('delete from sessions where expires<=?',(now,))
        if action=='mail':return mail_action(c,d,token,now)
        if action in ('register','login'):
            name,p=d.get('name'),d.get('password')
            require(isinstance(name,str) and re.fullmatch('[a-z0-9_]{4,24}',name) and isinstance(p,str) and 10<=len(p)<=100)
            if action=='register':
                require(q('select count(*) from users').fetchone()[0]<150,'公测名额已满')
                salt=secrets.token_bytes(16)
                require(q('insert or ignore into users(name,salt,pw) values(?,?,?)',(name,salt,secret(p,salt))).rowcount,'用户名已占用')
            u=q('select salt,pw,admin,rev from users where name=?',(name,)).fetchone()
            check=secret(p,u[0] if u else bytes(16))
            require(u and hmac.compare_digest(check,u[1]),'用户名或密码不正确')
            t=secrets.token_urlsafe(32)
            q('insert into sessions values(?,?,?)',(hashlib.sha256(t.encode()).digest(),name,now+7200))
            return dict(token=t,admin=bool(u[2]),rev=u[3],saved=bool(q('select blob is not null from users where name=?',(name,)).fetchone()[0]))
        sid=hashlib.sha256(token.encode()).digest()
        u=q('select name,admin,rev from users join sessions using(name) where id=?',(sid,)).fetchone()
        require(u,'请重新登录')
        name,admin,rev=u
        if action=='logout': q('delete from sessions where id=?',(sid,))
        elif action=='manage':
            op=d.get('op')
            count=q('select count(*) from sessions where name=?',(name,)).fetchone()[0]
            if op=='status':
                return dict(count=count,rev=rev,saved=q('select blob is not null from users where name=?',(name,)).fetchone()[0]==1)
            require(op in ('others','clear','erase') and d.get('name')==name)
            password=d.get('password')
            require(isinstance(password,str) and 10<=len(password)<=100)
            salt,stored=q('select salt,pw from users where name=?',(name,)).fetchone()
            require(hmac.compare_digest(secret(password,salt),stored),'登录密码不正确')
            if op=='others':
                q('delete from sessions where name=? and id<>?',(name,sid))
                return dict(count=1)
            require(type(d.get('rev'))==int and d['rev']==rev,'云端版本已变化，请刷新后确认')
            if op=='clear':
                require(q('update users set blob=NULL,rev=rev+1 where name=? and blob is not null',(name,)).rowcount,'没有可删除的快照')
                return dict(rev=rev+1)
            require(d.get('confirm')=='注销 '+name,'请核对注销确认文字')
            require(not admin or q('select count(*) from users where admin=1').fetchone()[0]>1,'请先移交唯一管理员权限')
            for table in ('weekly','cards'):
                q('delete from '+table+' where sender=? or recipient=?',(name,name))
            for table in ('pairs','goals'):
                q('delete from '+table+' where a=? or b=?',(name,name))
            q('delete from invites where owner=?',(name,))
            for table in ('notes','sessions','emails','verification','users'):
                q('delete from '+table+' where name=?',(name,))
            return dict(erased=True)
        elif action=='get':
            return dict(rev=rev,blob=q('select blob from users where name=?',(name,)).fetchone()[0])
        elif action=='put':
            require(d.get('rev')==rev,'云端已有新版本，请先备份本机，再重新登录并核对')
            b=d.get('blob')
            require(isinstance(b,str) and len(b)<=7200000 and b.isascii())
            a=json.loads(b)
            require(isinstance(a,dict) and a.get('format')=='Pulse13' and set(a)=={'format','data','iv','salt'})
            for k in ['data','iv','salt']:
                require(isinstance(a[k],str) and re.fullmatch('[a-zA-Z0-9+/]+=*',a[k]))
            q('update users set rev=rev+1,blob=? where name=?',(b,name))
            return dict(rev=rev+1)
        elif action=='note':
            msg=d.get('text')
            require(isinstance(msg,str) and 0<len(msg.strip())<=500,'请输入反馈')
            require(q('select count(*) from notes where name=? and done=0',(name,)).fetchone()[0]<10,'待处理反馈过多')
            q('insert into notes(name,msg) values(?,?)',(name,msg))
        elif action=='partners':
            op=d.get('op')
            q('delete from invites where expires<=?',(now,))
            q('delete from cards where expires<=?',(now,))
            def peers(person):
                return [b if a==person else a for a,b in q('select a,b from pairs where a=? or b=?',(person,person))]
            # Weeks start on Monday in Shanghai. Only the selected recipient can see a shared score.
            week=(now+28800-345600)//604800
            q('delete from weekly where week<>?',(week,))
            q('delete from goals where week<>?',(week,))
            if op=='board':
                goals={b if a==name else a:dict(target=t,accepted=bool(active),sent=owner==name,ref=ref)
                       for a,b,t,active,owner,ref in q('select a,b,target,accepted,issuer,ref from goals where a=? or b=?',(name,name))}
                scores={a:(b,bool(c1)) for a,b,c1 in q('select sender,days,cheer from weekly where recipient=?',(name,))}
                sent={a:(b,bool(c1)) for a,b,c1 in q('select recipient,days,cheer from weekly where sender=?',(name,))}
                return dict(week=week,rows=[dict(name=x,goal=goals.get(x),score=scores.get(x),mine=sent.get(x)) for x in sorted(peers(name))])
            if op=='list':
                shared=dict(q('select sender,body from cards where recipient=?',(name,)))
                sent=dict(q('select recipient,body from cards where sender=?',(name,)))
                return dict(friends=[dict(name=x,inbox=json.loads(shared.get(x,'null')),sent=json.loads(sent.get(x,'null'))) for x in sorted(peers(name))])
            if op=='cancel':
                q('delete from invites where owner=?',(name,))
                return {}
            if op=='invite':
                require(len(peers(name))<20,'搭子已满')
                code=secrets.token_hex(6)
                q('insert or replace into invites values(?,?,?)',(name,hashlib.sha256(code.encode()).digest(),now+600))
                return dict(code=code)
            if op in ('lookup','join'):
                code=d.get('code')
                require(isinstance(code,str) and re.fullmatch('[0-9a-f]{12}',code))
                row=q('select owner from invites where digest=?',(hashlib.sha256(code.encode()).digest(),)).fetchone()
                require(row and row[0]!=name,'无效或过期的邀请码')
                friend=row[0]
                require(friend not in peers(name) and max(len(peers(name)),len(peers(friend)))<20,'已配对或人数已满')
                if op=='lookup':return dict(name=friend)
                require(friend==d.get('friend'))
                q('insert into pairs values(?,?)',tuple(sorted([name,friend])))
                q('delete from invites where owner=?',(friend,))
                return {}
            friend=d.get('friend')
            require(friend in peers(name),'尚未配对')
            pair=tuple(sorted((name,friend)))
            if op in ('goal','acceptGoal','endGoal'):
                require(d.get('week')==week,'已跨周，请刷新')
                if op=='goal':
                    target=d.get('target')
                    require(type(target)==int and 1<=target<=7)
                    require(q('insert or ignore into goals values(?,?,?,?,?,0,?)',(*pair,week,name,target,secrets.token_hex(8))).rowcount,'已有挑战，请先刷新')
                else:
                    ref=d.get('ref')
                    require(isinstance(ref,str) and len(ref)==16)
                    if op=='acceptGoal':
                        require(q('update goals set accepted=1 where a=? and b=? and ref=? and issuer<>? and accepted=0',(*pair,ref,name)).rowcount,'邀请已失效')
                    else:
                        require(q('delete from goals where a=? and b=? and ref=?',(*pair,ref)).rowcount,'挑战已失效')
                return {}
            if op in ('publish','unpublish','cheer'):
                require(d.get('week')==week,'周榜已刷新，请重新打开')
                if op=='publish':
                    days=d.get('days')
                    require(type(days)==int and 0<=days<=1+((now+28800-345600)%604800)//86400)
                    require(set(d)=={'week','friend','days','op'})
                    q('insert into weekly(sender,recipient,week,days) values(?,?,?,?) on conflict(sender,recipient) do update set days=excluded.days',(name,friend,week,days))
                elif op=='unpublish':
                    q('delete from weekly where sender=? and recipient=?',(name,friend))
                else:
                    require(type(d.get('value'))==bool)
                    require(q('update weekly set cheer=? where sender=? and recipient=?',(int(d['value']),friend,name)).rowcount,'对方已撤回成绩')
                return {}
            if op=='remove':
                q('delete from goals where a=? and b=?',pair)
                q('delete from weekly where (sender=? and recipient=?) or (sender=? and recipient=?)',(name,friend,friend,name))
                q('delete from pairs where a=? and b=?',tuple(sorted([name,friend])))
                q('delete from cards where (sender=? and recipient=?) or (sender=? and recipient=?)',(name,friend,friend,name))
            elif op=='withdraw':
                q('delete from cards where sender=? and recipient=?',(name,friend))
            elif op=='send':
                c1=d.get('card')
                require(isinstance(c1,dict) and set(c1)=={'ids','sets','seconds'})
                ids=c1['ids']
                require(isinstance(ids,list) and 1<=len(ids)<=25 and all(type(i)==int and 0<=i<580 for i in ids) and len(set(ids))==len(ids))
                require(type(c1['sets'])==int and 1<=c1['sets']<=12 and type(c1['seconds'])==int and 0<=c1['seconds']<=900)
                q('insert or replace into cards values(?,?,?,?)',(name,friend,json.dumps(c1),now+7*86400))
            else:raise ValueError('不支持的操作')
            return {}
        elif action=='admin':
            require(admin,'无权限')
            if isinstance(d.get('id'),int): q('update notes set done=1 where id=?',(d['id'],))
            return dict(users=q('select count(*) from users').fetchone()[0],synced=q('select count(*) from users where blob is not null').fetchone()[0],notes=q('select id,msg from notes where done=0 limit 50').fetchall())
        else: raise ValueError('未知请求')
        return {}
limits={}
class Handler(BaseHTTPRequestHandler):
    def setup(self):
        super().setup()
        self.connection.settimeout(8)
    def log_message(self,*a): pass
    def reply(self,r,code=200):
        data=json.dumps(r,ensure_ascii=False).encode()
        self.send_response(code)
        self.send_header('Content-Type','application/json; charset=utf-8')
        self.send_header('Cache-Control','no-store')
        self.send_header('Content-Length',str(len(data)))
        self.end_headers()
        self.wfile.write(data)
    def do_GET(self):
        self.reply({'ok':True,'version':6} if self.path=='/pulse/api/health' else {},200 if self.path=='/pulse/api/health' else 404)
    def do_POST(self):
        try:
            action=self.path.split('/')[-1]
            require(self.headers.get_content_type()=='application/json')
            ip=self.headers.get('X-Forwarded-For','local').split(',')[-1].strip()
            minute=int(time.time()/60)
            if limits.get(None)!=minute: limits.clear();limits[None]=minute
            k=(ip,action)
            limits[k]=limits.get(k,0)+1
            require(limits[k]<=(5 if action in ('register','mail') else 15),'请稍后再试')
            n=int(self.headers.get('Content-Length','0'))
            require(0<n<=(7210000 if action=='put' else 4096))
            auth=self.headers.get('Authorization','')
            self.reply(process(action,json.loads(self.rfile.read(n)),auth[7:] if auth.startswith('Bearer ') else ''))
        except ValueError as e: self.reply(dict(error=str(e) if type(e)==ValueError and str(e)[:1]>'\u3000' else '请求无效'),400)
        except Exception: self.reply(dict(error='服务暂不可用'),503)
if __name__=='__main__':
    os.umask(0o077)
    init()
    if len(sys.argv)==3 and sys.argv[1]=='--promote':
        with sqlite3.connect(DB) as c:
            require(c.execute('update users set admin=1 where name=?',(sys.argv[2],)).rowcount,'账户不存在')
    else: HTTPServer(('127.0.0.1',18762),Handler).serve_forever()

