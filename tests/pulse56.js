{
 const original=db,prevDate=date,previousClock=clock,bridge=window.Coach
 date=new Date();clock={}
 const k=key(date),ago=n=>key(shift30(date,-n))
 const plan56={name:'测试计划',ids:[16],sets:2,seconds:60,custom:{16:{kg:40,reps:'8 次',sets:2,sec:60}}}
 db={version:5,goals:[2000,100],week:Array(7).fill(-1),done:{},logs:{},plans:{[k]:plan56},metrics:{},fav:[],extra:[],meals:[],rest52:[],energy:{}}
 for(const age of [1,3]){
  const d=ago(age)
  db.done[d]=['16-0','16-1'];db.logs[d]={}
  for(const id of db.done[d]){
   db.logs[d][id]={kg:40,num:8,unit:'次',easy:'适中'}
   db.rest52.push({id,day:d,seconds:110,goal:60})
  }
 }
 const buttons56=()=>{
  const html=$('sheet').innerHTML
  for(const [,code] of html.matchAll(/on(?:click|input|change)="([^"]+)"/g))new Function(code)
 }
 coach53();buttons56()
 assert.deepEqual([preview53.rows[0].next,preview53.rows[0].target],[41,90])
 assert.throws(()=>apply53(),/勾选/)
 $('pick530').checked=true;apply53()
 assert.equal(plan().custom[16].sec,90);assert.equal(plan().custom[16].kg,41)
 assert.deepEqual(cleanBackup(JSON.parse(JSON.stringify(db))).plans[k],plan())
 revert53();assert.equal(plan(),plan56)
 coach53();db.energy[k]=2;apply53();assert.equal(plan(),plan56)
 assert.equal(session53().rows[0].next,40)
 db.done[k]=['16-0'];assert(session53().lock);db.done[k]=[]
 clock={pause:10};assert(session53().lock);clock={}
 const sent=[]
 window.Coach={ready:()=>true,send:(...args)=>sent.push(args)}
 query53();assert.equal(sent.length,0);assert(aiDraft.length<=700)
 $('promptAI').value=aiDraft;requestAI();assert.equal(sent[0][2],'')
 aiReply(pending,'建议','');assert.equal(plan(),plan56)
 console.log('PASS 5.3 local coaching, preview, opt-in send, guarded edits, undo and backup')
 newMeal(false);meal.img='data:image/jpeg;base64,TEST'
 const item={n:'牛奶',grams:50,energy:209.2,unit:'kJ',protein:3}
 assert.deepEqual(label54(JSON.stringify(item)).items,[{n:'牛奶',g:50,k:100,p:6}])
 assert.equal(label54(JSON.stringify({...item,energy:100,unit:'kcal'})).items[0].k,200)
 for(const bad of [{unit:'ml'},{grams:0},{protein:null},{energy:99999},{protein:51},{energy:-1}])assert.throws(()=>label54(JSON.stringify({...item,...bad})))
 aiHub('label');$('promptAI').value='';requestAI();assert.equal(sent[1][2],meal.img)
 aiReply(pending,JSON.stringify(item),'');buttons56();assert.equal(meal.items.length,0)
 $('eat540').checked=true;$('gram540').value='75';total54();assert($('total54').textContent.includes('75 千卡'))
 useProposal();useProposal();assert.equal(meal.items.length,1);assert.equal(db.meals.length,0)
 const result=JSON.stringify({items:[{n:'<img>',g:25,k:300,p:3},{n:'米饭',g:150,k:100,p:2}]})
 aiHub('photo');requestAI();aiReply(pending,result,'')
 assert(!$('sheet').innerHTML.includes('<img>'))
 $('eat540').checked=false;$('eat541').checked=true;$('gram541').value='-1'
 assert.throws(()=>useProposal());$('gram541').value='125';useProposal()
 assert.deepEqual(meal.items.map(x=>x.g),[75,125])
 aiHub('photo');requestAI();aiReply(pending,result,'');meal.img='other';assert.throws(()=>useProposal(),/变化/)
 aiHub('label');requestAI();const expired=pending;closeSheet();aiReply(expired,JSON.stringify(item),'');assert(!proposal)
 const used=sent.length
 window.Coach=undefined;newMeal(false);manual54();buttons56()
 for(const [id,value] of Object.entries({name:'面包',base:'50',unit:'kJ',energy:'209.2',taken:'75',protein:'3'}))$(id+'54').value=value
 calculate54();assert.equal(meal.items.length,0);assert($('calc54').textContent.includes('75 千卡'))
 $('base54').value='';calculate54(true);assert.equal(meal.items.length,0)
 $('base54').value='50';calculate54(true)
 assert.equal(sent.length,used);assert.deepEqual(stats(meal.items),[75,4.5])
 console.log('PASS 5.4 mocked label, units, bounds, meal selection, stale responses and double-submit')
 for(const [age,v] of [[-1,111],[0,72],[6,74],[7,78],[13,80],[14,200]])db.metrics[ago(age)]=[v,null,null,null,null,null,null]
 const r=periods55(0,7)
 assert.deepEqual([r.now,r.before,r.change],[73,79,-6])
 assert.equal(periods55(1,7).change,null)
 delete db.metrics[ago(7)];assert.equal(periods55(0,7).change,null)
 for(const n of [7,14,28])for(let i=0;i<7;i++){insight55(n,i);buttons56();assert(!/NaN|Infinity/.test($('sheet').innerHTML))}
 console.log('PASS 5.5 period boundaries, excluded future dates, missing values and 21 charts')
 assert(home().includes('私教调整')&&home().includes('拍照记录'))
 const styles={};$('float40').dataset={};$('float40').style.setProperty=(name,v)=>styles[name]=v
 clock={total:60,pause:30};paintTime();assert.equal(styles['--remaining56'],'50%')
 clock={};paintTime();assert($('float40').hidden)
 console.log('PASS 5.6 dashboard and capsule progress')
 db=original;date=prevDate;clock=previousClock;window.Coach=bridge
}