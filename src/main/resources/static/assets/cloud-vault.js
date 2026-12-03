(function () {
    "use strict";

    const root = document.getElementById("cloud-vault");
    if (!root) {
        return;
    }

    let canvas = document.getElementById("vault-cloud-canvas");
    const visualStatus = document.getElementById("vault-visual-status");
    const tabs = Array.from(root.querySelectorAll("[data-vault-tab]"));
    const panels = Array.from(root.querySelectorAll("[data-vault-panel]"));
    const data = [
        { key: "sales", label: root.dataset.salesLabel, count: Number(root.dataset.salesCount) || 0 },
        { key: "orders", label: root.dataset.ordersLabel, count: Number(root.dataset.ordersCount) || 0 },
        { key: "documents", label: root.dataset.documentsLabel, count: Number(root.dataset.documentsCount) || 0 }
    ];
    let activeTab = "sales";
    let scene;
    let renderer;
    let nodes = [];
    let animationFrame = 0;
    let fallbackActive = false;

    function setVisualStatus(message) {
        visualStatus.textContent = message || "";
    }

    function selectTab(key) {
        activeTab = key;
        tabs.forEach((tab) => {
            const selected = tab.dataset.vaultTab === key;
            tab.setAttribute("aria-selected", String(selected));
            tab.tabIndex = selected ? 0 : -1;
        });
        panels.forEach((panel) => {
            panel.hidden = panel.dataset.vaultPanel !== key;
        });
        if (renderer && scene) {
            nodes.forEach((node) => {
                node.scale.setScalar(node.userData.key === activeTab ? 1.35 : 1);
            });
            renderer.render(scene, scene.userData.camera);
        } else if (fallbackActive) {
            drawFallback();
        }
    }

    tabs.forEach((tab, index) => {
        tab.addEventListener("click", () => selectTab(tab.dataset.vaultTab));
        tab.addEventListener("keydown", (event) => {
            const next = event.key === "ArrowRight" ? (index + 1) % tabs.length
                : event.key === "ArrowLeft" ? (index + tabs.length - 1) % tabs.length
                    : event.key === "Home" ? 0
                        : event.key === "End" ? tabs.length - 1
                            : -1;
            if (next >= 0) {
                event.preventDefault();
                tabs[next].focus();
                selectTab(tabs[next].dataset.vaultTab);
            }
        });
    });

    function drawFallback() {
        if (!canvas || !canvas.isConnected) {
            return;
        }
        const bounds = canvas.getBoundingClientRect();
        if (!bounds.width || !bounds.height) {
            return;
        }
        const ratio = Math.min(window.devicePixelRatio || 1, 1.5);
        canvas.width = Math.round(bounds.width * ratio);
        canvas.height = Math.round(bounds.height * ratio);
        const context = canvas.getContext("2d");
        if (!context) {
            if (canvas.parentNode && !canvas.dataset.fallbackCanvas) {
                const replacement = canvas.cloneNode(false);
                replacement.dataset.fallbackCanvas = "true";
                canvas.replaceWith(replacement);
                canvas = replacement;
                if (renderer) {
                    renderer.dispose();
                }
                renderer = null;
                scene = null;
                nodes = [];
                drawFallback();
                return;
            }
            setVisualStatus(root.dataset.fallback);
            return;
        }
        context.setTransform(ratio, 0, 0, ratio, 0, 0);
        context.clearRect(0, 0, bounds.width, bounds.height);
        const style = getComputedStyle(document.documentElement);
        const green = style.getPropertyValue("--green").trim() || "#176b45";
        const line = style.getPropertyValue("--line").trim() || "#e4e9e3";
        const surface = style.getPropertyValue("--surface").trim() || "#fff";
        const page = style.getPropertyValue("--page").trim() || "#f5f7f3";
        const centerX = bounds.width / 2;
        const centerY = bounds.height / 2;
        context.strokeStyle = line;
        context.lineWidth = 1;
        [0.24, 0.37].forEach((radius) => {
            context.beginPath();
            context.ellipse(centerX, centerY, bounds.width * radius, bounds.height * radius, -0.3, 0, Math.PI * 2);
            context.stroke();
        });
        context.textAlign = "center";
        context.fillStyle = green;
        context.font = "42px system-ui";
        context.fillText("☁", centerX, centerY + 13);
        const positions = [
            [centerX - bounds.width * 0.27, centerY - bounds.height * 0.19],
            [centerX + bounds.width * 0.27, centerY - bounds.height * 0.19],
            [centerX, centerY + bounds.height * 0.29]
        ];
        data.forEach((item, index) => {
            const [x, y] = positions[index];
            const selected = item.key === activeTab;
            context.beginPath();
            context.arc(x, y, selected ? 23 : 18, 0, Math.PI * 2);
            context.fillStyle = selected ? green : surface;
            context.fill();
            context.strokeStyle = green;
            context.stroke();
            context.fillStyle = selected ? page : green;
            context.font = "600 12px system-ui";
            context.fillText(String(item.count), x, y + 4);
            context.fillStyle = green;
            context.font = "600 12px system-ui";
            context.fillText(item.label, x, y + 40);
        });
    }

    function drawCanvasFallback(message) {
        fallbackActive = true;
        setVisualStatus(message || root.dataset.fallback);
        drawFallback();
    }

    function initializeThree(THREE) {
        try {
            const width = Math.max(1, canvas.clientWidth);
            const height = Math.max(1, canvas.clientHeight);
            renderer = new THREE.WebGLRenderer({ canvas: canvas, alpha: true, antialias: false });
            renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
            renderer.setSize(width, height, false);
            renderer.setClearColor(0x000000, 0);
            scene = new THREE.Scene();
            const camera = new THREE.PerspectiveCamera(42, width / height, 0.1, 100);
            camera.position.z = 7;
            scene.userData.camera = camera;

            const group = new THREE.Group();
            scene.add(group);
            const core = new THREE.Mesh(
                new THREE.SphereGeometry(1.05, 24, 16),
                new THREE.MeshBasicMaterial({ color: 0x176b45, transparent: true, opacity: 0.72 })
            );
            group.add(core);
            const positions = [
                [-2.0, 0.55, 0.2],
                [2.0, 0.55, -0.2],
                [0, -1.65, 0.4]
            ];
            nodes = data.map((item, index) => {
                const position = positions[index];
                const mesh = new THREE.Mesh(
                    new THREE.SphereGeometry(0.3, 16, 12),
                    new THREE.MeshBasicMaterial({
                        color: item.key === activeTab ? 0x176b45 : 0x89b842
                    })
                );
                mesh.position.set(position[0], position[1], position[2]);
                mesh.userData.key = item.key;
                group.add(mesh);
                const points = [
                    new THREE.Vector3(0, 0, 0),
                    new THREE.Vector3(position[0], position[1], position[2])
                ];
                group.add(new THREE.Line(
                    new THREE.BufferGeometry().setFromPoints(points),
                    new THREE.LineBasicMaterial({ color: 0x89b842, transparent: true, opacity: 0.65 })
                ));
                return mesh;
            });

            function resize() {
                const nextWidth = Math.max(1, canvas.clientWidth);
                const nextHeight = Math.max(1, canvas.clientHeight);
                renderer.setSize(nextWidth, nextHeight, false);
                camera.aspect = nextWidth / nextHeight;
                camera.updateProjectionMatrix();
                renderer.render(scene, camera);
            }

            if ("ResizeObserver" in window) {
                new ResizeObserver(resize).observe(canvas);
            } else {
                window.addEventListener("resize", resize);
            }
            setVisualStatus(root.dataset.ready);
            resize();

            function animate() {
                if (document.hidden) {
                    return;
                }
                group.rotation.y += 0.0025;
                core.scale.setScalar(1 + Math.sin(Date.now() * 0.0015) * 0.025);
                renderer.render(scene, camera);
                animationFrame = window.requestAnimationFrame(animate);
            }

            if (!window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
                animate();
                document.addEventListener("visibilitychange", () => {
                    if (document.hidden) {
                        window.cancelAnimationFrame(animationFrame);
                    } else {
                        animate();
                    }
                });
            }
        } catch (error) {
            drawCanvasFallback(root.dataset.fallback);
        }
    }

    function loadThreeScript() {
        setVisualStatus(root.dataset.loading);
        const script = document.createElement("script");
        script.src = root.dataset.threeUrl;
        script.crossOrigin = "anonymous";
        script.onload = () => {
            if (window.THREE) {
                initializeThree(window.THREE);
            } else {
                drawCanvasFallback(root.dataset.fallback);
            }
        };
        script.onerror = () => drawCanvasFallback(root.dataset.fallback);
        document.head.appendChild(script);
    }

    function loadThree() {
        if ("serviceWorker" in navigator) {
            let started = false;
            let timeout;
            const start = () => {
                if (!started) {
                    started = true;
                    window.clearTimeout(timeout);
                    loadThreeScript();
                }
            };
            timeout = window.setTimeout(start, 4000);
            navigator.serviceWorker.ready.then(() => {
                if (navigator.serviceWorker.controller) {
                    start();
                } else {
                    navigator.serviceWorker.addEventListener("controllerchange", start, { once: true });
                }
            }, start);
        } else {
            loadThreeScript();
        }
    }

    selectTab("sales");
    const lowEndDevice = (navigator.deviceMemory && navigator.deviceMemory < 2)
        || (navigator.hardwareConcurrency && navigator.hardwareConcurrency <= 2);
    if (lowEndDevice) {
        drawCanvasFallback(root.dataset.lowEnd);
    } else if ("IntersectionObserver" in window) {
        const observer = new IntersectionObserver((entries) => {
            if (entries.some((entry) => entry.isIntersecting)) {
                observer.disconnect();
                loadThree();
            }
        });
        observer.observe(canvas);
    } else {
        loadThree();
    }

    const uploadForm = root.querySelector("[data-vault-upload]");
    if (uploadForm) {
        uploadForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            const input = uploadForm.querySelector('input[type="file"]');
            const button = uploadForm.querySelector('button[type="submit"]');
            const message = document.getElementById("vault-upload-status");
            if (!input.files || !input.files.length) {
                message.textContent = uploadForm.dataset.errorInvalid;
                return;
            }
            const csrf = uploadForm.querySelector('input[name="_csrf"]');
            const headers = csrf ? { "X-CSRF-TOKEN": csrf.value } : {};
            button.disabled = true;
            message.textContent = "";
            try {
                const response = await fetch(uploadForm.dataset.api, {
                    method: "POST",
                    credentials: "same-origin",
                    headers: headers,
                    body: new FormData(uploadForm)
                });
                if (!response.ok) {
                    message.textContent = response.status === 401 || response.status === 403 ? uploadForm.dataset.errorAuth
                        : response.status === 413 ? uploadForm.dataset.errorSize
                        : response.status === 415 ? uploadForm.dataset.errorType
                            : response.status === 503 ? uploadForm.dataset.errorUnavailable
                                : response.status >= 500 ? uploadForm.dataset.errorStorage
                                    : uploadForm.dataset.errorInvalid;
                    return;
                }
                window.location.assign(window.location.pathname + "?uploaded=true");
            } catch (error) {
                message.textContent = uploadForm.dataset.errorNetwork;
            } finally {
                button.disabled = false;
            }
        });
    }

    window.addEventListener("resize", () => {
        if (!renderer && fallbackActive) {
            drawFallback();
        }
    });
})();
