const fs=require('fs'),crypto=require('crypto')
const files={}, bundle={}
for(const key of ['calendar','races','riders','results','standings','news','broadcasts','circuits','teams','archive']){
 const raw=fs.readFileSync('data/'+key+'.json')
 files[key]=crypto.createHash('sha256').update(raw).digest('hex')
 bundle[key]=JSON.parse(raw)
}
const meta=JSON.parse(fs.readFileSync('version.json'))
for(const [path,obj] of Object.entries({'data/manifest.json':{...meta,files},'import.json':{...meta,...bundle}})){
 const str=JSON.stringify(obj,null,2)+'\n'
 if(process.argv.includes('--check')) require('assert').equal(fs.readFileSync(path,'utf8')===str,true,path)
 else fs.writeFileSync(path,str)
}
