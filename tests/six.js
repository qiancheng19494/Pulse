{
 const k=key(date)
 db.done[k]=['0-0']
 db.logs[k]={'0-0':{kg:22.5,num:8,unit:'次',easy:'轻松'}}
 assert.deepEqual(lastSet60(0,1,'次'),[2250,8,'上一组'])
 assert.deepEqual(lastSet60(0,1,'秒'),[0,0,''])
 const r={name:'test',goal:{target:3,sent:false,accepted:false},mine:[3,false],score:[3,false]}
 assert(goalCard60(r,0).includes('接受挑战'))
 assert(!goalCard60(r,0).includes('双人达成'))
 r.goal.accepted=true;assert(goalCard60(r,0).includes('双人达成'))
 r.mine=null;assert(!goalCard60(r,0).includes('双人达成'))
 profile={name:'demo',rev:2,saved:false}
 account();assert($('sheet').innerHTML.includes('syncAgain'))
 assert($('sheet').innerHTML.includes('账户管理与注销'))
 manager60={owner:profile,rev:2}
 confirm60('erase');$('pw60').value='testpassword';$('confirm60').value='注销 other'
 assert.throws(()=>execute60('erase'),/注销/)
 console.log('PASS 6.0 previous set, goals, snapshot reset, confirmation guard')
}
