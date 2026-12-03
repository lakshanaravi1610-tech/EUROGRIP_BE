(function () {
    "use strict";

    const store = window.EurogripOfflineStore;
    const ownerKey = "eurogrip-shop-id";
    const offlineShell = document.documentElement.dataset.offlineShell === "true";
    const status = document.getElementById("sync-status") || document.getElementById("offline-status");
    const result = document.getElementById("offline-result");
    let ownerId = window.sessionStorage.getItem(ownerKey);
    let syncing = false;

    function message(key, fallback) {
        const messages = window.EurogripOfflineMessages || {};
        return messages[key] || fallback;
    }

    function setResult(value, form) {
        if (result) {
            result.textContent = value;
        } else if (form) {
            let feedback = form.querySelector("[data-offline-message]");
            if (!feedback) {
                feedback = document.createElement("p");
                feedback.className = "offline-message";
                feedback.dataset.offlineMessage = "";
                feedback.setAttribute("role", "status");
                feedback.setAttribute("aria-live", "polite");
                form.appendChild(feedback);
            }
            feedback.textContent = value;
        }
    }

    function pageToken() {
        const input = document.querySelector('input[name="_csrf"]');
        return input ? input.value : "";
    }

    async function getToken(currentOwnerId) {
        const token = pageToken();
        if (token) {
            return token;
        }
        const auth = currentOwnerId && store ? await store.getAuth(currentOwnerId) : null;
        return auth ? auth.token : "";
    }

    async function prepareOwner(currentOwnerId, token) {
        await store.saveAuth(currentOwnerId, token);
        const entries = await store.getForOwner(currentOwnerId);
        for (const entry of entries) {
            if (entry.state === "queued" || entry.state === "auth-needed") {
                entry.state = "queued";
                entry.csrfToken = token;
                await store.saveEntry(entry);
            }
        }
    }

    async function renderOutbox(currentOwnerId) {
        const list = document.getElementById("offline-outbox");
        if (!list || !currentOwnerId) {
            return;
        }
        const entries = await store.getForOwner(currentOwnerId);
        list.replaceChildren();
        entries.forEach((entry) => {
            const item = document.createElement("li");
            const description = document.createElement("span");
            description.textContent = entry.description + " — "
                + (entry.state === "needs-attention"
                    ? message("offlineNeedsReview", "Needs review")
                    : entry.state === "auth-needed"
                        ? message("offlineAuthNeeded", "Sign in to sync")
                        : message("offlineQueued", "Waiting to sync"));
            const remove = document.createElement("button");
            remove.type = "button";
            remove.className = "text-button";
            remove.textContent = message("offlineRemove", "Remove");
            remove.addEventListener("click", async () => {
                await store.removeEntry(entry.id);
                await refreshQueue(currentOwnerId);
            });
            item.append(description, remove);
            list.appendChild(item);
        });
        const empty = document.getElementById("offline-empty-queue");
        if (empty) {
            empty.hidden = entries.length > 0;
        }
    }

    async function refreshQueue(currentOwnerId) {
        if (!store) {
            return;
        }
        const entries = currentOwnerId ? await store.getForOwner(currentOwnerId) : [];
        const pending = entries.filter((entry) => entry.state === "queued" || entry.state === "auth-needed").length;
        const attention = entries.filter((entry) => entry.state === "needs-attention").length;
        if (status) {
            let label = navigator.onLine
                ? (status.dataset.online || message("offlineOnline", "Online"))
                : (status.dataset.offline || message("offline", "Offline"));
            if (syncing) {
                label = status.dataset.syncing || message("offlineSyncing", "Syncing saved changes");
            } else if (attention) {
                label = (status.dataset.attention || message("offlineAttention", "{count} changes need review"))
                    .replace("{0}", attention).replace("{count}", attention);
            } else if (pending) {
                label = (status.dataset.pending || message("offlinePending", "{count} changes to sync"))
                    .replace("{0}", pending).replace("{count}", pending);
            }
            status.textContent = label;
            status.dataset.state = navigator.onLine ? "online" : "offline";
        }
        await renderOutbox(currentOwnerId);
    }

    async function enqueue(kind, endpoint, payload, description, state) {
        if (!ownerId) {
            throw new Error(message("offlineNeedsLogin", "Open a sales or order page online first."));
        }
        const token = await getToken(ownerId);
        if (!token) {
            throw new Error(message("offlineNeedsLogin", "Open a sales or order page online first."));
        }
        await store.saveEntry({
            id: payload.clientRequestId,
            ownerId: ownerId,
            kind: kind,
            endpoint: endpoint,
            payload: payload,
            csrfToken: token,
            state: state || "queued",
            createdAt: new Date().toISOString(),
            description: description
        });
        await refreshQueue(ownerId);
        scheduleBackgroundSync();
    }

    async function syncOwner(currentOwnerId) {
        if (!currentOwnerId || !navigator.onLine || syncing || !store) {
            return;
        }
        const auth = await store.getAuth(currentOwnerId);
        if (!auth || !auth.token) {
            return;
        }
        const entries = await store.getForOwner(currentOwnerId);
        syncing = true;
        await refreshQueue(currentOwnerId);
        try {
            for (const entry of entries) {
                if (entry.state !== "queued") {
                    continue;
                }
                const response = await fetch(entry.endpoint, {
                    method: "POST",
                    credentials: "same-origin",
                    headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": auth.token },
                    body: JSON.stringify(entry.payload)
                });
                if (response.ok) {
                    await store.removeEntry(entry.id);
                } else if (response.status === 401 || response.status === 403) {
                    entry.state = "auth-needed";
                    entry.csrfToken = auth.token;
                    await store.saveEntry(entry);
                } else if (response.status >= 500 || response.status === 429) {
                    break;
                } else {
                    entry.state = "needs-attention";
                    entry.errorStatus = response.status;
                    await store.saveEntry(entry);
                }
            }
        } catch (error) {
            console.warn("Offline sync will retry when connectivity returns.", error);
        } finally {
            syncing = false;
            await refreshQueue(currentOwnerId);
        }
    }

    async function scheduleBackgroundSync() {
        if (!("serviceWorker" in navigator)) {
            return;
        }
        try {
            const registration = await navigator.serviceWorker.ready;
            if (registration.sync) {
                await registration.sync.register("eurogrip-outbox");
            }
        } catch (error) {
            console.warn("Background sync is unavailable; the online event will retry.", error);
        }
    }

    async function initialize() {
        const ownerElement = document.querySelector("[data-shop-user-id]");
        if (ownerElement && ownerElement.dataset.shopUserId) {
            ownerId = ownerElement.dataset.shopUserId;
            window.sessionStorage.setItem(ownerKey, ownerId);
        } else if (!offlineShell) {
            ownerId = null;
            window.sessionStorage.removeItem(ownerKey);
        }
        document.querySelectorAll('form[action$="/logout"]').forEach((form) => {
            form.addEventListener("submit", () => {
                window.sessionStorage.removeItem(ownerKey);
                ownerId = null;
            });
        });
        if (!store) {
            setResult(message("offlineStorageError", "Offline storage is unavailable."));
            return;
        }
        if ("serviceWorker" in navigator) {
            navigator.serviceWorker.register("/service-worker.js", {
                scope: "/",
                updateViaCache: "none"
            }).catch((error) => console.error("Service worker registration failed.", error));
            navigator.serviceWorker.addEventListener("message", (event) => {
                if (event.data && event.data.type === "OUTBOX_UPDATED") {
                    refreshQueue(ownerId).catch((error) => console.error(error));
                }
            });
        }
        const token = pageToken();
        if (ownerId && token) {
            await prepareOwner(ownerId, token);
        }
        if (offlineShell && !ownerId) {
            setResult(message("offlineNeedsLogin", "Open a sales or order page online first."));
        }
        window.addEventListener("online", () => syncOwner(ownerId));
        window.addEventListener("online", () => refreshQueue(ownerId));
        window.addEventListener("offline", () => refreshQueue(ownerId));
        window.addEventListener("eurogrip-language-change", () => refreshQueue(ownerId));
        await refreshQueue(ownerId);
        if (navigator.onLine) {
            await syncOwner(ownerId);
        }
    }

    const ready = initialize().catch((error) => {
        console.error("Offline support could not initialize.", error);
        setResult(error.message || message("offlineStorageError", "Offline storage is unavailable."));
    });

    window.EurogripOfflineRuntime = {
        ready: ready,
        store: store,
        get ownerId() { return ownerId; },
        getToken: getToken,
        setResult: setResult,
        enqueue: enqueue,
        refreshQueue: refreshQueue,
        syncOwner: syncOwner
    };
})();
