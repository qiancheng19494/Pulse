{
 const old={db,date,clock,meal}
 date=new Date();clock={}
 const k=today()
 const p={name:'手表测试',ids:[16,17],sets:2,seconds:60,custom:{16:{reps:'8 次'},17:{reps:'30 秒'}}}
 db={version:6,week:Array(7).fill(-1),goals:[2100,100],done:{},logs:{},plans:{[k]:p},metrics:{},meals:[],fav:[],energy:{},rest52:[]}
 if(process.env.PULSE_WRIST_FIXTURES){
  for(const row of fs.readFileSync(process.env.PULSE_WRIST_FIXTURES,'utf8').trim().split('\n')){
   const [code,bits,load,n,id]=row.split(' ')
   assert.equal(decode50(bits),code)
   const strip=[...('0000000000'+bits+'0000000000')].flatMap(b=>Array(3).fill(b==='1'?0:255))
   assert.equal(readRail50(strip),code);assert.equal(readRail50(strip.reverse()),code)
   if(code.startsWith('29')){
    assert.deepEqual(parseBatch90(code),{kg:40.25,nums:+id?[12,10,8]:[12,10]})
    continue
   }
   assert.deepEqual(parseWatch80(code),{kg:+load/4,n:+n,seq:id.padStart(3,'0')})
   assert.equal(parseWatch80(code.slice(0,-1)+(1+Number(code.at(-1)))%10),null)
  }
  console.log('PASS 8.0 watch Java EAN to phone JS, limits, zero load, check digits')
 }
 const head80='280161012008'
 const code80=head80+[...Array(10).keys()].find(n=>validBarcode(head80+n))
 assert.deepEqual(parseWatch80(code80),{kg:40.25,n:12,seq:'008'})
 assert.equal(parseWatch80('4006381333931'),null)
 assert.equal(wristTargets80().length,1)
 watchImport80();$('watchCode80').value=code80;previewWatch80()
 const before=JSON.stringify(db)
 fillWatch80(0);assert.equal($('loadKg').value,40.25);assert.equal($('amountDone').value,12)
 assert.equal(JSON.stringify(db),before)
 previewWatch80();date=shift30(date,1);$('amountDone').value=9;fillWatch80(0)
 assert.equal($('amountDone').value,9);assert(!wristDraft80);date=shift30(date,-1)
 db.energy[k]=2;assert(progression(16).msg.includes('暂缓'))
 hub80();season80();city80();menu80()
 const options=campusOptions(23,campusMenu.map(v=>v[0])),days=weeklyMeals80(options)
 assert.equal(days.length,7);assert(days.every(v=>v.cost<=23));assert.equal(weeklyMeals80([]).length,0)
 campusDraft(1,5);assert.equal(meal.day,key(shift30(date,5)));assert.equal(db.meals.length,0)
 db.done={'2026-2-9':['1','2'],'2026-2-10':['3'],'2026-2-11':['4'],'2026-1-30':['1']}
 assert.deepEqual(seasonStats80(new Date(2026,1,10)),{month:'2026-2',days:2,sets:3})
 assert(machineHits80('哑铃').length>0);assert(!machineHits80('未知').length)
 assert(rhythm80([1000,2000,3000]).includes('2.0'))
 console.log('PASS 8.0 draft, stale day, fatigue, menu, calendar, keyword links and tempo')
 for(const kind of Object.keys(motions80)){
  const lengths=t=>skeleton80(kind,t).map(([a,b])=>Math.hypot(...a.map((v,i)=>v-b[i])))
  for(const t of [.2,.5,1])assert(lengths(t).every((v,i)=>Math.abs(v-lengths(0)[i])<.00001))
  assert.notDeepEqual(skeleton80(kind,0),skeleton80(kind,1))
 }
 console.log('PASS 8.0 pose motion and rigid segment lengths in 3D')
 db=old.db;date=old.date;clock=old.clock;meal=old.meal
}
