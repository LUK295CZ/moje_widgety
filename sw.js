// Service worker: vykresluje widgety do panelu widgetů Windows a drží je aktuální.
const VERSION = 'v2';
const APPS = {
  benzin: 'https://claude.ai/artifact/BXjH8tgMzQN6gMwv96KJPS',
  hokej: 'https://claude.ai/artifact/Uou5mngKUkn2VVX1NTEc8X',
  gta: 'https://claude.ai/artifact/TD7gjfvdafNRfyQd5BkUEB'
};

async function renderWidget(widget) {
  const def = widget.definition;
  const [template, data] = await Promise.all([
    fetch(def.msAcTemplate, { cache: 'no-store' }).then(r => r.text()),
    fetch(def.data, { cache: 'no-store' }).then(r => r.text())
  ]);
  await self.widgets.updateByTag(def.tag, { template, data });
}

async function renderAll() {
  if (!self.widgets) return;
  for (const tag of Object.keys(APPS)) {
    try {
      const w = await self.widgets.getByTag(tag);
      if (w && w.instances && w.instances.length) await renderWidget(w);
    } catch (e) { /* widget není přidaný */ }
  }
}

async function onInstall(widget) {
  try {
    const tags = await self.registration.periodicSync.getTags();
    if (!tags.includes(widget.definition.tag)) {
      await self.registration.periodicSync.register(widget.definition.tag, {
        minInterval: (widget.definition.update || 3600) * 1000
      });
    }
  } catch (e) { /* periodické obnovování není dostupné */ }
  await renderWidget(widget);
}

self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', e => e.waitUntil(self.clients.claim().then(renderAll)));
self.addEventListener('widgetinstall', e => e.waitUntil(onInstall(e.widget)));
self.addEventListener('widgetresume', e => e.waitUntil(renderWidget(e.widget)));
self.addEventListener('widgetuninstall', e => e.waitUntil((async () => {
  try { await self.registration.periodicSync.unregister(e.widget.definition.tag); } catch (x) {}
})()));
self.addEventListener('periodicsync', e => {
  e.waitUntil((async () => {
    const w = await self.widgets.getByTag(e.tag);
    if (w) await renderWidget(w);
  })());
});
self.addEventListener('widgetclick', e => {
  const tag = e.widget && e.widget.definition && e.widget.definition.tag;
  if (e.action === 'refresh') e.waitUntil(renderWidget(e.widget));
  if (e.action === 'open' && APPS[tag]) e.waitUntil(self.clients.openWindow(APPS[tag]));
});

// Síť má přednost, offline se použije poslední uložená verze.
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== location.origin) return;
  e.respondWith((async () => {
    const cache = await caches.open(VERSION);
    try {
      const res = await fetch(e.request, { cache: 'no-store' });
      if (res.ok) cache.put(e.request, res.clone());
      return res;
    } catch (x) {
      return (await cache.match(e.request)) || Response.error();
    }
  })());
});
