const CACHE="clash-arena-pwa-v35";
const BASE=new URL("./",self.registration.scope);
const SHELL=["./","./player/","./player/index.html","./player/manifest.webmanifest","./player/app.js","./player/download.html","./player/icon.svg","./admin/","./admin/index.html","./admin/download.html","./admin/admin.js","./shared/styles.css","./shared/firebase-config.js","./shared/clash-arena-mark.svg"].map(p=>new URL(p,BASE).toString());
self.addEventListener("install",event=>{event.waitUntil(caches.open(CACHE).then(cache=>cache.addAll(SHELL)));self.skipWaiting()});
self.addEventListener("activate",event=>{event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k!==CACHE).map(k=>caches.delete(k)))));self.clients.claim()});
self.addEventListener("fetch",event=>{
 const request=event.request;
 if(request.method!=="GET"||new URL(request.url).origin!==self.location.origin)return;
 event.respondWith(fetch(request).then(response=>{
  if(response.ok&&response.type==="basic"){const copy=response.clone();caches.open(CACHE).then(cache=>cache.put(request,copy))}
  return response;
 }).catch(()=>caches.match(request).then(cached=>{
  if(cached)return cached;
  if(request.mode==="navigate"){const path=new URL(request.url).pathname;return caches.match(new URL(path.includes("/admin")?"./admin/index.html":"./player/index.html",BASE).toString())}
  return Response.error();
 })));
});