{
 const old={db,date,clock,undo90,hold91,preview53,undo53}
 try{
  date=new Date();clock={};undo90=undo53=null
  const k=today(),ago=n=>key(shift30(date,-n))
  const p={name:'卧推',ids:[16],sets:2,seconds:60,custom:{16:{kg:40,reps:'8 次',sets:2,sec:60}}}
  db={version:6,goals:[2000,100],week:Array(7).fill(-1),done:{},logs:{},plans:{[k]:p},metrics:{},fav:[],extra:[],meals:[],rest52:[],energy:{},adaptive:true}
  for(const age of [1,4]){
   const d=ago(age)
   db.done[d]=['16-0','16-1'];db.logs[d]={}
   for(const id of db.done[d])db.logs[d][id]={kg:40,num:8,unit:'次',easy:'适中'}
  }
  assert.equal(suggestion95(suggested91(),p),41)
  db.logs[ago(4)]['16-0'].easy=''
  assert.equal(suggestion95(suggested91(),p),null)
  db.logs[ago(4)]['16-0'].easy='轻松'
  db.energy[k]=1;assert.equal(suggestion95(suggested91(),p),null)
  coach53();assert(preview53.recovery.light)
  db.energy[k]=2;reduce95();assert.equal(plan(),p);assert(!preview53.recovery.light)
  db.energy[k]=1;coach53();reduce95()
  assert.equal(totalOf(plan()),1);assert(!session53().recovery.light)
  assert.equal(cleanBackup(JSON.parse(JSON.stringify(db))).plans[k].custom[16].sets,1)
  revert53();assert.equal(plan(),p)
  delete db.energy[k]
  train();$('kg91').value='40';$('num91').value='8'
  fill95();assert.equal(+$('kg91').value,41);assert.equal(p.custom[16].kg,40)
  fill95();assert.equal(+$('kg91').value,40)
  db.energy[k]=1;assert.throws(()=>fill95(),/状态/);delete db.energy[k]
  fill95()
  for(const n of [0,1,2])$('effort95'+n).setAttribute=()=>{}
  effort95(2);effort95(2);assert.equal(hold91.easy,'')
  effort95(2);commit91(hold91)
  assert.equal(recordFor(16,0).easy,'吃力');assert.equal(recordFor(16,0).kg,41)
  assert.equal(clock.total,60+restDelta27(16,0,'吃力'))
  assert(records95(16).includes('41 kg'));assert.equal(signals43(date).hard,1)
  assert(session53().lock)
  rate27(1);assert(canUndo90());undo91()
  assert(!recordFor(16,0));assert(!records95(16).includes('41 kg'))
  console.log('PASS 9.5 fatigue, deload, restore, optional effort, PR, adaptive clock and one-tap load')
 }finally{
  shrink94();db=old.db;date=old.date;clock=old.clock;undo90=old.undo90;hold91=old.hold91;preview53=old.preview53;undo53=old.undo53
 }
}
