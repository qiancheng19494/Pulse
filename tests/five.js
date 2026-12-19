{
 const c={kind:0,n:0,stage:0,frames:[]}
 const pose=b=>Array.from({length:33},(_,i)=>({x:i===27&&b?.8:.5,y:i===23?.2:i===27&&!b?.8:.5,visibility:i%2}))
 for(const [i,b] of [0,0,1,1,0,0].entries())assert.equal(measure50(c,pose(b),110*i,480,640).angle,b?90:180)
 assert.equal(c.n,1)
 measure50(c,pose(1),700,480,640);measure50(c,pose(1),810,480,640)
 assert.equal(measure50(c,null,2000,480,640),null)
 measure50(c,pose(0),2100,480,640);measure50(c,pose(0),2200,480,640)
 assert.equal(c.n,1)
 measure50(c,pose(0),24000,480,640);assert.equal(c.frames.length,1)
 let stopped=0
 live50={...c,stream:{getTracks:()=>[{stop(){stopped++}}]},engine:{close(){stopped++}}}
 const old=live50
 shutdown40();assert.equal(stopped,2);assert.equal(old.frames.length,0);assert.equal(live50,null)
 const code='4006381333931'
 const bits='101'+[...'LGLLGG'].map((x,i)=>(x==='L'?eanL50:eanG50)[code[i+1]]).join('')+'01010'+[...code.slice(7)].map(n=>eanR50[n]).join('')+'101'
 const rail=[...('0000'+bits+'0000')].flatMap(v=>Array(3).fill(v==='1'?10:240))
 assert.equal(readRail50(rail),code);assert.equal(readRail50(rail.reverse()),code);assert.equal(readRail50(rail.map(()=>120)),'')
 const list=canteenList50(7,true)
 assert(list.length&&list.every((x,j)=>x.cost<=7&&(x.i<3||x.i>=6)&&(!j||list[j-1].rate>=x.rate)))
 const t=Date.parse('2026-12-20T16:00:00Z')
 assert.equal(score50(t).week,score50(t-1).week+1)
 date=new Date()
 const k=key(date)
 db.plans[k]={name:'test',ids:[0],sets:3,seconds:60,custom:{0:{kg:20,reps:'30秒'}}}
 db.done[k]=[];db.logs[k]={}
 let args,progress,scheduled=0
 window.Pulse={schedule(){scheduled++},setScreen50(...a){args=a},progress50(...a){progress=a}}
 openSet50();assert.deepEqual(args.slice(3,6),['秒',2000,30])
 db.plans[k].sets=2;assert.throws(()=>setResult50(1500,30,2),/变化/)
 assert(!has(0,0));openSet50();setResult50(1500,30,2)
 assert.deepEqual(db.logs[k]['0-0'],{kg:15,num:30,unit:'秒',easy:'适中'})
 assert(scheduled>0&&remain()>0);db.widget50=true;widget50();assert.deepEqual(progress,[true,1,2])
 console.log('PASS 5.0 pose, occlusion, stream cleanup, EAN-13, meals, week, native timed set, stale result, widget')
}
