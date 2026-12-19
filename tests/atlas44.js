
{
 const snap=JSON.stringify(db),oldDate=date
 date=new Date(2026,0,7)
 const d=j=>key(shift30(date,-j))
 db.done={};db.logs={};db.studio={};db.recovery={}
 const add44=(age,i,n,r)=>{
  const k=d(age),id=i+'-'+n
  ;(db.done[k]??=[]).push(id)
  if(r)(db.logs[k]??={})[id]=r
 }
 const one={kg:10,num:8,unit:'次/侧',easy:'适中'}
 add44(0,7,0,one);add44(1,72,0,one);add44(6,7,1)
 add44(7,7,1,one);add44(13,7,2);add44(14,7,1)
 add44(-1,7,0,one);add44(56,7,0,one)
 db.studio[d(0)]={pairs:[],rows:[{...one,i:7,drop:true},{...one,i:7,drop:false}]}
 db.logs[d(0)]['7-99']=one
 add44(2,3,0,{unit:'秒',num:30,kg:20})
 for(const [day,delay] of [[49,2],[39,3],[29,1],[19,4]]){
  add44(day,16,0,one)
  db.recovery[d(day-delay)]=[0,null,null,null,null,null,null]
 }
 const a=stats44(d(0))
 assert.deepStrictEqual(area44(7),[3,5]);assert.deepStrictEqual(area44(72),[3,6])
 const r=report44(a,3,-1,7)
 assert.deepStrictEqual([r.sets,r.drops,r.logged,r.kg,r.prior,r.prevKg],[3,1,2,480,2,160])
 assert.equal(report44(a,3,5,7).kg,320)
 assert.equal(report44(a,3,6,7).sets,1)
 assert.equal(report44(a,3,-1,28).sets,6)
 assert.equal(report44(a,4,-1,7).kg,0)
 assert.equal(recovery44(a,0).median,2.5)
 assert.equal(recovery44(a,3).median,null)
 assert.equal(recovery44(a,0).age,19)
 add44(48,16,0,one)
 assert.equal(recovery44(stats44(d(0)),0).n,4)
 const img={width:308,height:510,data:new Uint8ClampedArray(308*510*4)}
 const palette=colors44(a,7,0,d(0)),seen=new Set()
 assert.deepStrictEqual(palette[5],palette44[4])
 for(const angle of [0,Math.PI,1.57,-1.57])for(const view of [0,1,2]){
  const hit=paint26(img,angle,3,[],{palette,zone:5,view})
  for(const z of new Set(hit))if(z>=0)seen.add(z)
  assert(hit.every(z=>z>=-1&&z<15))
 }
 assert.deepStrictEqual([...seen].sort((a,b)=>a-b),zones44.map((_,i)=>i))
 for(let i=0;i<builtins;i++){
  const [m,z]=area44(i)
  assert(z===-1||parent44[z]===m)
 }
 atlas26();select44(6);assert.equal(active26,3);assert.equal(angle26,Math.PI)
 set44(1,28);set44(3,1);assert.equal(($('detail26').innerHTML.match(/aria-label=/g)||[]).length,28)
 set44(0,1);feel26(1);assert.equal(zone44,6);assert.equal(db.recovery[d(0)][3],1)
 assert.deepStrictEqual(colors44(a,7,1,d(0))[5],[255,190,90])
 for(const el of ['detail26','modes44','legend44','regions26'])for(const [,fn] of $(el).innerHTML.matchAll(/onclick="([^"]*)"/g))new Function(fn)
 db=JSON.parse(snap);date=oldDate
 console.log('PASS 4.4 all 15 selectable regions, 12 projections, prior periods, sets, drop volume, recovery median, controls')
}

