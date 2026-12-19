{
 date=new Date()
 const k=key(date)
 db.plans[k]={name:'今天',ids:[16,7],sets:2,seconds:60}
 db.done[k]=['16-0']
 clock={day:k,i:16,group:'16-0',pause:40,total:60}
 assert(cue40().includes('第2组'))
 listening40=clock;heard40('增加十五秒');assert.equal(remain(),55)
 listening40=clock;heard40('减15秒');assert.equal(remain(),40)
 const color=[210,30,40],pix=new Uint8ClampedArray(240*180*4)
 for(let j=22;j<36;j++)for(let i=62;i<80;i++)pix.set(color,4*(j*240+i))
 assert.equal(trace40(pix,[0,255,0],240,180),null)
 const point=trace40(pix,color,240,180);assert(Math.abs(point[0]-70)<1)
 const c={a:[0,0],b:[0,90],n:0,stage:0,seen:0,path:[]}
 ;[[0,0],[0,6],[0,45],[0,0],[0,90],[0,87],[0,0]].forEach((p,j)=>rep40(c,p,400*j))
 assert.equal(c.n,1);rep40(c,[0,90],3600);rep40(c,null,4500);rep40(c,[0,0],5000)
 assert.equal(c.n,1)
 let stopCount=0;cam40={stream:{getTracks:()=>[{stop(){stopCount++}}]}}
 tools40();assert.equal(stopCount,1);assert($('sheet').innerHTML.includes('训练搭子'))
 ;[daily40,photosCheck,health40,wardrobe40,privacy40,ledger40,camera40,friends40,()=>strength40(16)].forEach(f=>f())
 function photosCheck(){assert(!JSON.stringify(db).includes('PulseLocalPhotos40'))}
 assert.deepStrictEqual(template40({...db.plans[k],custom:{16:{kg:80}}}),{ids:[16,7],sets:2,seconds:60})
 assert.equal(template40({ids:[580]}),null)
 db.money40={'2026-1-8':[501,300],'2026-10-8':[3000,1000]}
 assert.deepStrictEqual(month40('2026-1-30'),[501,300])
 db.hat40=1;db.pref40='每周三次';db.limit40=90000
 assert(memory40().includes('每周三次'));assert(memory40().length<=700)
 const x=cleanBackup(JSON.parse(JSON.stringify(db)))
 assert.equal(x.money40['2026-1-8'][0],501)
 assert.throws(()=>cleanBackup({...x,hat40:8}))
 assert.throws(()=>cleanBackup({...x,money40:{'2026-1-8':[0,-1]}}))
 assert(home().includes('训练中心'))
 assert(diet().includes('校园账本'))
 console.log('PASS 4.0 local tracking, dropout, stop camera, privacy, voice, expense, coaching, backups and partner template')
}
