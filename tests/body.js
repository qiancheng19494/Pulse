{
 const image={width:308,height:510,data:new Uint8ClampedArray(308*510*4)}
 const cv=$('body26')
 cv.getContext=()=>({createImageData:()=>image,putImageData(){}})
 atlas26()
 const front=paint26(image,0,0,[]),back=paint26(image,Math.PI,1,[])
 const at=(hit,x,y)=>hit[Math.round(y*510/216)*308+154+Math.round(x*510/216)]
 for(const [i,x,y] of [[0,11,52],[2,27,46],[3,33,65],[4,5,78],[6,12,133]])assert.equal(at(front,x,y),i)
 assert.equal(at(back,11,55),1);assert.equal(at(back,10,108),5)
 for(const angle of [1.57,3.3,5.3])assert(paint26(image,angle,2,[0,1,2]).some(m=>m===6))
 pick26(5);feel26(2)
 assert.equal(cleanBackup(JSON.parse(JSON.stringify(db))).recovery[today()][5],2)
 assert.throws(()=>cleanBackup({...db,recovery:{[today()]:[4,0,0,0,0,0,0]}}))
 feel26(2);assert(!db.recovery[today()])
 assert.equal(regionHistory(regions26.indexOf(ex[0][1])).sets,1)
 db.metrics={'2026-1-1':[75,17,70,null,null,null,null],'2026-2-1':[74.2,17.5,null,null,null,null,null]}
 compare26()
 assert($('sheet').innerHTML.includes('0.5 个百分点'))
 assert.equal(changes26('2026-1-1','2026-2-1')[0].delta,-.8)
 assert.strictEqual(changes26('2026-1-1','2026-2-1')[2].delta,null)
 console.log('PASS 2.6 front/back hit tests, rotation, recovery, validation and measurement comparison')
}
