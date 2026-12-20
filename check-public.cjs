// Run after a push to main. Allow for GitHub's raw content cache.
const fs=require('node:fs')
const repo=process.env.GITHUB_REPOSITORY
if(!/^[\w.-]+\/[\w.-]+$/.test(repo)) throw Error('Cal definir GITHUB_REPOSITORY')
const expected=JSON.parse(fs.readFileSync('data/manifest.json'))
async function check(){
 for(const file of ['manifest',...Object.keys(expected.files)]){
  const res=await fetch('https://raw.githubusercontent.com/'+repo+'/main/data/'+file+'.json',{redirect:'error',signal:AbortSignal.timeout(15000)})
  if(!res.ok || !fs.readFileSync('data/'+file+'.json').equals(Buffer.from(await res.arrayBuffer())))throw Error(file)
 }
}
async function run(){
 for(let i=0;;i++){
  try {await check();return}
  catch(e){if(i>=6)throw e;await new Promise(r=>setTimeout(r,60000))}
 }
}
run().catch(e=>{console.error(e);process.exitCode=1})
