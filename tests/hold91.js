{
 const old={date,db,clock,pulse:window.Pulse,now:Date.now,timeout:globalThis.setTimeout,cancel:globalThis.clearTimeout}
 date=new Date();clock={}
 const k=today(),p={name:'独立轮练',ids:[16],sets:3,seconds:90,custom:{16:{kg:40,reps:'8 次',sets:3,sec:90}}}
 db={version:6,week:Array(7).fill(-1),goals:[2100,100],done:{},logs:{},plans:{[k]:p},metrics:{},meals:[],fav:[],energy:{},rest52:[]}
 let now=Date.now(),timer,scheduled,ms
 Date.now=()=>now
 window.Pulse={schedulePlus:n=>scheduled=n,duoBuzz42(){}}
 globalThis.setTimeout=(fn,t)=>{if(t===600){timer=fn;ms=t}return 1}
 globalThis.clearTimeout=()=>{}
 const el=$('hold91')
 Object.assign(el,{isConnected:true,setPointerCapture(){},classList:{add(){},remove(){}},getBoundingClientRect:()=>({left:0,right:250,top:0,bottom:78})})
 const down=()=>el.onpointerdown({isPrimary:true,button:0,pointerId:1,preventDefault(){}})
 const up=()=>el.onpointerup({type:'pointerup',pointerId:1})
 train();assert.equal(hold91.kg,40);assert.equal(hold91.num,8)
 $('kg91').value='52.5';$('num91').value='9'
 down();assert.equal(ms,600);up();timer();assert(!db.done[k])
 down();el.onpointermove({pointerId:1,clientX:300,clientY:10});timer();assert(!db.done[k])
 down();el.onpointercancel({type:'pointercancel',pointerId:1});timer();assert(!db.done[k])
 down();const held=timer;held();held();up()
 assert.deepEqual(db.done[k],['16-0']);assert.equal(volume(),472.5);assert.equal(scheduled,90)
 assert.equal(hold91.kg,52.5);assert.equal(hold91.num,9)
 assert.equal($('digits91').textContent,'1:30');assert($('personal91').hidden)
 console.log('PASS 9.1 hold, early release, pointer cancellation, slide out, duplicates, prefill and large countdown')
 assert.equal(full94,clock);assert.equal($('digits94').textContent,'1:30')
 assert($('rest94').innerHTML.includes('52.5 kg × 9 次'))
 androidBack();assert.equal(full94,null);assert.equal(remain(),90)
 db.bigRest94=false;expand94(true);assert.equal(full94,null)
 return94();assert.equal(full94,clock)
 now+=5000;tick();assert.equal($('digits91').textContent,'1:25')
 adjust(15);assert.equal(remain(),100);pauseClock();now+=8000;tick()
 assert.equal($('phase94').textContent,'已暂停');assert.equal(remain(),100);assert.equal($('phase91').textContent,'已暂停')
 pauseClock();adjust(-15);now+=88000;tick()
 assert.equal($('digits91').textContent,'+0:03');assert(!$('personal91').hidden)
 assert.equal(restState71().seconds,-3)
 assert.equal($('digits94').textContent,'+0:03')
 finish94();assert.equal(full94,null);assert.equal(db.rest52[0].seconds,101);assert.equal(remain(),0)
 down();timer();up();assert.equal(count(p),2);assert.equal(remain(),90)
 assert.equal(full94,null);expand94();assert.equal(full94,clock)
 undo91();assert.equal(full94,null);db.bigRest94=true
 console.log('PASS 9.4 fullscreen, collapse, opt out, notification return, overtime, next set and undo')
 assert.equal(count(p),1);assert.equal(remain(),0);assert.equal(volume(),472.5)
 const frozen=hold91;db.logs[k]['16-0'].num=8;assert.throws(()=>commit91(frozen),/已刷新/);assert.equal(count(p),1)
 train();down();timer();now+=90000;tick();down();timer()
 assert.equal(count(p),3);assert.equal(remain(),0)
 console.log('PASS 9.1 rest extension, pause, overtime, actual duration, stale input, undo and last set')
 el.isConnected=false;undo90=null;hold91=null
 date=old.date;db=old.db;clock=old.clock;window.Pulse=old.pulse;Date.now=old.now
 globalThis.setTimeout=old.timeout;globalThis.clearTimeout=old.cancel
}
