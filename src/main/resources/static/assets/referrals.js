(() => {
    const button = document.getElementById("share-referral");
    const input = document.getElementById("referral-link");
    const status = document.getElementById("referral-status");
    if (!button || !input || !status) return;

    button.addEventListener("click", async () => {
        const url = new URL(input.value, window.location.origin).toString();
        try {
            if (navigator.share) {
                await navigator.share({ title: button.dataset.title, url });
                status.textContent = button.dataset.shared;
                return;
            }
            if (navigator.clipboard && window.isSecureContext) {
                await navigator.clipboard.writeText(url);
                status.textContent = button.dataset.copied;
                return;
            }
        } catch (error) {
            if (error.name === "AbortError") return;
        }
        input.value = url;
        input.select();
        status.textContent = button.dataset.manual;
    });
})();
