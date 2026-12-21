const fs=require('fs'),assert=require('assert'),els={},document={body:{style:{}},getElementById(id){return els[id]??={value:'',style:{},scrollTop:0}},addEventListener(){}},window={scrollTo(){}},localStorage={getItem(){},setItem(k,v){this[k]=v}},timers42={},setInterval=(f,n)=>timers42[n]=f,alert=msg=>{throw Error(msg)}
const text=fs.readFileSync('app/src/main/assets/index.html','utf8').split('<script>')[1].split('</script>')[0]
new (require('vm').Script)(text)
eval(text+fs.readFileSync('tests/check.js','utf8')+'\n'+fs.readFileSync('tests/beta.js','utf8'))

for(const file of ['app/src/main/assets/index.html']){
 const location={protocol:'file:'}
 eval(fs.readFileSync(file,'utf8').split('<script>')[1].split('</script>')[0]+'\n'+fs.readFileSync('tests/campus.js','utf8')+'\n'+fs.readFileSync('tests/body.js','utf8')+'\n'+fs.readFileSync('tests/live.js','utf8')+'\n'+fs.readFileSync('tests/upgrade.js','utf8')+'\n'+fs.readFileSync('tests/four.js','utf8')+'\n'+fs.readFileSync('tests/gym41.js','utf8')+'\n'+fs.readFileSync('tests/duo42.js','utf8')+'\n'+fs.readFileSync('tests/cycle43.js','utf8')+'\n'+fs.readFileSync('tests/atlas44.js','utf8')+'\n'+fs.readFileSync('tests/five.js','utf8')+'\n'+fs.readFileSync('tests/rest52.js','utf8')+'\n'+fs.readFileSync('tests/pulse56.js','utf8')+'\n'+fs.readFileSync('tests/six.js','utf8')+'\n'+fs.readFileSync('tests/seven.js','utf8')+'\n'+fs.readFileSync('tests/board71.js','utf8')+'\n'+fs.readFileSync('tests/eight.js','utf8')+'\n'+fs.readFileSync('tests/nine.js','utf8')+'\n'+fs.readFileSync('tests/hold91.js','utf8')+'\n'+fs.readFileSync('tests/home93.js','utf8')+'\n'+fs.readFileSync('tests/coach95.js','utf8'))
}
