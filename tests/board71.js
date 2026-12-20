{
 const prev={db,date,clock,pulse:window.Pulse,now:Date.now}
 date=new Date();clock={}
 const k=today(),yesterday=key(shift30(date,-1)),next=key(shift30(date,1)),later=key(shift30(date,2))
 const make=()=>({name:'上肢日',ids:[16],sets:2,seconds:60,custom:{16:{kg:40,reps:'8 次',sets:2,sec:60}}})
 db={version:6,week:Array(7).fill(-1),goals:[2100,100],done:{},logs:{},plans:{[k]:make(),[next]:make(),[later]:make()},metrics:{},meals:[],fav:[],energy:{},rest52:[]}
 let board,shown=0,now=Date.now(),updates=[],delta=''
 Date.now=()=>now
 window.Pulse={trainingBoard:v=>{board=JSON.parse(v);shown++},setScreen50:()=>{},schedulePlus:()=>{},changes:()=>{const d=delta;delta='';return d},boardClock:(...args)=>updates.push(args)}
 board70();const first=board.token
 boardPick70(first,-1);assert(pendingSet50.board)
 setResult50(-1,0,0)
 assert.equal(shown,2);assert(!db.done[k])
 boardPick70(board.token,-1);setResult50(4000,8,2)
 assert.equal(shown,3);assert.equal(board.percent,50);assert.equal(board.seconds,60)
 const t=board.token,end=board.end
 dismissBoard71(first);assert.equal(boardState70.token,t)
 boardRest71(first,end,false,2);assert.equal(remain(),60)
 boardRest71(t,end,false,2);assert.equal(remain(),75)
 boardRest71(t,end,false,3);assert.equal(remain(),75)
 now+=3000;boardRest71(t,clock.end,false,1);assert.equal(clock.pause,72)
 now+=5000;boardRest71(t,clock.end,true,0);assert.equal(remain(),57)
 boardRest71(t,clock.end,true,1);assert.equal(remain(),57);assert(!clock.pause)
 const before=clock.end
 delta=before+','+(before+15000)
 boardRest71(t,before,false,3);assert.equal(remain(),72)
 assert.equal(updates.at(-1)[2],72)
 boardRest71(t,clock.end,false,4);assert.equal(db.rest52[0].seconds,8);assert(!remain())
 assert.equal(db.done[k].length,1)
 boardPick70(t,-1);setResult50(4000,8,2);assert.equal(board.percent,100);assert(!remain())
 dismissBoard71(board.token);assert(!boardState70)
 console.log('PASS 7.1 quick log, cancel, ring, stale commands, watch sync, pause and rest capture')
 db.plans[yesterday]=make()
 db.logs[yesterday]=JSON.parse(JSON.stringify(db.logs[k]))
 db.done[yesterday]=[...db.done[k]]
 const list=upcoming71()
 assert.deepEqual(list.map(r=>r.k),[next,later]);assert.equal(list[0].recent,1)
 nextCoach71();openCoach71(list[0].d.getTime())
 assert.equal(key(date),next);assert.equal(session53().rows[0].next,41)
 db.logs[k]['16-1'].easy='吃力'
 assert.equal(upcoming71()[0].hard,1);assert.equal(session53().rows[0].next,40)
 db.done[next]=['16-0'];assert.equal(upcoming71()[0].k,later)
 const frozen=JSON.stringify(db)
 openCoach71(list[0].d.getTime());assert.equal(JSON.stringify(db),frozen)
 date=prev.date;db=prev.db;clock=prev.clock;window.Pulse=prev.pulse;Date.now=prev.now
 console.log('PASS 7.1 next two weeks, same-day history, effort and started day exclusion')
}
