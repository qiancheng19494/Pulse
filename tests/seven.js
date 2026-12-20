{
 const oldDb=db,oldDay=date,oldPulse=window.Pulse
 date=new Date(2026,11,19)
 const k=key(date),older=key(shift30(date,-7))
 assert.equal(boundary70,700);assert.equal(tempoStart70,736)
 assert.equal(new Set(tempoParents70).size,232)
 assert.equal(builtins,1200)
 assert(ex.slice(700,1200).every(x=>x.length===7&&x.every(v=>v&&!v.includes('undefined'))))
 assert(variants.every(v=>v<catalogStart))
 assert(matches(16,'bench press'))
 scope70=2;assert(!inCatalog70(700)&&inCatalog70(736));scope70=0
 console.log('PASS 7.0 equipment index, aliases, tempo and animation parents')
 db={version:5,week:[-1,-1,-1,-1,-1,-1,-1],goals:[2100,110],plans:{[k]:{name:'A',ids:[700],seconds:60,sets:2}},extra:[['自建','胸部','器械','8 次','准备','动作','结束']],done:{[k]:['700-0'],[older]:['0-0']},fav:[700],logs:{[k]:{'700-0':{kg:10,num:8,unit:'次',easy:'轻松'}},[older]:{'0-0':{kg:5,num:8,unit:'次',easy:'轻松'}}},rest52:[{day:k,id:'700-0',goal:90,seconds:105}],meals:[],metrics:{}}
 migrate(db);migrate(db)
 assert.equal(db.rest52[0].id,'1200-0');assert.equal(db.plans[k].ids[0],1200)
 db.intervals70={1200:0}
 assert.equal(secsOf(plan(),1200),0)
 assert.equal(secsOf({...plan(),custom:{1200:{sec:35}}},1200),35)
 assert.deepEqual(cleanBackup(JSON.parse(JSON.stringify(db))).intervals70,db.intervals70)
 assert.throws(()=>cleanBackup({...db,intervals70:{1200:901}}))
 console.log('PASS 7.0 custom rest remap, zero, overrides and backup validation')
 ex.push(db.extra[0])
 const r=weekly70()
 assert.equal(r.now.kg,80);assert.equal(r.before.kg,40);assert.equal(r.delta,'+100%');assert.equal(r.bias,15)
 assert.equal(r.parts[0][0],'胸部')
 const items=[{n:'米饭',k:116,p:2.6,g:100}]
 assert.equal(scale70(items,150)[0].g,150);assert.equal(items[0].g,100)
 assert.equal(scale70(items,0),null);assert.equal(scale70([{g:6000}],200),null)
 db.meals.push({day:k,items},{day:older,items})
 assert.equal(weekly70().foodDays,1);assert.equal(diary70()[6].meal[0],116)
 report70();journal70();invite70();brand70()
 console.log('PASS 7.0 seven-day boundaries, load, meals, portions, rest variance and journal')
 let board,mode='galaxy'
 window.Pulse={trainingBoard:v=>board=JSON.parse(v),wristMode:()=>mode,wristSet:x=>mode=x,wristTest:()=>true,alertsAllowed:()=>true}
 board70();assert.equal(board.percent,50);assert(board.next.includes('第 2 组'))
 db.done[k].push('1200-1')
 assert.throws(()=>boardPick70(board.token,0),/计划已改变/)
 boardPick70(board.token,0)
 board70();assert.equal(board.percent,100);assert(!board.next)
 for(mode of ['galaxy','oppo','oppoWear','off']){
  wrist70();assert($('sheet').innerHTML.includes('手表与组间提醒'))
  for(const m of $('sheet').innerHTML.matchAll(/onclick="([^"]+)"/g))new Function(m[1])
 }
 testWrist70();assert($('test70').textContent.includes('手机已发出'))
 diagnose70();ex.pop();db=oldDb;date=oldDay;window.Pulse=oldPulse
 console.log('PASS 7.0 native board snapshots, watch profiles and diagnostics')
}
