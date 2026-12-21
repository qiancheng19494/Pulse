const fs=require('fs'),assert=require('node:assert/strict')
const source=fs.readFileSync('app/src/main/assets/index.html','utf8').split('<script>')[1].split('</script>')[0]
function launch(value,code){
 const memory={'pulse.v1':value},els={}
 const localStorage={getItem:k=>memory[k]??null,setItem:(k,v)=>{memory[k]=v}}
 const document={body:{style:{}},getElementById:id=>els[id]??={style:{},value:'',scrollTop:0},addEventListener(){}}
 const window={scrollTo(){}},location={protocol:'file:'},setInterval=()=>{},alert=msg=>{throw Error(msg)}
 eval(source+'\n'+code)
}
for(const raw of ['{','null','{}','{"version":999}']){
 launch(raw,`assert(protected100);assert(!save());assert.equal(memory['pulse.v1'],value);assert.match(home(),/暂停写入/)`)
}
launch(null,`
 assert(!protected100);assert(home().includes('第一次使用'))
 guide100();finishGuide100();assert(!home().includes('第一次使用'))
 db.done[today()]=['16-0']
 db.done[key(shift30(new Date(),-8))]=['16-0','16-1']
 db.meals=[{day:today(),items:[{n:'privatefood',g:50,k:300,p:20}],img:'privatepic'}]
 const w=week100()
 assert.equal(w.a.sets,1);assert.equal(w.b.sets,2)
 assert.match(w.food,/150 千卡/)
 coach100();$('goal100').value='三天';draft100(2)
 assert(aiDraft.includes('三天'));assert(!aiDraft.includes('private'))
 assert.equal(pending,0)
 assert(!aiDraft.includes(ex[16][0]))
 date=shift30(date,2);aiHub('plan','test')
 proposal=[{id:16,reps:'8 次',sets:3,sec:60}]
 date=shift30(date,1);assert.throws(()=>useProposal(),/已改变/)
 beta100();mark100(2,2);mark100(1,1);report100()
 assert.match($('sheet').innerHTML,/手表联动/);assert(!$( 'sheet').innerHTML.includes('privatepic'))
`)
console.log('PASS 10.0 protected startup, first use, 14-day comparison, AI redaction, stale plan and feedback')
