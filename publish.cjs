const fs=require('fs'),crypto=require('crypto')
const files={}, bundle={}
for(const key of ['calendar','races','riders','results','standings','news','broadcasts','circuits','teams','archive']){
 const path='data/'+key+'.json'
 const original=fs.readFileSync(path)
 const raw=Buffer.from(original.toString('utf8').replace(/\r\n/g,'\n'))
 if(!original.equals(raw)){
  if(process.argv.includes('--check')) throw Error(path+' requereix salts LF')
  fs.writeFileSync(path,raw)
 }
 files[key]=crypto.createHash('sha256').update(raw).digest('hex')
 bundle[key]=JSON.parse(raw)
}
const meta=JSON.parse(fs.readFileSync('version.json'))
for(const [path,obj] of Object.entries({'data/manifest.json':{...meta,files},'import.json':{...meta,...bundle}})){
 const str=JSON.stringify(obj,null,2)+'\n'
 if(process.argv.includes('--check')) require('assert').equal(fs.readFileSync(path,'utf8')===str,true,path)
 else fs.writeFileSync(path,str)
}
