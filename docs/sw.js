const CACHE_NAME = 'nasost-pwa-v13';
const ASSETS = [
  './',
  './index.html',
  './3d.html',
  './style.css',
  './app.js',
  './icon.svg',
  './manifest.webmanifest',
  './data/nasost_jaktterreng.json',
  './data/nasost_traktorveier_lidar.geojson',
  './data/nasost_stedsnavn.json'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const url = new URL(event.request.url);
  if (url.origin === location.origin) {
    // Network-first so iPhone PWA always picks up latest updates when online
    event.respondWith(
      fetch(event.request)
        .then((res) => {
          const clone = res.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
          return res;
        })
        .catch(() => caches.match(event.request))
    );
  }
});
