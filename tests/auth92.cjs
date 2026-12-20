const assert=require('node:assert/strict')
const source=require('fs').readFileSync('app/src/main/assets/index.html','utf8')
const els={},$=id=>els[id]??={value:'',focus(){this.focused=true},setAttribute(k,v){this[k]=v}}
const esc=String,studio=()=>{},button=label=>label
let html,profile=null,requests=[],resolve
function modal(title,body){
 html=body
 const submit={textContent:'登录'}
 const fields=['loginName','loginPass','confirm92'].map(id=>{delete els[id];return $(id)})
 els.form92={dataset:{},querySelectorAll:()=>fields,querySelector:()=>submit,parentElement:{querySelectorAll:()=>[submit,...fields]}}
}
function api(...args){
 requests.push(args)
 return new Promise(ok=>resolve=ok)
}
eval(source.slice(source.indexOf('function field92('),source.indexOf('function signOut(')))
async function check(){
 account()
 assert.match(html,/current-password/)
 assert.doesNotMatch(html,/id="confirm92"/)
 $('loginPass').value='private-test'
 auth92(true,'Test_1')
 assert.equal($('loginName').value,'Test_1')
 assert.equal($('loginPass').value,'')
 assert.match(html,/id="confirm92"/)
 await loginCloud(true)
 assert.ok($('loginPass').focused)
 $('loginPass').value='private-test'
 await loginCloud(true)
 assert.ok($('confirm92').focused)
 assert.equal(requests.length,0)
 $('confirm92').value='private-test'
 const pending=loginCloud(true)
 await loginCloud(true)
 assert.deepEqual(requests,[['register',{name:'test_1',password:'private-test'}]])
 resolve({token:'first',rev:0,saved:false})
 await pending
 assert.match(html,/syncAgain/)
 assert.doesNotMatch(html,/private-test|公测管理/)
 assert.equal(profile.name,'test_1')
 profile=null
 account()
 $('loginName').value='a!!'
 await loginCloud(false)
 assert.ok($('loginName').focused)
 $('loginName').value='valid'
 $('loginPass').value='private-test'
 const retry=loginCloud(false)
 resolve(Promise.reject(Error('请稍后再试')))
 await retry
 assert.equal($('error92').textContent,'请稍后再试')
 assert.equal($('form92').querySelector().disabled,false)
 const late=loginCloud(false)
 account()
 resolve({token:'expired'})
 await late
 assert.equal(profile,null)
 assert.deepEqual(requests.at(-1),['logout',{},'expired'])
 console.log('PASS 9.2 account modes, validation, duplicate submit, error retry and late response')
}
check().catch(e=>{console.error(e);process.exitCode=1})
