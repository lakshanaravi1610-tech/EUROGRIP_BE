(() => {
    const root = document.documentElement;
    const storedTheme = window.localStorage.getItem("eurogrip-theme");
    const prefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
    root.dataset.theme = storedTheme || (prefersDark ? "dark" : "light");
    const offlineShell = root.dataset.offlineShell === "true";
    if (!offlineShell) {
        window.sessionStorage.setItem("eurogrip-language", root.lang || "en");
    }
    if (!document.querySelector('link[rel="manifest"]')) {
        const manifest = document.createElement("link");
        manifest.rel = "manifest";
        manifest.href = "/manifest.webmanifest";
        document.head.appendChild(manifest);
    }

    document.querySelectorAll(".theme-toggle").forEach((button) => {
        button.addEventListener("click", () => {
            const theme = root.dataset.theme === "dark" ? "light" : "dark";
            root.dataset.theme = theme;
            window.localStorage.setItem("eurogrip-theme", theme);
        });
    });
})();
