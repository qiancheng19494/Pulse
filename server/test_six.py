import api, sqlite3, secrets, tempfile, json
from unittest import TestCase
from unittest.mock import patch
p=api.process
reject=lambda *args:TestCase().assertRaises(ValueError,p,*args)
with tempfile.TemporaryDirectory() as d,patch.object(api.time,'time',return_value=1700000000) as now:
 api.DB=d+'/tmp.db'
 api.init();api.init()
 account=dict(name='alex',password=secrets.token_hex(10))
 a,b,c=[p('register',dict(account,name=n),'')['token'] for n in ('alex','brian','chris')]
 def act(t,op,**kw):return p('partners',dict(op=op,**kw),t)
 act(b,'join',code=act(a,'invite')['code'],friend='alex')
 w=act(a,'board')['week']
 invite=dict(op='goal',friend='brian',week=w,target=3)
 for bad in [True,0,8,'3']:reject('partners',dict(invite,target=bad),a)
 reject('partners',invite,c)
 p('partners',invite,a)
 reject('partners',invite,a)
 def row(t):return act(t,'board')['rows'][0]
 goal=row(b)['goal']
 assert not goal['sent'] and not goal['accepted'] and not row(b)['score']
 accept=dict(op='acceptGoal',friend='alex',week=w,ref=goal['ref'])
 reject('partners',dict(accept,friend='brian'),a)
 reject('partners',dict(accept,ref='invalid'),b)
 p('partners',accept,b);assert row(a)['goal']['accepted']
 p('partners',dict(accept,op='endGoal'),b)
 p('partners',invite,a);reject('partners',accept,b)
 now.return_value+=604800
 a,b=[p('login',dict(account,name=n),'')['token'] for n in ('alex','brian')]
 assert not row(b)['goal']
 reject('partners',invite,a)
 invite['week']=act(a,'board')['week']
 p('partners',invite,a)
 act(b,'remove',friend='alex')
 act(b,'join',code=act(a,'invite')['code'],friend='alex')
 assert not row(b)['goal']
 print('PASS 6.0 pairing, consent, stale goals, week boundary, unpair')
 a2=p('login',account,'')['token']
 status=dict(op='status')
 assert p('manage',status,a)['count']==2
 other=dict(account,op='others')
 reject('manage',dict(other,password='wrong-password'),a)
 reject('manage',dict(other,name='brian'),a)
 p('manage',other,a);reject('get',{},a2)
 blob=json.dumps(dict(format='Pulse13',salt='abc',iv='abc',data='abc'))
 put=dict(rev=0,blob=blob)
 p('put',put,a)
 clear=dict(account,op='clear',rev=1)
 reject('manage',dict(clear,rev=0),a)
 assert p('manage',clear,a)['rev']==2
 assert p('get',{},a)==dict(rev=2,blob=None)
 assert not p('login',account,'')['saved']
 reject('put',dict(put,rev=1),a)
 assert p('put',dict(put,rev=2),a)['rev']==3
 print('PASS 6.0 revoke other sessions, revision conflicts, clear and reupload')
 p('partners',invite,a);act(a,'publish',friend='brian',days=1,week=invite['week'])
 act(b,'send',friend='alex',card=dict(ids=[0],sets=3,seconds=60))
 act(a,'invite');p('note',dict(text='test'),a)
 delete=dict(account,op='erase',rev=3,confirm='注销 alex')
 reject('manage',dict(delete,confirm='注销 brian'),a)
 reject('manage',dict(delete,password='wrong-password'),a)
 reject('manage',dict(delete,rev=2),a)
 with sqlite3.connect(api.DB) as db:db.execute("update users set admin=1 where name='alex'")
 reject('manage',delete,a)
 with sqlite3.connect(api.DB) as db:db.execute("update users set admin=0 where name='alex'")
 assert p('manage',delete,a)['erased']
 reject('get',{},a);reject('login',account,'')
 assert act(b,'board')['rows']==[]
 with sqlite3.connect(api.DB) as db:
  for table in ('weekly','cards','goals','pairs','notes','invites'):
   assert db.execute('select count(*) from '+table).fetchone()[0]==0
 assert not p('register',account,'')['saved']
 print('PASS 6.0 erasure, confirmation, last admin, linked records and name reuse')
