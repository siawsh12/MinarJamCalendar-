const CACHE_NAME = 'minar-jam-cache-v1';
const urlsToCache = [
  './',
  './index.html',
  './web-assets/app-icon.png',
  './web-assets/minar-jam.jpg',
  './web-assets/screen1.jpg',
  './web-assets/screen2.jpg'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(cache => {
      return cache.addAll(urlsToCache);
    })
  );
});

self.addEventListener('fetch', event => {
  event.respondWith(
    caches.match(event.request).then(response => {
      return response || fetch(event.request);
    })
  );
});
