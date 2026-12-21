"""Exercise the email flow with a temporary DB and in-memory delivery only."""
import api,sqlite3,secrets,tempfile
from unittest import TestCase
from unittest.mock import patch
reject=lambda *args:TestCase().assertRaises(ValueError,api.process,*args)
with tempfile.TemporaryDirectory() as d,patch.object(api.time,'time',return_value=1700000000) as now,patch.object(api,'send_code') as mail,patch.dict(api.os.environ,{},clear=True):
    api.DB=d+'/db'
    api.init();api.init()
    p=api.process
    assert not p('mail',{'op':'status'},'')['enabled']
    reject('mail',{'op':'request'},'')
    api.os.environ.update({'PULSE_'+k:secrets.token_hex(32) for k in ('SMTP_HOST','SMTP_USER','SMTP_PASSWORD','MAIL_FROM','OTP_SECRET')})
    pw=secrets.token_hex(16)
    def request(kind,name='tester',email='example@example.org',token=''):
        now.return_value+=61
        data=dict(name=name,email=email,kind=kind,op='request')
        p('mail',data,token)
        return dict(data,op='verify',password=pw,code=mail.call_args.args[1])
    new=request('signup')
    assert len(new['code'])==6
    reject('mail',dict(new,op='request'),'')
    reject('mail',dict(new,kind='reset'),'')
    wrong='000001' if new['code']=='000000' else '000000'
    for _ in range(5):reject('mail',dict(new,code=wrong),'')
    reject('mail',new,'')
    new=request('signup');now.return_value+=601
    reject('mail',new,'')
    new=request('signup');assert p('mail',new,'')['verified']
    reject('mail',new,'')
    old=p('login',new,'')['token']
    other=p('login',new,'')['token']
    before=mail.call_count
    request('reset',name='wrong')
    assert mail.call_count==before
    reset=request('reset')
    changed=dict(reset,password=secrets.token_hex(18))
    assert p('mail',changed,'')['verified']
    for t in [old,other]:reject('get',{},t)
    reject('login',new,'')
    reject('mail',reset,'')
    t=p('login',changed,'')['token']
    dup=request('signup',name='duplicate')
    reject('mail',dup,'')
    reject('login',dup,'')
    legacy=dict(name='legacy',password=pw)
    token=p('register',legacy,'')['token']
    addr='other@example.org'
    bind=request('bind','legacy',addr,token)
    reject('mail',bind,t)
    reject('mail',dict(bind,password='incorrect-password'),token)
    assert p('mail',bind,token)['verified']
    p('manage',dict(legacy,op='erase',rev=0,confirm='注销 legacy'),token)
    with sqlite3.connect(api.DB) as db:
        assert not db.execute('select 1 from emails where address=?',(addr,)).fetchone()
    print('PASS 10.0 email signup, limits, expiry, reset, revocation, rollback, binding and deletion')
