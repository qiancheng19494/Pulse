
{
 const original=JSON.stringify(db)
 date=new Date()
 db.done={};db.plans={};db.studio={};db.logs={};db.energy={};clock={}
 const k=key(date),past=n=>key(shift30(date,-n))
 db.energy[past(1)]=1;db.energy[past(3)]=2
 let count43=0
 for(let duration=0;duration<3;duration++)for(let place=0;place<4;place++)for(let n=2;n<=5;n++)for(let theme=0;theme<3;theme++){
  const c={...config29,days:[0,2,4,5,6].slice(0,n),size:6,place,theme,duration,adapt:1}
  const a=make29(c,date),weeks=4+duration*2
  assert.equal(a.length,7*weeks)
  assert.equal(new Set(a.map(r=>r.k)).size,a.length)
  assert.equal(a.filter(r=>r.p.ids.length).length,n*weeks)
  assert.equal(a[0].phase,'减量');assert.equal(a.at(-1).phase,'减量');assert.equal(a.at(-8).phase,'加组')
  if(weeks===8)assert.equal(a[21].phase,'减量')
  for(const r of a.filter(r=>r.p.ids.length)){
   assert.equal(new Set(r.p.ids).size,6)
   if(r.phase==='减量')assert(r.p.ids.every(i=>setsOf(r.p,i)===1))
  }
  count43++
 }
 const conf={...config29,duration:2,adapt:1}
 assert.equal(make29(conf,shift30(date,7))[0].phase,'适应')
 assert.equal(make29({...conf,adapt:0},date)[0].phase,'适应')
 db.energy={}
 db.done[past(1)]=[];db.logs[past(1)]={}
 for(let j=0;j<6;j++){let id='16-'+j;db.done[past(1)].push(id);db.logs[past(1)][id]={kg:40,num:8,unit:'次',easy:j<3?'吃力':'适中'}}
 assert(signals43(date).ease);db.logs[past(1)]['16-2'].easy='适中';assert(!signals43(date).ease)
 db.plans[k]={name:'保留',ids:[16],sets:2,seconds:60}
 config29=conf;builder29();$('seconds29').value='75';show29()
 assert($('sheet').innerHTML.includes('第 8 周'));assert(preview29[0].skip)
 const tr=preview29.filter(r=>!r.skip&&r.p.ids.length)
 commit29();assert.equal(Object.keys(db.undo43).length,55)
 db.done[tr[0].k]=[tr[0].p.ids[0]+'-0'];db.plans[tr[1].k].name='edited'
 undo29=JSON.parse(JSON.stringify(db.undo43));revert29()
 assert(db.plans[tr[0].k]&&db.plans[tr[1].k]&&!db.plans[tr[2].k]&&!db.undo43)
 date=new Date();db.plans={};db.logs={};db.done={};db.energy={};db.club41={name:'测试',gear:[],step:1}
 const p={name:'训练日',ids:[16,19],sets:2,seconds:75,custom:{}}
 for(const i of p.ids)p.custom[i]={sets:2,sec:90,kg:40,reps:'8 次'}
 db.plans[k]=p
 for(const day of [past(3),past(8)]){
  db.done[day]=[];db.logs[day]={};db.plans[day]=p
  for(const id of ['16-0','16-1','19-0','19-1']){db.done[day].push(id);db.logs[day][id]={kg:40,num:8,unit:'次',easy:'适中'}}
 }
 assert.equal(assess43(p).length,2);assert.equal(assess43({...p,name:'W4 减量'}).length,0)
 adjust43();$('load43_16').checked=true;db.energy[k]=1;apply43()
 assert.equal(plan().custom[16].kg,40);db.energy[k]=0
 adjust43();$('load43_16').checked=true;$('load43_19').checked=false;apply43()
 assert.equal(plan().custom[16].kg,41);assert.equal(plan().custom[19].kg,40);assert.equal(plan().custom[16].sec,90)
 assert.equal(db.plans[past(3)].custom[16].kg,40)
 db.done[k]=['19-0'];assert.equal(assess43(plan()).length,0)
 const legacy={version:4,extra:[['私有动作']],plans:{},done:{},logs:{},fav:[639,640],learn28:[640],gym28:{640:{brand:'X'}},other41:[{marks:{640:{brand:'Y'}}}]}
 migrate(legacy);migrate(legacy);assert.deepStrictEqual(legacy.fav,[639,1200])
 assert.equal(legacy.other41[0].marks[1200].brand,'Y')
 db=JSON.parse(original)
 console.log('PASS 4.3',count43,'cycles, fatigue, late edits, selected loads, retained dates and v4 migration')
}

{
 const saved=JSON.stringify(db)
 db.plans={};db.done={};db.studio={};db.logs={};db.energy={};clock={}
 const start=new Date(new Date().getFullYear()+1,11,12)
 date=start
 for(const duration of [0,1,2]){
  config29={days:[1,3,6],level:1,rest:120,theme:2,place:1,size:4,duration,adapt:2}
  builder29();$('seconds29').value='120';show29()
  assert(preview29.at(-1).d.getFullYear()>start.getFullYear())
  assert.equal(preview29.length,28+14*duration)
  assert(preview29.filter(x=>x.p.ids.length).every(x=>x.p.ids.every(i=>x.p.custom[i].sec===120)))
  assert.doesNotThrow(()=>cleanBackup({...db,plans:Object.fromEntries(preview29.map(x=>[x.k,x.p]))}))
  const html=$('sheet').innerHTML
  assert(html.includes('周期预览'));assert(html.includes('应用 '+(4+2*duration)+' 周安排'))
  for(const [,fn] of html.matchAll(/onclick="([^"]*)"/g))new Function(fn)
 }
 const reserved=preview29.filter(r=>r.p.ids.length).slice(0,4)
 db.plans[reserved[0].k]={name:'编辑过',ids:[16],sets:1,seconds:90}
 db.studio[reserved[1].k]={pairs:[[16,19]],rows:[]}
 db.logs[reserved[2].k]={'16-0':{kg:40,num:9,unit:'次'}}
 clock={day:reserved[3].k,end:Date.now()+45000,total:45}
 commit29()
 assert.equal(db.plans[reserved[0].k].name,'编辑过')
 for(const item of reserved.slice(1))assert(!db.plans[item.k])
 assert.equal(Object.keys(undo29).length,52)
 revert29();assert.equal(Object.keys(db.plans).length,1)
 db=JSON.parse(saved);clock={}
 console.log('PASS 4.3 calendar rollover, saved cycles, late changes, timer and superset protection')
}
