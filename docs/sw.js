'use strict';
const CACHE='ciclocros-web-v6';
const ASSETS=['./','./index.html','./sprint-v5.css','./sprint-v6.js','./cx-0.webp','./cx-1.webp','./cx-2.webp','./cx-3.webp','./400Regular.woff','./700Bold.woff','./700Bold_Italic.woff','./Barlow-OFL.txt','./manifest.webmanifest','./icon-192.png','./icon-512.png','./ciclista-sprint.webp','./fitxes-ciclocros.webp','./fitxes-v2.json','./fitxes-ciclocros-2.webp','./fitxes-ciclocros-3.webp','./fitxes-ciclocros-4.webp','./fitxes-ciclocros-5.webp','./fitxes-ciclocros-6.webp','./fitxes-ciclocros-7.webp','./CREDITS-fitxes.txt','./seed.json'];
self.addEventListener('install',event=>event.waitUntil(caches.open(CACHE).then(c=>c.addAll(ASSETS.map(path=>new Request(path,{cache:'reload'})))).then(()=>self.skipWaiting())));
self.addEventListener('activate',event=>event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k.startsWith('ciclocros-web-')&&k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',event=>{const r=event.request,u=new URL(r.url);if(r.method!=='GET'||u.origin!==location.origin)return;if(r.mode==='navigate'){event.respondWith(fetch(r).catch(()=>caches.match('./index.html')));return}
if(ASSETS.some(x=>new URL(x,self.registration.scope).pathname===u.pathname)){event.respondWith(caches.match(r,{cacheName:CACHE}).then(c=>c||fetch(r)));}});
