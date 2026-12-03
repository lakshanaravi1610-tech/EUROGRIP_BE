(function (root) {
    "use strict";

    const databaseName = "eurogrip-connect";
    const stores = ["outbox", "catalogue", "auth"];
    let databasePromise;

    function openDatabase() {
        if (!root.indexedDB) {
            return Promise.reject(new Error("This browser does not support offline storage."));
        }
        if (databasePromise) {
            return databasePromise;
        }
        databasePromise = new Promise((resolve, reject) => {
            const request = root.indexedDB.open(databaseName, 1);
            request.onupgradeneeded = () => {
                const database = request.result;
                stores.forEach((name) => {
                    if (!database.objectStoreNames.contains(name)) {
                        database.createObjectStore(name, { keyPath: name === "catalogue" ? "key" : "id" });
                    }
                });
            };
            request.onsuccess = () => {
                request.result.onversionchange = () => {
                    request.result.close();
                    databasePromise = null;
                };
                resolve(request.result);
            };
            request.onerror = () => reject(request.error || new Error("Offline storage could not be opened."));
        }).catch((error) => {
            databasePromise = null;
            throw error;
        });
        return databasePromise;
    }

    function run(storeName, mode, action) {
        return openDatabase().then((database) => new Promise((resolve, reject) => {
            const transaction = database.transaction(storeName, mode);
            const request = action(transaction.objectStore(storeName));
            let result;
            request.onsuccess = () => { result = request.result; };
            request.onerror = () => reject(request.error || new Error("Offline storage request failed."));
            transaction.oncomplete = () => resolve(result);
            transaction.onerror = () => reject(transaction.error || new Error("Offline storage transaction failed."));
            transaction.onabort = () => reject(transaction.error || new Error("Offline storage transaction was aborted."));
        }));
    }

    function getAll(storeName) {
        return run(storeName, "readonly", (store) => store.getAll());
    }

    function put(storeName, value) {
        return run(storeName, "readwrite", (store) => store.put(value));
    }

    function remove(storeName, key) {
        return run(storeName, "readwrite", (store) => store.delete(key));
    }

    function putMany(storeName, values) {
        return openDatabase().then((database) => new Promise((resolve, reject) => {
            const transaction = database.transaction(storeName, "readwrite");
            const objectStore = transaction.objectStore(storeName);
            values.forEach((value) => objectStore.put(value));
            transaction.oncomplete = resolve;
            transaction.onerror = () => reject(transaction.error || new Error("Offline storage transaction failed."));
            transaction.onabort = () => reject(transaction.error || new Error("Offline storage transaction was aborted."));
        }));
    }

    root.EurogripOfflineStore = {
        getOutbox: () => getAll("outbox"),
        getForOwner: (ownerId) => getAll("outbox").then((entries) =>
            entries.filter((entry) => entry.ownerId === ownerId)),
        saveEntry: (entry) => put("outbox", entry),
        removeEntry: (id) => remove("outbox", id),
        saveAuth: (ownerId, token) => put("auth", { id: ownerId, token }),
        getAuth: (ownerId) => run("auth", "readonly", (store) => store.get(ownerId)),
        saveCatalogue: (ownerId, products) => putMany("catalogue", products.map((product) =>
            ({
                key: ownerId + ":" + product.id,
                ownerId: ownerId,
                id: product.id,
                model: product.model,
                size: product.size,
                price: product.price,
                stock: product.stock
            }))),
        getCatalogue: (ownerId) => getAll("catalogue").then((products) =>
            products.filter((product) => product.ownerId === ownerId))
    };
})(self);
