{
 const snapshot=JSON.stringify(db),oldDate=date,priorPulse=window.Pulse,priorClock=clock
 db={version:5,plans:{},done:{},logs:{},week:[-1,-1,-1,-1,-1,-1,-1],goals:[2000,100],fav:[],extra:[],meals:[],metrics:{}}
 delete window.Pulse
 date=new Date()
 const k=key(date)
 db.plans[k]={name:'测试',ids:[0],sets:5,seconds:90}
 db.studio={};db.done[k]=[];db.logs[k]={};db.adaptive=false;db.rest52=[]
 toggleSet(0,0)
 assert.equal(clock.goal52,90)
 assert.equal(actual52(clock.start52+98000).seconds,98)
 assert.equal(actual52(clock.start52+3601000),null)
 assert.equal(actual52(clock.start52-1000),null)
 adjust(15);pauseClock()
 assert.equal(clock.goal52,90)
 clock.start52-=110000;begin52()
 assert.equal(remain(),0)
 assert.equal(rows52().length,1)
 assert.equal(summary52(rows52()).late,1)
 assert.throws(()=>begin52())
 toggleSet(0,0);assert.equal(rows52().length,0)
 for(let i=0;i<3;i++){
  toggleSet(0,i)
  clock.start52-=[70000,106000,150000][i]
  clock.end=clock.start52+90000
  if(i){tick();assert(over52()>0)}
  begin52()
 }
 assert.equal(summary52(rows52()).late,2)
 assert(Math.abs(summary52(rows52()).actual-106)<2)
 review52();assert($('sheet').innerHTML.includes('预填本日休息'))
 toggleSet(0,3);startClock(0)
 assert.equal(rows52().length,3)
 startClock(30,0);assert.equal(actual52(),null);startClock(0)
 const counts=[0,1,1,1,0,0,0,0]
 assert.deepEqual(plateFit(100,20,discs,counts),{weight:90,load:[20,15]})
 assert.deepEqual(plateFit(80,20,[20,15,5],[1,2,1]).load,[15,15])
 for(let n=0;n<8;n++){
  const stock=[n&1,(n>>1)&1,(n>>2)&1],ws=[2.5,1.25,.5]
  for(let t=20;t<=32;t+=.5){
   const got=plateFit(t,20,ws,stock)
   const possible=Array.from({length:8},(_,m)=>m).filter(m=>(m&n)===m)
    .map(m=>20+2*ws.reduce((sum,w,i)=>sum+((m>>i)&1)*w,0)).filter(v=>v<=t)
   assert.equal(got.weight,Math.max(...possible))
  }
 }
 // Independent enumeration of all 3^5 stock profiles and half-kilo targets.
 const weights=[10,5,2.5,1.25,.5]
 for(let m=0;m<243;m++){
  const stock=weights.map((v,i)=>Math.floor(m/3**i)%3),brute=new Map()
  function visit(i,total,count){
   if(i===weights.length){brute.set(total,Math.min(count,brute.get(total)??Infinity));return}
   for(let j=0;j<=stock[i];j++)visit(i+1,total+j*2*weights[i],count+j)
  }
  visit(0,20,0)
  for(let t=20;t<=100;t+=.5){
   const fit=plateFit(t,20,weights,stock)
   const want=Math.max(...[...brute.keys()].filter(x=>x<=t))
   assert.equal(fit.weight,want)
   assert.equal(fit.load.length,brute.get(want))
   assert(weights.every((w,i)=>fit.load.filter(x=>x===w).length<=stock[i]))
  }
 }
 db.discs52=counts
 const stored=cleanBackup(JSON.parse(JSON.stringify(db)))
 assert.deepEqual(stored.rest52,db.rest52);assert.deepEqual(stored.discs52,counts)
 assert.throws(()=>cleanBackup({...stored,discs52:[-1,...counts.slice(1)]}))
 assert.throws(()=>cleanBackup({...stored,rest52:[{...stored.rest52[0],seconds:3601}]}))
 db.gym28={};db.club41={name:'测试',gear:gears41()}
 const candidates=free52(0)
 assert(candidates.length>0&&candidates.every(j=>ex[j][2]!==ex[0][2]&&ex[j][1]===ex[0][1]))
 const prev=JSON.stringify(plan())
 db.gym28[candidates[0]]={brand:'测试',note:''}
 assert.deepEqual(free52(0,true),[candidates[0]])
 alternatives52(0);preview52(0,candidates[0],false)
 assert.equal(JSON.stringify(plan()),prev)
 db.gym28={};db.club41.gear=[]
 assert(free52(0).every(j=>ex[j][2]==='徒手'))
 db=JSON.parse(snapshot);date=oldDate;clock=priorClock;window.Pulse=priorPulse
 console.log('PASS 5.2 explicit rest, overtime, undo, history, plate limits, backup and venue alternatives')
}
