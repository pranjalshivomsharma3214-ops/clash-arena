const CACHE="clash-arena-pwa-v6";
const BASE=new URL("./",self.registration.scope);
const SHELL=["./","./player/","./player/index.html","./player/manifest.webmanifest","./player/app.js","./player/download.html","./player/icon.svg","./shared/styles.css","./shared/firebase-config.js","./shared/clash-arena-mark.svg"].map(p=>new URL(p,BASE).toString());
self.addEventListener("install",event=>{event.waitUntil(caches.open(CACHE).then(cache=>cache.addAll(SHELL)));self.skipWaiting()});
self.addEventListener("activate",event=>{event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k!==CACHE).map(k=>caches.delete(k)))));self.clients.claim()});
self.addEventListener("fetch",event=>{if(event.request.method!=="GET"||new URL(event.request.url).origin!==self.location.origin)return;event.respondWith(caches.match(event.request).then(cached=>cached||fetch(event.request).then(response=>{if(response.ok){const copy=response.clone();caches.open(CACHE).then(c=>c.put(event.request,copy))}return response}).catch(()=>caches.match(new URL("./player/index.html",BASE).toString()))))});
