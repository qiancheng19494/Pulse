
{
 assert.equal(boundary42,580);assert.equal(builtins,1200)
 assert(ex.slice(580,1200).every(x=>x.length===7&&x.every(v=>v&&!v.includes('undefined'))))
 const k=key(date),m={brand:' A',note:'B'}
 const old={version:3,goals:[2100,110],week:[0,1,2,3,4,5,6],extra:[['自建肩推','肩部','其他','8 次','准备','动作','提示']],plans:{[k]:{ids:[579,580],name:'旧版',sets:3,seconds:75,custom:{580:{sets:2,reps:'8 次',kg:35,sec:90}}}},done:{[k]:['580-0']},logs:{[k]:{'580-0':{kg:35,num:8,unit:'次',easy:'轻松'}}},studio:{[k]:{pairs:[[579,580]],rows:[]}},fav:[579,580],learn28:[580],gym28:{580:m},club41:{name:'学校',gear:[]},other41:[{name:'家',gear:[],marks:{580:m}}],meals:[],clock:{i:580,group:'580-0'}}
 const v=cleanBackup(old)
 assert.deepStrictEqual(v.fav,[579,1200]);assert.deepStrictEqual(v.learn28,[1200]);assert(v.gym28[1200]&&v.other41[0].marks[1200])
 assert(v.logs[k]['1200-0']);assert.equal(old.clock.group,'1200-0')
 assert.deepStrictEqual(v.plans[k].ids,[579,1200]);assert.equal(v.plans[k].custom[1200].kg,35);assert.equal(v.studio[k].pairs[0][1],1200)
 assert.deepStrictEqual(cleanBackup(v),v)
 const prev=Date.now;let t=prev();Date.now=()=>t
 const logs=JSON.stringify(db.logs),single=JSON.stringify(clock)
 duo42();pairSettings42();$('rest42_0').value='60';$('rest42_1').value='90';pairSave42()
 finish42(0);finish42(0);t+=20000;finish42(1)
 const d=pair42()
 assert.deepStrictEqual(d.sets,[1,1]);assert.equal(d.turn,0)
 assert.equal(left42(d,0),40);assert.equal(left42(d,1),90)
 offset42(0,15);assert.equal(left42(d,0),55);assert.equal(left42(d,1),90)
 offset42(1,0);assert.equal(left42(d,1),0)
 timers42[250]();assert.equal($('pair42_0').textContent,shortTime(55));t+=56000;timers42[250]();assert.equal($('pair42_0').textContent,'就绪')
 assert.equal(JSON.stringify(db.logs),logs);assert.equal(JSON.stringify(clock),single)
 t+=86400000;assert.deepStrictEqual(pair42().sets,[0,0]);Date.now=prev
 const p={ids:[16],sets:1,seconds:60,custom:{16:{sets:1,kg:40,reps:'8 次',sec:60}}}
 db.logs={};db.energy={}
 for(const offset of [-3,-6]){
  const dayKey=key(shift30(date,offset));db.logs[dayKey]={'16-0':{kg:40,num:8,unit:'次',easy:'轻松'}};db.done[dayKey]=['16-0'];db.plans[dayKey]=p
 }
 choose42(.5);assert.equal(progression(16,p).next,40.5)
 choose42(2.5);assert(!progression(16,p).next)
 choose42(1);db.energy[k]=2;assert(!progression(16,p).next)
 switch41(0);assert.equal(step42(),0);switch41(0);assert.equal(step42(),1)
 assert.throws(()=>cleanBackup({...v,club41:{name:'学校',gear:[],step:-1}}))
 console.log('PASS 4.2 catalog migration v3, venue references, dual timers, session expiry, fatigue and load steps')
}

