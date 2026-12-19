// Retire the old web app without touching user records or active workouts.
self.addEventListener('install',event=>event.waitUntil(self.skipWaiting()))
self.addEventListener('activate',event=>event.waitUntil((async()=>{
 const keys=await caches.keys()
 await Promise.all(keys.filter(k=>k.startsWith('pulse-static-')).map(k=>caches.delete(k)))
 await self.registration.unregister()
})()))
