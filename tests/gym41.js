
{
 clock={};db.clock=clock
 db.gym28={23:{brand:'力健',note:'A07',seat:'4档',pin:'6',angle:'15°'}}
 edit41(true);$('club41').value='校园';$('gear41_'+gears41().indexOf('哑铃')).checked=true;commit41(true)
 assert.equal(here41().name,'校园')
 assert(!db.gym28[23]);assert(available41(8))
 const clone=cleanBackup(JSON.parse(JSON.stringify(db)))
 assert.equal(clone.other41[0].marks[23].seat,'4档')
 assert.throws(()=>cleanBackup({...clone,other41:[{...clone.other41[0],marks:{23:{brand:'<script>',note:''}}}]}))
 switch41(0);assert(marked41(23).includes('15°'));assert(matches(23,'4档'))
 switch41(0);only41=true;gear='不限器械';filter='全部';known28=false
 assert(!browse('').includes(ex[16][0]))
 only41=false
 const k=key(date)
 db.plans[k]={name:'试练',ids:[16,20,23],sets:3,seconds:75,custom:{16:{kg:70,sets:4,sec:120,reps:'8 次'}}}
 db.studio[k]={pairs:[[16,20]],rows:[]};db.done[k]=['23-0']
 const rows=proposed41(),j=rows.find(a=>a[0]===16)[1]
 assert(j!=null&&ex[j][2]==='哑铃');assert.equal(rows.find(a=>a[0]===23)[1],null)
 assert.equal(new Set(rows.filter(a=>a[1]!=null).map(a=>a[1])).size,rows.filter(a=>a[1]!=null).length)
 check41();$('pick41_16').checked=true;apply41()
 assert.deepStrictEqual(plan().ids,[j,20,23]);assert.deepStrictEqual(extras().pairs,[[j,20]])
 assert.equal(plan().custom[j].kg,0);assert.equal(setsOf(plan(),j),4);assert.equal(secsOf(plan(),j),120)
 assert.deepStrictEqual(db.done[k],['23-0'])
 const previous=window.Pulse;window.Pulse=null
 db.five41=true;db.buzz=true;clock={end:Date.now()+5000,total:20}
 restSignals(5);assert.equal(clock.last41,5);clock.pause=4;restSignals(4);assert.equal(clock.last41,5)
 delete clock.pause;restSignals(12);assert.equal(clock.last41,undefined)
 db.buzz=false;restSignals(3);assert.equal(clock.last41,undefined)
 window.Pulse=previous;clock={}
 assert.equal(cleanBackup(JSON.parse(JSON.stringify(db))).five41,true)
 console.log('PASS 4.1 venue isolation, validated backup, filtered search, plan preview, superset, completed sets and countdown')
}

{
 for(const html of [gymBar28(),library()]){
  assert(html.includes("只看本馆"))
  for(const [,code] of html.matchAll(/on(?:click|input|change)="([^"]*)"/g))new Function(code)
 }
 tools40();assert($('sheet').innerHTML.includes('我的健身房'))
 clubs41();assert($('sheet').innerHTML.includes('检查当日计划'))
 timerSettings();assert($('sheet').innerHTML.includes('最后 5 秒'))
 const prior=db.other41
 assert.throws(()=>cleanBackup({...db,other41:[...prior,...prior]}))
 assert.throws(()=>cleanBackup({...db,other41:Array(10).fill(prior[0])}))
 const old=JSON.parse(JSON.stringify(db))
 delete old.club41;delete old.other41;delete old.five41
 old.gym28={23:{brand:'力健',note:'机位07'}}
 assert.deepStrictEqual(cleanBackup(old).gym28,old.gym28)
 const pulse41=window.Pulse,events=[]
 window.Pulse={countdown41:on=>events.push(on),schedulePlus:(...args)=>events.push(args[0])}
 clock={pause:6,total:10};db.five41=true;nativeTimer();assert.deepStrictEqual(events,[true,0])
 clock={};window.Pulse=pulse41
 console.log('PASS 4.1 inline button syntax, legacy equipment, duplicate venues and paused native bridge')
}
