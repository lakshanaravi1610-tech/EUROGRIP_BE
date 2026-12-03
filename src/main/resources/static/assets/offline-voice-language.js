(function () {
    "use strict";

    const messages = {
        en: {
            listen: "Start voice assistant",
            stop: "Stop listening",
            read: "Read this page aloud",
            listening: "Listening. Say a command.",
            unavailable: "Voice recognition is not supported in this browser.",
            readUnavailable: "Text-to-speech is not supported in this browser.",
            commandUnknown: "Command not recognized. Try “show my sales” or “order tyre”.",
            error: "Voice assistant error. Check microphone permissions and try again.",
            noSpeech: "No voice was heard. Tap the microphone and try again.",
            reading: "Reading this page aloud."
        },
        hi: {
            listen: "आवाज़ सहायक शुरू करें",
            stop: "सुनना बंद करें",
            read: "यह पेज आवाज़ में सुनें",
            listening: "सुन रहा है। कोई निर्देश बोलें।",
            unavailable: "इस ब्राउज़र में आवाज़ पहचान उपलब्ध नहीं है।",
            readUnavailable: "इस ब्राउज़र में टेक्स्ट को आवाज़ में पढ़ना उपलब्ध नहीं है।",
            commandUnknown: "निर्देश समझ नहीं आया। बिक्री दिखाओ या टायर ऑर्डर कहें।",
            error: "वॉइस सहायक में समस्या। माइक्रोफ़ोन अनुमति जांचें और फिर कोशिश करें।",
            noSpeech: "आवाज़ नहीं मिली। माइक्रोफ़ोन दबाकर फिर कोशिश करें।",
            reading: "यह पेज आवाज़ में पढ़ा जा रहा है।"
        },
        ta: {
            listen: "குரல் உதவியைத் தொடங்கு",
            stop: "கேட்பதை நிறுத்து",
            read: "இந்தப் பக்கத்தை குரலில் படி",
            listening: "கேட்கிறோம். ஒரு கட்டளையைச் சொல்லுங்கள்.",
            unavailable: "இந்த உலாவியில் குரல் அறிதல் கிடைக்கவில்லை.",
            readUnavailable: "இந்த உலாவியில் உரையை குரலில் வாசிக்கும் வசதி இல்லை.",
            commandUnknown: "கட்டளையைப் புரிந்துகொள்ள முடியவில்லை. விற்பனையைக் காட்டு அல்லது டயர் ஆர்டர் என்று சொல்லுங்கள்.",
            error: "குரல் உதவியில் பிழை. மைக்ரோஃபோன் அனுமதியைச் சரிபார்த்து மீண்டும் முயற்சிக்கவும்.",
            noSpeech: "குரல் கேட்கவில்லை. மைக்ரோஃபோனைத் தொட்டு மீண்டும் முயற்சிக்கவும்.",
            reading: "இந்தப் பக்கம் குரலில் வாசிக்கப்படுகிறது."
        }
    };

    function applyLanguage() {
        const selected = messages[document.documentElement.lang] ? document.documentElement.lang : "en";
        const language = messages[selected];
        const listenButton = document.querySelector("[data-voice-listen]");
        if (listenButton) {
            listenButton.dataset.startLabel = language.listen;
            listenButton.dataset.stopLabel = language.stop;
            listenButton.setAttribute("aria-label", language.listen);
            listenButton.title = language.listen;
        }
        const readButton = document.querySelector("[data-voice-read]");
        if (readButton) {
            readButton.textContent = language.read;
            readButton.setAttribute("aria-label", language.read);
            readButton.title = language.read;
        }
        const status = document.getElementById("voice-status");
        if (status) {
            status.dataset.listening = language.listening;
            status.dataset.unavailable = language.unavailable;
            status.dataset.readUnavailable = language.readUnavailable;
            status.dataset.commandUnknown = language.commandUnknown;
            status.dataset.error = language.error;
            status.dataset.noSpeech = language.noSpeech;
            status.dataset.reading = language.reading;
        }
    }

    window.addEventListener("eurogrip-language-change", applyLanguage);
    applyLanguage();
})();
