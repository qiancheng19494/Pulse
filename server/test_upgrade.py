"""Temporary SQLite fixtures. No network and no production data."""
import api, sqlite3, tempfile, hashlib, time
from unittest import TestCase
from unittest.mock import patch
t=TestCase()
with tempfile.TemporaryDirectory() as d:
    api.DB=d+'/older.db'
    with sqlite3.connect(api.DB) as c:
        c.executescript('''CREATE TABLE users(name TEXT PRIMARY KEY,salt BLOB,pw BLOB,admin INTEGER DEFAULT 0,rev INTEGER DEFAULT 0,blob TEXT);
        CREATE TABLE sessions(id BLOB PRIMARY KEY,name TEXT,expires INTEGER);
        CREATE TABLE notes(id INTEGER PRIMARY KEY,name TEXT,msg TEXT,done INTEGER DEFAULT 0);''')
        for n in ['first','second']:
            c.execute("insert into users(name,admin,rev,blob) values(?,0,14,'encrypted-fixture')",(n,))
            c.execute('insert into sessions values(?,?,?)',(hashlib.sha256(n.encode()).digest(),n,int(time.time())+7200))
    api.init()
    api.init()
    def run(n,op,**kwargs):
        return api.process('partners',dict(op=op,**kwargs),n)
    assert api.process('get',{},'first')==dict(rev=14,blob='encrypted-fixture')
    old=run('first','invite')['code']
    code=run('first','invite')['code']
    t.assertRaises(ValueError,run,'second','lookup',code=old)
    with patch('api.time.time',return_value=time.time()+601):
        t.assertRaises(ValueError,run,'second','join',friend='first',code=code)
    run('first','cancel')
    t.assertRaises(ValueError,run,'second','lookup',code=code)
    code=run('first','invite')['code']
    run('second','join',friend='first',code=code)
    run('first','send',friend='second',card=dict(ids=[16],sets=3,seconds=45))
    with patch('api.time.time',return_value=time.time()+7*86400+1):
        with sqlite3.connect(api.DB) as c:
            c.execute('update sessions set expires=?',(int(time.time())+7200,))
        assert run('second','list')['friends'][0]['inbox'] is None
    print('PASS legacy SQLite schema, idempotent migration, old snapshots, session continuity, reissue, expiry and cancellation')

