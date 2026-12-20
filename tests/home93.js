{
 const prior={db,date}
 try{
  date=new Date()
  const k=today(),p={name:'<测试>',ids:[16],sets:2,seconds:90}
  db={...db,plans:{[k]:p},done:{},goals:[2100,100],meals:[]}
  const start=summary93()
  assert(start.includes(esc(p.name))&&!start.includes(p.name)&&start.includes('按组训练'))
  for(const action of ['train','timerPage','newMeal','wrist70'])assert(start.includes('onclick="'+action+'()"'))
  assert.equal((home().match(/class="card ringbox"/g)||[]).length,1)
  assert.equal((calendar().match(/aria-pressed="true"/g)||[]).length,1)
  db.done[k]=['16-0']
  assert(summary93().includes('继续训练'))
  db.done[k].push('16-1')
  assert(summary93().includes('查看记录'))
  p.ids=[]
  assert(summary93().includes('安排训练')&&!summary93().includes('NaN'))
  console.log('PASS 9.3 daily rings, shortcuts, calendar, start, resume, complete and rest day')
 }finally{db=prior.db;date=prior.date}
}
