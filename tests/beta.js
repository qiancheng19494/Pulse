date=new Date(2026,9,22)
let kk=key(date)
db.plans[kk]={name:'复合测试',ids:[0,1,2],sets:2,seconds:90}
db.done[kk]=[];db.logs[kk]={}
pairUp(0,2)
assert.deepEqual(nextSet(plan()),[0,0])
$('auxKg').value='20';$('auxNum').value='8';logExtra(0,0,false)
assert.equal(volume(),0)
db.logs[kk]['0-0']={kg:50,num:10,unit:'次',easy:''}
toggleSet(0,0);assert.equal(remain(),0);assert.deepEqual(nextSet(plan()),[2,0])
toggleSet(2,0);assert(remain()>=89);assert.deepEqual(nextSet(plan()),[0,1])
logExtra(0,1,true);assert.equal(volume(),660)
assert.equal(ton({unit:'次/侧',kg:10,num:8}),160)
assert.equal(ton({unit:'秒',kg:10,num:8}),0)
assert.equal(cleanBackup(db).studio[kk].rows.length,2)
toggleSet(0,0);assert.equal(volume(),0)
for(let i=0;i<builtins;i++)if(familyOf(i))for(let t of [0,.5,1]){
 let pts=pose(i,t,true)
 for(let p of [pts.left,pts.right,pts.far,pts.near])assert(p.length===3&&p.flat().every(Number.isFinite))
}
studio();account();updatePage();review()
console.log('PASS 2.0 supersets, rest, drop sets, warmups, volume, 3D, backup, menus')
visionPhoto='data:image/jpeg;base64,AAAA'
aiHub('vision','请识别器械');$('promptAI').value=aiDraft;requestAI()
assert.equal(requests.at(-1)[2],visionPhoto)
aiReply(pending,'测试结果',false,[10,20,0]);assert.equal(aiResult,'测试结果')
recap();$('promptAI').value=aiDraft;requestAI();assert.equal(requests.at(-1)[2],'')
assert(requests.at(-1)[1].includes('复盘本周训练'))
console.log('PASS simulated equipment photo and recap image isolation')
let orbitTest={textContent:'暂停'}
toggleModel(orbitTest);assert.equal(orbitTest.textContent,'播放')
toggleModel(orbitTest);assert.equal(orbitTest.textContent,'暂停')
assert(text.includes("button('暂停','toggleModel(this)'"))
console.log('PASS orbit button and handler')
const oldExercise=['自建','背部','其他','10 次','a','b','c']
const fixture={...db,version:2,extra:[oldExercise],plans:{[kk]:{name:'迁移',ids:[16,226],sets:2,seconds:60,custom:{226:{sets:2,reps:'10 次',kg:5,sec:30}}}},fav:[226],done:{[kk]:['226-0']},logs:{[kk]:{'226-0':{kg:5,num:9,easy:'轻松',unit:'次'}}},studio:{[kk]:{pairs:[[16,226]],rows:[{i:226,drop:false,round:-1,kg:3,num:8,unit:'次'}]}},clock:{i:226,group:'226-0'}}
const migrated=cleanBackup(fixture)
assert.equal(fixture.clock.group,'1200-0')
assert.equal(migrated.plans[kk].custom[1200].kg,5)
assert.equal(migrated.logs[kk]['1200-0'].num,9)
assert.equal(migrated.studio[kk].pairs[0][1],1200)
assert.equal(migrated.studio[kk].rows[0].i,1200)
assert.deepEqual(cleanBackup(migrated),migrated)
assert(ex.slice(226,builtins).every(row=>row[5]&&!row[5].includes('undefined')))
assert(promptFor('plan','示例').length+700<12000)
db.adaptive=true
db.logs[kk]['0-0']={kg:40,num:10,easy:'吃力',unit:'次'}
assert.equal(restFor(plan(),0,0),135)
assert.equal(restFor({...plan(),seconds:0},0,0),0)
assert.equal(restFor({...plan(),seconds:900},0,0),900)
db.adaptive=false
assert.equal(restFor(plan(),0,0),90)
startClock(60,1);let previousEnd=clock.end
window.Pulse={changes:()=>previousEnd+','+(previousEnd+15000)}
tick();assert.equal(remain(),75)
window.Pulse.changes=()=>clock.end+',0'
tick();assert.equal(remain(),0)
delete window.Pulse
focusMode();assert($('sheet').innerHTML.includes('记录实绩'))
db.done[kk].push('0-0')
assert.equal(prList(0)[0].kg,40)
replaceOne(0,85)
assert.equal(mate(85),2);assert.equal(plan().custom[85].kg,0)
assert.equal(prList(0)[0].kg,40)
console.log('PASS 2.3 migration, AI limit, PR, replacement, adaptive rest and notification adjustments')
