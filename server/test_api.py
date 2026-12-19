import api, tempfile, json, sqlite3, secrets
from unittest import TestCase
t=TestCase()
with tempfile.TemporaryDirectory() as d:
 api.DB=d+'/test.db'
 api.init()
 a=dict(name='demo',password=secrets.token_hex(20))
 p=api.process
 x=p('register',a,'')['token']
 y=p('register',dict(a,name='other'),'')['token']
 t.assertRaises(ValueError,p,'login',dict(a,password='invalid_password'),'')
 z=p('login',a,'')['token']
 test=dict(rev=0,blob=json.dumps(dict(format='Pulse13',data='deadbeef',iv='abc',salt='abc')))
 assert p('put',test,x)['rev']==1
 assert p('get',{},y)['blob']==None and p('get',{},z)['blob']==test['blob']
 t.assertRaises(ValueError,p,'put',test,z)
 t.assertRaises(ValueError,p,'admin',{},y)
 p('note',{'text':'test'},y)
 with sqlite3.connect(api.DB) as c:c.execute('update users set admin=1 where name="demo"')
 assert p('admin',{},x)['notes']==[(1,'test')]
 assert not p('admin',{'id':1},x)['notes']
 p('logout',{},x)
 t.assertRaises(ValueError,p,'get',{},x)
 print('PASS registration, password, session, tenant isolation, revisions, feedback and admin')
 ctoken=p('register',dict(a,name='third'),'')['token']
 def partner(token,op,**kw):return p('partners',dict(op=op,**kw),token)
 code=partner(z,'invite')['code']
 assert partner(y,'lookup',code=code)['name']=='demo'
 t.assertRaises(ValueError,partner,z,'join',friend='demo',code=code)
 partner(y,'join',friend='demo',code=code)
 t.assertRaises(ValueError,partner,ctoken,'join',friend='demo',code=code)
 card=dict(ids=[0,4,579],sets=3,seconds=90)
 t.assertRaises(ValueError,partner,ctoken,'send',friend='demo',card=card)
 t.assertRaises(ValueError,partner,y,'send',friend='demo',card=dict(card,photo='x'))
 t.assertRaises(ValueError,partner,y,'send',friend='demo',card=dict(card,ids=[580]))
 partner(y,'send',friend='demo',card=card)
 assert partner(z,'list')['friends'][0]['inbox']==card
 assert partner(ctoken,'list')['friends']==[]
 partner(y,'withdraw',friend='demo')
 assert partner(z,'list')['friends'][0]['inbox']==None
 partner(y,'send',friend='demo',card=card)
 partner(z,'remove',friend='other')
 assert not partner(y,'list')['friends']
 print('PASS one-time pairing, access controls, limited plan fields, withdrawal and unpair')
 from unittest.mock import patch
 code=partner(z,'invite')['code']
 partner(y,'join',friend='demo',code=code)
 with patch.object(api.time,'time',return_value=api.time.time()) as clock:
  w=partner(z,'board')['week']
  def put(days,**extra):return partner(z,'publish',friend='other',week=w,days=days,**extra)
  for value in [True,8,-1,'1']:t.assertRaises(ValueError,put,value)
  t.assertRaises(ValueError,put,1,image='private')
  t.assertRaises(ValueError,partner,ctoken,'publish',friend='demo',days=1,week=w)
  put(1);assert partner(y,'board')['rows'][0]['score']==(1,False)
  assert not partner(ctoken,'board')['rows']
  partner(y,'cheer',friend='demo',week=w,value=True)
  assert partner(z,'board')['rows'][0]['mine']==(1,True)
  partner(z,'unpublish',friend='other',week=w)
  assert partner(y,'board')['rows'][0]['score'] is None
  put(1);partner(z,'remove',friend='other')
  with sqlite3.connect(api.DB) as c:assert c.execute('select count(*) from weekly').fetchone()[0]==0
  print('PASS weekly audience isolation, score validation, cheers, withdrawal and unpair')
