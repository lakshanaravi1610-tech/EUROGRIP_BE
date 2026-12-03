(function () {
    "use strict";

    const runtime = window.EurogripOfflineRuntime;
    const store = window.EurogripOfflineStore;
    const offlineShell = document.documentElement.dataset.offlineShell === "true";

    function message(key, fallback) {
        return (window.EurogripOfflineMessages || {})[key] || fallback;
    }

    function createRequestId() {
        if (window.crypto && window.crypto.randomUUID) {
            return window.crypto.randomUUID();
        }
        const bytes = new Uint8Array(16);
        window.crypto.getRandomValues(bytes);
        bytes[6] = (bytes[6] & 15) | 64;
        bytes[8] = (bytes[8] & 63) | 128;
        return Array.from(bytes, (byte) => byte.toString(16).padStart(2, "0"))
            .join("").replace(/^(.{8})(.{4})(.{4})(.{4})(.{12})$/, "$1-$2-$3-$4-$5");
    }

    function productsFromPage() {
        const products = [];
        document.querySelectorAll('select[name="productId"] option[value]').forEach((option) => {
            if (option.value && option.dataset.model) {
                products.push({
                    id: option.value,
                    model: option.dataset.model,
                    size: option.dataset.size || "",
                    price: option.dataset.price || "",
                    stock: ""
                });
            }
        });
        document.querySelectorAll(".order-product[data-product-id]").forEach((article) => {
            products.push({
                id: article.dataset.productId,
                model: article.dataset.model || "",
                size: article.dataset.size || "",
                price: article.dataset.price || "",
                stock: article.dataset.stock || ""
            });
        });
        return products.filter((product) => product.id);
    }

    async function cacheProducts(ownerId) {
        if (!ownerId || offlineShell || !store) {
            return;
        }
        const products = productsFromPage();
        if (products.length) {
            await store.saveCatalogue(ownerId, products);
        }
    }

    function buildSalePayload(form, ownerId, requestId) {
        const data = new FormData(form);
        return {
            productId: String(data.get("productId") || ""),
            quantity: Number(data.get("quantity")),
            sellingPrice: String(data.get("sellingPrice") || ""),
            soldAt: String(data.get("soldAt") || ""),
            clientRequestId: requestId,
            clientOwnerId: ownerId
        };
    }

    function buildOrderPayload(form, ownerId, requestId) {
        const items = Array.from(form.querySelectorAll(".order-product[data-product-id]"))
            .map((article) => ({
                productId: article.dataset.productId,
                quantity: Number(article.querySelector('input[type="number"]').value)
            }))
            .filter((item) => item.quantity > 0);
        if (!items.length) {
            throw new Error(message("offlineInvalidOrder", "Choose a quantity before saving the order."));
        }
        return { items: items, clientRequestId: requestId, clientOwnerId: ownerId };
    }

    function describe(kind, payload, form) {
        if (kind === "sale") {
            const option = form.querySelector('select[name="productId"] option:checked');
            return (option ? option.textContent : message("offlineSaleTitle", "Sale"))
                + " · " + payload.quantity;
        }
        return message("offlineOrderTitle", "Order") + " · "
            + payload.items.reduce((sum, item) => sum + item.quantity, 0);
    }

    function resetAfterQueued(form, kind) {
        if (form.isConnected) {
            form.reset();
            return;
        }
        if (kind === "order") {
            document.querySelectorAll("#offline-order-products input[type='number']")
                .forEach((input) => { input.value = "0"; });
        }
    }

    async function submitForm(form, event) {
        event.preventDefault();
        if (form.dataset.submitting || !form.reportValidity()) {
            return;
        }
        form.dataset.submitting = "true";
        const button = form.querySelector('button[type="submit"]');
        if (button) {
            button.disabled = true;
        }
        try {
            await runtime.ready;
            const ownerId = form.dataset.shopUserId || runtime.ownerId;
            if (!ownerId) {
                throw new Error(message("offlineNeedsLogin", "Open a sales or order page online first."));
            }
            const token = await runtime.getToken(ownerId);
            if (!token) {
                throw new Error(message("offlineNeedsLogin", "Open a sales or order page online first."));
            }
            const kind = form.dataset.offlineKind;
            const endpoint = form.dataset.api;
            const requestId = createRequestId();
            const payload = kind === "sale"
                ? buildSalePayload(form, ownerId, requestId)
                : buildOrderPayload(form, ownerId, requestId);
            if (!navigator.onLine) {
                await runtime.enqueue(kind, endpoint, payload, describe(kind, payload, form));
                runtime.setResult(message("offlineQueued", "Saved on this device for sync."), form);
                resetAfterQueued(form, kind);
                return;
            }
            let response;
            try {
                response = await fetch(endpoint, {
                    method: "POST",
                    credentials: "same-origin",
                    headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": token },
                    body: JSON.stringify(payload)
                });
            } catch (error) {
                await runtime.enqueue(kind, endpoint, payload, describe(kind, payload, form));
                runtime.setResult(message("offlineQueued", "Saved on this device for sync."), form);
                resetAfterQueued(form, kind);
                return;
            }
            if (response.ok) {
                window.location.assign(kind === "sale"
                    ? "/mechanic/sales?saved=true"
                    : "/mechanic/orders?placed=true");
                return;
            }
            if (response.status === 401 || response.status === 403) {
                await runtime.enqueue(
                    kind, endpoint, payload, describe(kind, payload, form), "auth-needed");
                runtime.setResult(message("offlineAuthNeeded", "Saved; sign in again to sync."), form);
                resetAfterQueued(form, kind);
            } else if (response.status >= 500 || response.status === 429) {
                await runtime.enqueue(kind, endpoint, payload, describe(kind, payload, form));
                runtime.setResult(message("offlineQueued", "Saved on this device for sync."), form);
                resetAfterQueued(form, kind);
            } else {
                runtime.setResult(response.status === 409
                    ? message("offlineNeedsReview", "Stock or details changed. Review this entry and try again.")
                    : message("offlineSaveError", "The server rejected this entry. Check the details and try again."),
                form);
            }
        } catch (error) {
            runtime.setResult(error.message || message("offlineSaveError", "Could not save this entry offline."), form);
        } finally {
            delete form.dataset.submitting;
            if (button) {
                button.disabled = false;
            }
        }
    }

    function populateOfflineForms(products) {
        const saleSelect = document.getElementById("offline-sale-product");
        if (saleSelect) {
            saleSelect.replaceChildren();
            const prompt = document.createElement("option");
            prompt.value = "";
            prompt.textContent = message("offlineSelectProduct", "Choose a tyre");
            saleSelect.appendChild(prompt);
            products.forEach((product) => {
                const option = document.createElement("option");
                option.value = product.id;
                option.textContent = product.model + " · " + product.size + " (₹" + product.price + ")";
                saleSelect.appendChild(option);
            });
            saleSelect.disabled = products.length === 0;
        }
        const list = document.getElementById("offline-order-products");
        if (list) {
            list.replaceChildren();
            products.slice(0, 20).forEach((product) => {
                const article = document.createElement("article");
                article.className = "order-product";
                article.dataset.productId = product.id;
                article.innerHTML = '<div class="order-product-copy"><span class="product-icon" aria-hidden="true">🛞</span>'
                    + '<div><h2></h2><p></p><strong></strong><small></small></div></div>'
                    + '<label class="quantity-control"><span></span><input type="number" min="0" max="100" step="1" value="0"></label>';
                article.querySelector("h2").textContent = product.model;
                article.querySelector("p").textContent = product.size;
                article.querySelector("strong").textContent = "₹" + product.price;
                article.querySelector("small").textContent = product.stock
                    ? "Available: " + product.stock
                    : "";
                article.querySelector(".quantity-control span").textContent =
                    message("offlineQuantity", "Quantity");
                list.appendChild(article);
            });
        }
    }

    async function initialize() {
        await runtime.ready;
        await cacheProducts(runtime.ownerId);
        if (offlineShell && runtime.ownerId) {
            const products = await store.getCatalogue(runtime.ownerId);
            populateOfflineForms(products);
            if (!products.length) {
                runtime.setResult(message("offlineNoProducts", "Open the tyre catalogue while online first."));
            }
        }
        document.querySelectorAll("form[data-offline-kind]").forEach((form) => {
            form.addEventListener("submit", (event) => submitForm(form, event));
        });
        const orderButton = document.getElementById("offline-save-order");
        if (orderButton) {
            orderButton.addEventListener("click", (event) => {
                event.preventDefault();
                const form = document.createElement("form");
                form.dataset.offlineKind = "order";
                form.dataset.api = "/api/orders";
                document.querySelectorAll("#offline-order-products .order-product")
                    .forEach((article) => form.appendChild(article.cloneNode(true)));
                submitForm(form, event);
            });
        }
        const syncButton = document.getElementById("offline-sync-now");
        if (syncButton) {
            syncButton.addEventListener("click", () => runtime.syncOwner(runtime.ownerId));
        }
    }

    if (runtime && store) {
        initialize().catch((error) => {
            console.error("Offline forms could not initialize.", error);
            runtime.setResult(error.message || message("offlineStorageError", "Offline storage is unavailable."));
        });
    }
})();
