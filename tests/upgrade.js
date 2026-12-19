{
 db.gym28={23:{brand:'力健',note:'A07'},37:{brand:'悍马',note:'B03'}}
 brand28='力健';filter='全部';gear='不限器械'
 assert(browse('A07').includes(ex[23][0]));assert(!browse('').includes(ex[37][0]))
 brand28='';assert(choices28(16,false,true,true).includes(23))
 assert(choices28(16,false,true,false).every(i=>ex[i][2]!==ex[16][2]&&ex[i][1]===ex[16][1]))
 practice28(23,false);learn28(23,false);assert(db.learn28.includes(23))
 assert.equal(cleanBackup(JSON.parse(JSON.stringify(db))).gym28[23].note,'A07')
 assert.throws(()=>cleanBackup({...db,gym28:{23:{brand:'<b>',note:''}}}))
 console.log('PASS 2.8 equipment search, swap, lesson and backup')
 const start=shift30(new Date(),10)
 for(let place=0;place<4;place++)for(let n=2;n<=5;n++)for(let theme=0;theme<=2;theme++){
  const a=make29({...config29,place,theme,days:[0,2,4,5,6].slice(0,n),size:6},start)
  assert.equal(a.length,28)
  assert.equal(a.filter(r=>r.p.ids.length).length,n*4)
  for(const {p,w} of a.filter(r=>r.p.ids.length)){
   assert.equal(new Set(p.ids).size,6)
   assert.equal(setsOf(p,p.ids[0]),[2,2,3,1][w])
   if(place)assert(p.ids.every(i=>[[],['固定器械'],['哑铃','徒手'],['徒手']][place].includes(ex[i][2])))
  }
 }
 date=start;builder29();$('seconds29').value='90'
 const keep=key(date)
 db.plans[keep]={name:'保留',ids:[0],sets:2,seconds:30}
 show29();const applied=preview29.filter(r=>!r.skip&&r.p.ids.length)
 commit29();assert.equal(db.plans[keep].name,'保留')
 assert.equal(Object.keys(undo29).length,27)
 cleanBackup(JSON.parse(JSON.stringify(db)))
 db.done[applied[0].k]=[applied[0].p.ids[0]+'-0']
 db.plans[applied[1].k].name='修改过'
 revert29()
 assert(db.plans[applied[0].k]);assert(db.plans[applied[1].k]);assert(!db.plans[applied[2].k])
 console.log('PASS 2.9 all 48 combinations, protected dates, restore and guarded undo')
}
{
 date=new Date(2026,0,5)
 const k=key(date),prev=key(shift30(date,-28)),future=key(shift30(date,1))
 const r={kg:40,num:8,unit:'次',easy:'吃力'}
 db.logs={[prev]:{'16-0':r},[k]:{'16-0':{...r,kg:45},'16-1':{...r,kg:80}},[future]:{'16-0':{...r,kg:100}}}
 db.done={[k]:['16-0','5-0'],[prev]:['16-0'],[future]:['16-0']};db.studio={}
 const a=span30(date)
 assert.equal(a.kg,360);assert.equal(a.active,1);assert.equal(a.sets,2);assert.equal(a.logged,1)
 assert.equal(a.days[0].k,'2025-12-9')
 const wins=wins30(a.days[0].k,k)
 assert.equal(wins.length,1);assert.equal(wins[0].after,45)
 summary30();assert($('sheet').innerHTML.includes('40 → 45 kg'))
 assert($('sheet').innerHTML.includes('+40 kg'))
 finish30();assert($('sheet').innerHTML.includes('训练小结'))
 assert(home().includes('四周复盘'));assert(plans().includes('按你的训练日编排'))
 console.log('PASS 3.0 rolling window, year boundary, incomplete logs, PR isolation, recap')
}
