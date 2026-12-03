"use strict";

importScripts("/assets/offline-store.js");

const CACHE_NAME = "eurogrip-static-v3";
const THREE_CDN_URL = "https://cdn.jsdelivr.net/npm/three@0.160.0/build/three.min.js";
const THREE_CACHE_NAME = "eurogrip-three-r160";
const CORE_ASSETS = [
    "/offline.html",
    "/manifest.webmanifest",
    "/assets/app.css",
    "/assets/app.js",
    "/assets/offline-store.js",
    "/assets/offline-sync.js",
    "/assets/offline.js",
    "/assets/offline-voice-language.js",
    "/assets/offline-language.js",
    "/assets/voice-assistant.js",
    "/assets/cloud-vault.js",
    "/assets/pwa-icon.svg"
];

self.addEventListener("install", (event) => {
    event.waitUntil(caches.open(CACHE_NAME)
        .then((cache) => cache.addAll(CORE_ASSETS))
        .then(() => self.skipWaiting()));
});

self.addEventListener("activate", (event) => {
    event.waitUntil(caches.keys()
        .then((keys) => Promise.all(keys
            .filter((key) => (key.startsWith("eurogrip-static-") && key !== CACHE_NAME)
                || (key.startsWith("eurogrip-three-") && key !== THREE_CACHE_NAME))
            .map((key) => caches.delete(key))))
        .then(() => self.clients.claim()));
});

self.addEventListener("fetch", (event) => {
    const request = event.request;
    const url = new URL(request.url);
    if (request.method !== "GET") {
        return;
    }
    if (url.href === THREE_CDN_URL) {
        event.respondWith(caches.open(THREE_CACHE_NAME).then(async (cache) => {
            const cached = await cache.match(request);
            if (cached) {
                return cached;
            }
            const response = await fetch(request);
            if (response.ok) {
                await cache.put(request, response.clone());
            }
            return response;
        }));
        return;
    }
    if (url.origin !== self.location.origin) {
        return;
    }
    if (request.mode === "navigate") {
        event.respondWith(fetch(request).catch(() => caches.match("/offline.html")));
        return;
    }
    if (!url.pathname.startsWith("/assets/") && url.pathname !== "/manifest.webmanifest") {
        return;
    }
    const update = fetch(request, { cache: "reload" }).then((response) => {
        if (response.ok) {
            return caches.open(CACHE_NAME).then((cache) => cache.put(request, response.clone()))
                .then(() => response);
        }
        return response;
    });
    event.waitUntil(update.then(() => undefined).catch(() => undefined));
    event.respondWith(caches.match(request).then((cached) =>
        cached || update.catch(() => Response.error())));
});

self.addEventListener("sync", (event) => {
    if (event.tag === "eurogrip-outbox") {
        event.waitUntil(syncOutbox());
    }
});

self.addEventListener("message", (event) => {
    if (event.data && event.data.type === "SYNC_OUTBOX") {
        event.waitUntil(syncOutbox());
    }
});

async function syncOutbox() {
    const entries = await self.EurogripOfflineStore.getOutbox();
    for (const entry of entries) {
        if (entry.state !== "queued") {
            continue;
        }
        let response;
        try {
            response = await fetch(entry.endpoint, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    "X-CSRF-TOKEN": entry.csrfToken
                },
                body: JSON.stringify(entry.payload)
            });
        } catch (error) {
            throw new Error("Offline request will be retried when connectivity returns.", { cause: error });
        }
        if (response.ok) {
            await self.EurogripOfflineStore.removeEntry(entry.id);
            await notifyClients();
            continue;
        }
        if (response.status === 401 || response.status === 403) {
            entry.state = "auth-needed";
        } else if (response.status >= 500 || response.status === 429) {
            throw new Error("Offline request will be retried after a temporary server error.");
        } else {
            entry.state = "needs-attention";
            entry.errorStatus = response.status;
        }
        await self.EurogripOfflineStore.saveEntry(entry);
        await notifyClients();
    }
}

async function notifyClients() {
    const clients = await self.clients.matchAll({ type: "window", includeUncontrolled: true });
    clients.forEach((client) => client.postMessage({ type: "OUTBOX_UPDATED" }));
}
