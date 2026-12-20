
const fs=require('fs'),assert=require('node:assert/strict')
const location={protocol:'file:'},window={scrollTo(){}},els={},document={body:{style:{}},getElementById(id){return els[id]??={value:'',style:{},scrollTop:0}},addEventListener(){}}
const setInterval=()=>{},alert=msg=>{throw Error(msg)}
let raw
const localStorage={getItem(k){return k==='pulse.v1'?raw:null},setItem(k,v){if(k==='pulse.v1')raw=v}}
function launch(path,code){return eval(fs.readFileSync(path,'utf8').split('<script>')[1].split('</script>')[0]+'\n'+code)}
async function test(path,previous){
 const fixture={
 version:3,extra:[['测试器械','背部','其他','10 次','准备','训练','还原']],
 goals:[2000,100],week:[0,1,2,3,4,5,6],meals:[],fav:[579,580],learn28:[580],
 gym28:{580:{brand:'学校器械',note:'A01',seat:'4'}},club41:{name:'学校',gear:[]},
 other41:[{name:'家',gear:[],marks:{580:{brand:'家中器械',note:'D02',seat:'7'}}}],
 plans:{'2026-11-1':{name:'自建',ids:[580],sets:1,seconds:60}},
 logs:{'2026-11-1':{'580-0':{kg:25,num:10,unit:'次',easy:'适中'}}},done:{'2026-11-1':['580-0']}
 }
 const input=JSON.parse(JSON.stringify(fixture).replaceAll('580',({3:'580',4:'640',5:'700'})[previous]))
 input.version=previous
 raw=JSON.stringify(input)
 const encrypted=await launch(process.argv[previous-1]||path,"packBackup("+JSON.stringify(input)+",'temporary-test-password')")
 raw=JSON.stringify(input)
 launch(path,`assert.equal(ex[1200][0],'测试器械');assert.equal(db.gym28[1200].seat,'4')
 assert.equal(historyFor(1200,'2026-11-2')[0].rows[0].kg,25)
 assert.equal(historyFor(580,'2026-11-2').length,0);switch41(0);assert.equal(db.gym28[1200].seat,'7');save()`)
 launch(path,`assert.equal(ex[1200][0],'测试器械');assert.deepEqual(db.fav,[579,1200])
 assert.equal(db.gym28[1200].seat,'7');assert.equal(db.other41[0].marks[1200].seat,'4');save()`)
 const restored=await launch(path,"unpackBackup("+JSON.stringify(encrypted)+",'temporary-test-password')")
 assert.equal(restored.version,6);assert.equal(restored.other41[0].marks[1200].seat,'7')
 assert.equal(restored.logs['2026-11-1']['1200-0'].kg,25)
 launch(path,`date=shift30(new Date(),60);config29.duration=2;builder29();$('seconds29').value='90';show29();commit29();assert.equal(Object.keys(db.undo43).length,56)`)
 launch(path,`assert.equal(Object.keys(undo29).length,56);revert29();assert.equal(Object.keys(db.plans).length,1)`)
 console.log('PASS',previous===5?'格式 5':previous===4?'4.2':'4.1','→ 7.0 cycle undo, cold start, venue switch, restart and encrypted restore',path)
}
async function run(){for(const version of [3,4,5])for(const path of ['app/src/main/assets/index.html'])await test(path,version)}
run().catch(e=>{console.error(e);process.exitCode=1})
