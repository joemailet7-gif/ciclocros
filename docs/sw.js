'use strict';
const CACHE='ciclocros-web-v1';
const ASSETS=['./','./index.html','./app.css','./app.js','./manifest.webmanifest','./icon-192.png','./icon-512.png','./ciclista-sprint.webp','./fitxes-ciclocros.webp','./fitxes.json','./CREDITS-fitxes.txt','./seed.json'];
self.addEventListener('install',event=>event.waitUntil(caches.open(CACHE).then(c=>c.addAll(ASSETS)).then(()=>self.skipWaiting())));
self.addEventListener('activate',event=>event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k.startsWith('ciclocros-web-')&&k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',event=>{const r=event.request,u=new URL(r.url);if(r.method!=='GET'||u.origin!==location.origin)return;if(r.mode==='navigate'){event.respondWith(fetch(r).catch(()=>caches.match('./index.html')));return}
if(ASSETS.some(x=>new URL(x,self.registration.scope).pathname===u.pathname)){event.respondWith(caches.match(r,{ignoreSearch:true}).then(c=>c||fetch(r)));}});
