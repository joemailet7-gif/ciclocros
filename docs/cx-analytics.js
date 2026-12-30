/* Ciclocròs own audience counters. No connection to Remena player profiles. */
(()=>{'use strict';
const API='https://remena-admin.vivid-parallelogram.workers.dev/api/cx/',ACCESS_API='https://remena-admin.vivid-parallelogram.workers.dev/api/access/v2/',KEY='cx-audience-preference-v1',DAYS=30*86400000;
const pages=new Set(['inici','calendari','passades','resultats','noticies','corredors','cursa','corredor','noticia','favorits','config']);
const page=()=>{const p=location.hash.slice(1).split('/')[0]||'inici';return pages.has(p)?p:'altres'};
function device(){const ua=navigator.userAgent||'';if(/iPad|Tablet|PlayBook|Silk/i.test(ua)||/Android/i.test(ua)&&!/Mobile/i.test(ua)||/Macintosh/i.test(ua)&&navigator.maxTouchPoints>1)return 'tablet';if(navigator.userAgentData?.mobile===true||/Mobi|iPhone|iPod|Android/i.test(ua))return 'mobile';return 'desktop'}
function read(){try{const p=JSON.parse(localStorage.getItem(KEY)||'null');if(p?.mode==='off')return {mode:'off'};if(p?.mode==='detail'&&typeof p.id==='string'&&Number.isFinite(p.until))return p.until>Date.now()?p:{mode:'basic',id:p.id};if(p?.mode==='pending-delete'&&typeof p.id==='string')return p}catch{}return {mode:'basic'}}
let pref=read(),last=page(),rawHash=location.hash||'#inici',deleted=false;
function save(value){pref=value;try{localStorage.setItem(KEY,JSON.stringify(value))}catch{}}
function send(path,data,access=false){return fetch((access?ACCESS_API:API)+path,{method:'POST',headers:{'content-type':'text/plain;charset=UTF-8'},body:JSON.stringify(data),credentials:'omit',cache:'no-store',keepalive:true,referrerPolicy:'no-referrer'}).then(r=>r.ok).catch(()=>false)}
function count(event){if(document.visibilityState==='prerender'||pref.mode==='off'||pref.mode==='pending-delete'||navigator.globalPrivacyControl===true)return;const data={event,page:page(),device:device()};if(pref.mode==='detail'&&pref.until>Date.now())data.browser=pref.id;void send('count',data)}
let accessV2Sent=false;
function accessVisitV2(){
 if(accessV2Sent||location.origin!=='https://ciclocross.raconet.com.es'||!globalThis.crypto?.randomUUID||['off','pending-delete'].includes(pref.mode)||navigator.globalPrivacyControl===true||document.visibilityState!=='visible')return;
 const header=document.querySelector('header');const privacy=document.getElementById('cxAnalytics');if(!header||!privacy)return;
 if(!document.getElementById('cxAccessNotice')){
  const p=document.createElement('p'),b=document.createElement('button');p.id='cxAccessNotice';p.style.cssText='font-size:11px;line-height:1.25;margin:3px 8px;text-align:center';p.textContent='Mesurem sessions i xarxes aproximades durant 7 dies, sense IP original. ';
  b.type='button';b.textContent='Privacitat / desactiva';b.style.cssText='font:inherit;color:inherit;background:transparent;border:0;text-decoration:underline;cursor:pointer';b.addEventListener('click',()=>privacy.click());p.append(b);header.after(p)
 }
 accessV2Sent=true;const data={session:crypto.randomUUID(),device:device()};if(pref.mode==='detail'&&pref.until>Date.now())data.browser=pref.id;void send('visit',data,true)
}
let initial=false;function begin(){if(initial||document.visibilityState==='hidden'||document.visibilityState==='prerender')return;initial=true;last=page();rawHash=location.hash||'#inici';count('load');accessVisitV2()}
if(document.visibilityState==='visible')begin();document.addEventListener('visibilitychange',begin);
window.addEventListener('hashchange',()=>{if(!initial){begin();return}const hash=location.hash||'#inici';if(rawHash===hash)return;rawHash=hash;last=page();count('view')});
const b=document.getElementById('cxAnalytics');if(!b)return;
const dlg=document.createElement('dialog');dlg.id='cxPrivacyDialog';dlg.setAttribute('aria-labelledby','cxPrivacyTitle');
dlg.innerHTML='<div class="cx-privacy-body"><button type="button" class="cx-privacy-close" aria-label="Tanca">×</button><h2 id="cxPrivacyTitle">Estadístiques de la web</h2><p>Fem recomptes de visites i seccions per millorar Ciclocròs. El recompte bàsic conserva durant 7 dies sessions aleatòries de cada càrrega, tipus i hores, i separadament codis diaris de xarxa, franges horàries i regió aproximada. No conservem l’adreça IP original ni hi vinculem sessions, navegadors o perfils. Els totals agregats es conserven 30 dies.</p><p>Si actives les estadístiques detallades, també comptem navegadors diferents i xarxes dins aquesta participació voluntària. El codi aleatori del navegador es converteix al servidor en un codi diferent cada dia. El registre de connexions de 7 dies mostra el codi i les hores sense vincular-lo amb la xarxa. Les estadístiques voluntàries anteriors es conserven 30 dies. No es vincula amb El Raconet ni amb publicitat. Pots retirar el permís aquí i esborrar els teus detalls de navegador.</p><p id="cxPrivacyStatus" role="status"></p><div class="cx-privacy-actions"><button type="button" data-choice="detail">Accepta estadístiques detallades</button><button type="button" data-choice="basic">Només recompte bàsic</button><button type="button" data-choice="off">Desactiva estadístiques</button></div><small>El joc i la web funcionen igual sense estadístiques. Si el navegador envia Global Privacy Control, no enviem cap recompte.</small></div>';
document.body.append(dlg);
const style=document.createElement('style');style.textContent='#cxPrivacyDialog{width:min(440px,calc(100vw - 28px));max-height:85dvh;overflow:auto;inset:0;margin:auto;padding:0;border:1px solid #99b5ae;border-radius:20px;box-shadow:0 12px 50px #0009;background:var(--panel,#153238);color:var(--text,#eff8f5)}#cxPrivacyDialog::backdrop{background:#0009}.cx-privacy-body{position:relative;padding:22px}.cx-privacy-body h2{margin:0 34px 12px 0;font-size:21px}.cx-privacy-body p{font-size:14px;line-height:1.55}.cx-privacy-close{position:absolute;top:8px;right:9px;min-width:40px;height:40px;border:0;border-radius:10px;background:#1a5559;color:#fff;font-size:22px}.cx-privacy-actions{display:grid;gap:8px;margin:17px 0}.cx-privacy-actions button{background:#21656a;border:1px solid #75b1b1;color:#fff;font-weight:700;min-height:44px;border-radius:10px;padding:8px 10px}.cx-privacy-actions button[data-choice="basic"],.cx-privacy-actions button[data-choice="off"]{background:transparent;color:inherit;border:1px solid #6c999b}.cx-privacy-body small{display:block;opacity:.8;font-size:11px;line-height:1.4}[data-theme="light"] #cxPrivacyDialog{background:#fff;color:#16434a}';
document.head.append(style);
function status(text){dlg.querySelector('#cxPrivacyStatus').textContent=text||({detail:'Ara: estadístiques detallades activades durant un màxim de 30 dies.',basic:'Ara: recompte bàsic amb codis no persistents durant 7 dies.',off:'Ara: estadístiques desactivades.', 'pending-delete':'Estadístiques aturades; supressió pendent de connexió.'}[pref.mode]||'')}
b.addEventListener('click',()=>{const tools=document.getElementById('tools');if(tools)tools.open=false;status();dlg.showModal()});
dlg.querySelector('.cx-privacy-close').onclick=()=>dlg.close();
async function eraseAndSet(mode){
 const old=pref.id;if(old){save({mode:'pending-delete',id:old,next:mode});status();const ok=await send('delete',{browser:old})&&(location.origin!=='https://ciclocross.raconet.com.es'||await send('delete-browser',{browser:old},true));if(!ok){status('Estadístiques aturades. Es reprendrà la supressió quan hi hagi connexió.');return false}}
 save({mode});status();return true
}
dlg.addEventListener('click',async e=>{const choice=e.target.closest('[data-choice]')?.dataset.choice;if(!choice)return;const btns=[...dlg.querySelectorAll('[data-choice]')];btns.forEach(x=>x.disabled=true);
 try{if(choice==='detail'){
  if((pref.mode==='pending-delete'||pref.mode!=='detail'&&pref.id)&&!await eraseAndSet('basic'))return;
  if(pref.mode!=='detail'||pref.until<=Date.now()){if(!globalThis.crypto?.randomUUID){status('Aquest navegador no permet estadístiques detallades.');return}save({mode:'detail',id:crypto.randomUUID(),until:Date.now()+DAYS});}
  status('Estadístiques detallades activades. Es comptaran les properes visites i seccions.');
 }else await eraseAndSet(choice)}finally{btns.forEach(x=>x.disabled=false)}
});
async function retry(){if(pref.mode!=='pending-delete'||deleted)return;deleted=true;let p={};try{p=JSON.parse(localStorage.getItem(KEY)||'{}')}catch{}const ok=await send('delete',{browser:pref.id})&&(location.origin!=='https://ciclocross.raconet.com.es'||await send('delete-browser',{browser:pref.id},true));deleted=false;if(ok){save({mode:p.next==='basic'?'basic':'off'});status()}}
window.addEventListener('online',retry);if(pref.mode==='pending-delete')void retry();
})();
