(function () {
    "use strict";

    const listenButton = document.querySelector("[data-voice-listen]");
    const readButton = document.querySelector("[data-voice-read]");
    const status = document.getElementById("voice-status");
    if (!status) {
        return;
    }

    const Recognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    const commands = [
        {
            path: "/mechanic/sales",
            terms: ["show my sales", "my sales", "sales", "मेरी बिक्री", "बिक्री दिखाओ", "என் விற்பனை", "விற்பனை"]
        },
        {
            path: "/mechanic/orders/new",
            terms: ["order tyre", "order tire", "place order", "new order", "टायर ऑर्डर", "ऑर्डर दें", "ऑर्डर करो", "டயர் ஆர்டர்", "ஆர்டர் செய்", "புதிய ஆர்டர்"]
        },
        {
            path: "/mechanic/catalogue",
            terms: ["catalogue", "catalog", "tyre list", "टायर सूची", "कैटलॉग", "டயர் பட்டியல்", "பட்டியல்"]
        },
        {
            path: "/mechanic/rewards",
            terms: ["rewards", "इनाम", "வெகுமதிகள்"]
        },
        {
            path: "/leaderboard",
            terms: ["leaderboard", "लीडरबोर्ड", "தரவரிசை"]
        },
        {
            path: "/mechanic/vault",
            terms: ["cloud vault", "vault", "क्लाउड वॉल्ट", "वॉल्ट", "கிளவுட் வால்ட்", "வால்ட்"]
        },
        {
            path: "/dashboard",
            terms: ["dashboard", "home", "डैशबोर्ड", "होम", "முகப்பு", "முகப்புப் பக்கம்"]
        },
        {
            path: "/admin/inventory",
            terms: ["inventory", "इन्वेंटरी", "இருப்பு"]
        },
        {
            path: "/admin/orders",
            terms: ["manage orders", "admin orders", "ऑर्डर प्रबंधन", "ஆர்டர்களை நிர்வகி"]
        },
        {
            path: "/admin/analytics",
            terms: ["analytics", "campaigns", "विश्लेषण", "பகுப்பாய்வு"]
        },
        {
            path: "/admin/economics",
            terms: ["program economics", "economics", "कार्यक्रम बजट", "பட்ஜெட்"]
        }
    ];
    const readTerms = ["read this page", "read page", "read screen", "पेज पढ़ें", "स्क्रीन पढ़ें", "இந்தப் பக்கத்தைப் படி", "பக்கத்தைப் படிக்கவும்"];
    let recognition = null;
    let listening = false;

    function browserLanguage() {
        const language = document.documentElement.lang;
        if (language === "hi") {
            return "hi-IN";
        }
        if (language === "ta") {
            return "ta-IN";
        }
        return "en-IN";
    }

    function setStatus(message) {
        status.textContent = message || "";
    }

    function readPage() {
        if (!window.speechSynthesis || typeof window.SpeechSynthesisUtterance !== "function") {
            setStatus(status.dataset.readUnavailable);
            return;
        }
        const main = document.querySelector("main");
        const text = main ? main.innerText.replace(/\s+/g, " ").trim() : "";
        if (!text) {
            setStatus(status.dataset.commandUnknown);
            return;
        }
        window.speechSynthesis.cancel();
        const utterance = new window.SpeechSynthesisUtterance(text);
        utterance.lang = browserLanguage();
        utterance.onerror = function () {
            setStatus(status.dataset.error);
        };
        setStatus(status.dataset.reading);
        window.speechSynthesis.speak(utterance);
    }

    function handleCommand(transcript) {
        const command = transcript.toLocaleLowerCase().trim();
        if (readTerms.some((term) => command.indexOf(term) !== -1)) {
            readPage();
            return;
        }
        const match = commands.find((item) => item.terms.some((term) => command.indexOf(term) !== -1));
        if (match) {
            window.location.assign(match.path);
            return;
        }
        setStatus(status.dataset.commandUnknown);
    }

    if (listenButton) {
        listenButton.addEventListener("click", function () {
            if (!Recognition) {
                setStatus(status.dataset.unavailable);
                return;
            }
            if (listening) {
                recognition.stop();
                return;
            }
            if (!recognition) {
                recognition = new Recognition();
                recognition.continuous = false;
                recognition.interimResults = false;
                recognition.maxAlternatives = 1;
                recognition.onstart = function () {
                    listening = true;
                    listenButton.setAttribute("aria-pressed", "true");
                    listenButton.setAttribute("aria-label", listenButton.dataset.stopLabel);
                    listenButton.title = listenButton.dataset.stopLabel;
                    setStatus(status.dataset.listening);
                };
                recognition.onend = function () {
                    listening = false;
                    listenButton.setAttribute("aria-pressed", "false");
                    listenButton.setAttribute("aria-label", listenButton.dataset.startLabel);
                    listenButton.title = listenButton.dataset.startLabel;
                };
                recognition.onerror = function (event) {
                    if (event.error === "aborted") {
                        return;
                    }
                    setStatus(event.error === "no-speech" ? status.dataset.noSpeech : status.dataset.error);
                };
                recognition.onresult = function (event) {
                    const result = event.results && event.results[0] && event.results[0][0];
                    if (result && result.transcript) {
                        handleCommand(result.transcript);
                    } else {
                        setStatus(status.dataset.noSpeech);
                    }
                };
            }
            recognition.lang = browserLanguage();
            try {
                recognition.start();
            } catch (error) {
                setStatus(status.dataset.error);
            }
        });
    }

    if (readButton) {
        readButton.addEventListener("click", readPage);
    }
})();
