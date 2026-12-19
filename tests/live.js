{
 const k=key(date)
 db.logs={[k]:{}};db.done={[k]:[]};db.studio={}
 db.plans[k]={ids:[0,1],name:'Test',seconds:90,sets:3}
 db.adaptive=true
 const log=(j,kg,num,easy)=>{
  $('loadKg').value=String(kg);$('amountDone').value=String(num);$('units').value='次';$('effort').value=easy
  confirmSet(0,j)
 }
 log(0,30,10,'吃力')
 assert.equal(clock.total,135);assert(feedback27().includes('适中'))
 log(1,30,11,'吃力')
 assert.equal(clock.total,150)
 pauseClock();adjust(15);const paused=remain()
 rate27(0);assert.equal(clock.pause,paused-60)
 rate27(0);assert.equal(clock.pause,paused-60)
 rate27(2);assert.equal(clock.pause,paused)
 assert.equal(volume(),630)
 $('loadKg').value='40';preview27(0,1);assert($('project27').textContent.includes('740 kg'))
 assert(record27(0,'0-1',{kg:40,num:11,unit:'次'}).includes('负重新高'))
 assert(!record27(0,'0-1',{kg:30,num:11,unit:'次'}))
 assert(record27(0,'0-1',{kg:30,num:13,unit:'次'}).includes('容量新高'))
 log(1,40,11,'适中');assert.equal(volume(),740);assert.equal(clock.pause,paused-45)
 db.studio[k]={pairs:[],rows:[{i:0,drop:true,kg:20,num:8,unit:'次/侧',round:1},{i:0,drop:false,kg:20,num:8,unit:'次',round:-1}]}
 assert.equal(breakdown27()[0].drop,320);assert.equal(volume(),1060)
 toggleSet(0,1);assert.equal(volume(),300);assert(!feedback27())
 db.adaptive=false;log(1,40,11,'吃力');assert.equal(clock.total,90);assert(!feedback27())
 assert(music27().includes('audio/*'))
 let commands=[];window.Pulse={media:i=>{commands.push(i);return true}}
 play27(1);play27(0);play27(-1);assert.deepEqual(commands,[1,0,-1])
 delete window.Pulse
 console.log('PASS 2.7 paused adaptive rest, manual offset, set edits, volume, PR, undo and media bridge')
}
