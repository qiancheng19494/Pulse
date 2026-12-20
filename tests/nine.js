{
 const old={date,db,clock,pulse:window.Pulse,get:localStorage.getItem,set:localStorage.setItem,remove:localStorage.removeItem}
 date=new Date();clock={}
 const k=today(),p={name:'上肢',ids:[16],sets:3,seconds:75,custom:{16:{sets:3,reps:'10 次',sec:75}}}
 db={version:6,week:Array(7).fill(-1),goals:[2100,100],done:{},logs:{},plans:{[k]:p},metrics:{},meals:[],fav:[],energy:{},rest52:[]}
 let board
 window.Pulse={trainingBoard:s=>{board=JSON.parse(s)},schedulePlus(){},receiveSet(){}}
 const items={}
 localStorage.getItem=id=>items[id];localStorage.setItem=(id,v)=>{items[id]=v};localStorage.removeItem=id=>{delete items[id]}
 health40()
 healthReply40(0,null,3600000,1800000)
 assert.deepEqual(previewHealth90.a,[0,60,null,30])
 assert(!items[healthKey90]);keepHealth90()
 assert.deepEqual(savedHealth90()[k],[0,60,null,30])
 assert(!JSON.stringify(db).includes('health90'))
 const expired=key(shift30(date,-7))
 items[healthKey90]=JSON.stringify({...savedHealth90(),[expired]:[0,1,2,3]})
 assert(!savedHealth90()[expired]);assert(!JSON.parse(items[healthKey90])[expired])
 const priorConfirm=globalThis.confirm
 try{globalThis.confirm=()=>true;clearHealth90()}finally{
  if(priorConfirm===undefined)delete globalThis.confirm
  else globalThis.confirm=priorConfirm
 }
 assert(!items[healthKey90])
 console.log('PASS 9.0 opt-in local snapshots, missing values, zero, retention, deletion')
 const makeCode=head=>head+Array.from({length:10},(_,n)=>n).find(n=>validBarcode(head+n))
 const code=makeCode('290161121000')
 assert.deepEqual(parseBatch90(code),{kg:40.25,nums:[12,10]})
 assert.deepEqual(parseBatch90(makeCode('290161121008')).nums,[12,10,8])
 assert.equal(parseBatch90(makeCode('298001121008')),null)
 assert.equal(parseBatch90(makeCode('290160001008')),null)
 assert.equal(parseBatch90(code.slice(0,-1)+(Number(code.slice(-1))+1)%10),null)
 watchImport80();receiveSet90(code);assert(!db.done[k])
 reviewBatch90(0);p.name='改动';commitBatch90();assert(!db.done[k])
 receiveSet90(code);reviewBatch90(0);commitBatch90()
 assert.equal(db.done[k].length,2);assert.equal(volume(),885.5);assert(!remain())
 assert(board.undo&&board.repeat)
 const token=board.token
 boardPick70(token,-9);assert.equal(db.done[k].length,3);assert(!remain())
 boardPick70(token,-9);assert.equal(db.done[k].length,3)
 boardPick70(board.token,-10);assert.equal(db.done[k].length,2)
 watchImport80();receiveSet90(code);assert.equal(batch90.groups.length,0)
 recap90();assert($('sheet').innerHTML.includes('885.5'))
 console.log('PASS 9.0 Bluetooth draft, batch limits, checksum, stale plan, repeated tap and undo')
 db.done[k]=['16-0'];delete db.logs[k]['16-1']
 board70();boardPick70(board.token,-9);assert.equal(remain(),75)
 assert.equal(db.logs[k]['16-1'].num,12)
 boardPick70(board.token,-10);assert.equal(db.done[k].length,1);assert(!remain())
 board70();db.logs[k]['16-0'].num=7
 boardPick70(board.token,-9);assert.equal(db.done[k].length,1)
 console.log('PASS 9.0 repeat starts timer, undo cancels, stale performance ignored')
 undo90=null;batch90=null;boardState70=null
 date=old.date;db=old.db;clock=old.clock;window.Pulse=old.pulse
 localStorage.getItem=old.get;localStorage.setItem=old.set;localStorage.removeItem=old.remove
}
