const PREFIX='makak-color-'+self.registration.scope+'-';
const CACHE=PREFIX+'2.0.1';
const PARTS=["./parts/game-00.part","./parts/game-01.part","./parts/game-02.part","./parts/game-03.part","./parts/game-04.part","./parts/game-05.part","./parts/game-06.part","./parts/game-07.part","./parts/game-08.part","./parts/game-09.part","./parts/game-10.part","./parts/game-11.part","./parts/game-12.part","./parts/game-13.part","./parts/game-14.part"];
const FILES=['./','./index.html','./manifest.webmanifest','./icons/icon-192.png','./icons/icon-512.png','./icons/maskable-512.png','./icons/apple-touch-icon.png',...PARTS];
self.addEventListener('install',event=>event.waitUntil(caches.open(CACHE).then(cache=>cache.addAll(FILES))));
self.addEventListener('activate',event=>event.waitUntil((async()=>{for(const key of await caches.keys())if(key.startsWith(PREFIX)&&key!==CACHE)await caches.delete(key);await self.clients.claim()})()));
self.addEventListener('fetch',event=>{const r=event.request,u=new URL(r.url);if(r.method!=='GET'||u.origin!==self.location.origin||!r.url.startsWith(self.registration.scope))return;if(r.mode==='navigate'){event.respondWith((async()=>{const cache=await caches.open(CACHE);return (await cache.match('./index.html'))||fetch(r)})());return}event.respondWith((async()=>{const cache=await caches.open(CACHE);return (await cache.match(r))||fetch(r)})())});
self.addEventListener('message',event=>{if(event.data?.type==='ACTIVATE_UPDATE')event.waitUntil(self.skipWaiting())});
