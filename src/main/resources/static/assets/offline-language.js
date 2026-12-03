(function () {
    "use strict";

    const messages = {
        en: {
            offlineEyebrow: "Offline mode",
            offlineTitle: "You can keep working",
            offlineDescription: "Sales and orders saved here will sync when your connection returns.",
            offlineSaleTitle: "Record a sale",
            offlineProduct: "Tyre",
            offlineDate: "Sale date",
            offlineQuantity: "Quantity",
            offlinePrice: "Selling price per tyre (₹)",
            offlineSaveSale: "Save sale",
            offlineOrderTitle: "Place an order",
            offlineSaveOrder: "Save order",
            offlineQueueTitle: "Saved on this device",
            offlineQueueEmpty: "No pending sales or orders.",
            offlineSyncNow: "Sync now",
            offlineSignIn: "Sign in when you are back online",
            offlineNeedsLogin: "Open a sales or order page online first to enable offline work.",
            offlineNoProducts: "No tyre catalogue is saved yet. Open the catalogue while online.",
            offlineSelectProduct: "Choose a tyre",
            offlineInvalidOrder: "Choose a quantity before saving the order.",
            offlineQueued: "Saved on this device. It will sync when your connection returns.",
            offlineNeedsReview: "This item could not sync. Check stock or details, then remove and enter it again.",
            offlineAuthNeeded: "Sign in again with this shop when online to sync this item.",
            offlineRemove: "Remove",
            offlineSavedSale: "Sale saved for sync.",
            offlineSavedOrder: "Order saved for sync.",
            offlineOnline: "Online",
            offline: "Offline",
            offlineSyncing: "Syncing saved changes",
            offlinePending: "{count} saved changes to sync",
            offlineAttention: "{count} saved changes need review",
            offlineStorageError: "Offline storage is unavailable in this browser.",
            offlineSaveError: "We could not save this for offline sync."
        },
        hi: {
            offlineEyebrow: "ऑफ़लाइन मोड",
            offlineTitle: "आप काम जारी रख सकते हैं",
            offlineDescription: "यहाँ सहेजी गई बिक्री और ऑर्डर कनेक्शन लौटने पर सिंक होंगे।",
            offlineSaleTitle: "बिक्री दर्ज करें",
            offlineProduct: "टायर",
            offlineDate: "बिक्री की तारीख",
            offlineQuantity: "मात्रा",
            offlinePrice: "प्रति टायर बिक्री मूल्य (₹)",
            offlineSaveSale: "बिक्री सहेजें",
            offlineOrderTitle: "ऑर्डर दें",
            offlineSaveOrder: "ऑर्डर सहेजें",
            offlineQueueTitle: "इस डिवाइस पर सहेजे गए",
            offlineQueueEmpty: "कोई बिक्री या ऑर्डर सिंक के लिए बाकी नहीं है।",
            offlineSyncNow: "अभी सिंक करें",
            offlineSignIn: "ऑनलाइन होने पर साइन इन करें",
            offlineNeedsLogin: "ऑफ़लाइन काम शुरू करने के लिए पहले ऑनलाइन बिक्री या ऑर्डर पेज खोलें।",
            offlineNoProducts: "टायर सूची अभी सहेजी नहीं गई। ऑनलाइन रहते हुए सूची खोलें।",
            offlineSelectProduct: "टायर चुनें",
            offlineInvalidOrder: "ऑर्डर सहेजने से पहले मात्रा चुनें।",
            offlineQueued: "इस डिवाइस पर सहेजा गया। कनेक्शन लौटने पर सिंक होगा।",
            offlineNeedsReview: "यह आइटम सिंक नहीं हुआ। स्टॉक या जानकारी जांचें, फिर इसे हटाकर दोबारा दर्ज करें।",
            offlineAuthNeeded: "इसे सिंक करने के लिए ऑनलाइन होकर इसी दुकान से फिर साइन इन करें।",
            offlineRemove: "हटाएं",
            offlineSavedSale: "बिक्री सिंक के लिए सहेजी गई।",
            offlineSavedOrder: "ऑर्डर सिंक के लिए सहेजा गया।",
            offlineOnline: "ऑनलाइन",
            offline: "ऑफ़लाइन",
            offlineSyncing: "सहेजे गए बदलाव सिंक हो रहे हैं",
            offlinePending: "{count} सहेजे गए बदलाव सिंक होने बाकी हैं",
            offlineAttention: "{count} सहेजे गए बदलावों की जांच ज़रूरी है",
            offlineStorageError: "इस ब्राउज़र में ऑफ़लाइन स्टोरेज उपलब्ध नहीं है।",
            offlineSaveError: "ऑफ़लाइन सिंक के लिए इसे सहेज नहीं सके।"
        },
        ta: {
            offlineEyebrow: "ஆஃப்லைன் பயன்முறை",
            offlineTitle: "நீங்கள் தொடர்ந்து வேலை செய்யலாம்",
            offlineDescription: "இங்கே சேமிக்கும் விற்பனையும் ஆர்டர்களும் இணைப்பு திரும்பியதும் ஒத்திசைக்கப்படும்.",
            offlineSaleTitle: "விற்பனையைப் பதிவு செய்",
            offlineProduct: "டயர்",
            offlineDate: "விற்பனை தேதி",
            offlineQuantity: "அளவு",
            offlinePrice: "ஒரு டயரின் விற்பனை விலை (₹)",
            offlineSaveSale: "விற்பனையைச் சேமி",
            offlineOrderTitle: "ஆர்டர் செய்",
            offlineSaveOrder: "ஆர்டரைச் சேமி",
            offlineQueueTitle: "இந்த சாதனத்தில் சேமித்தவை",
            offlineQueueEmpty: "ஒத்திசைக்க விற்பனையோ ஆர்டரோ இல்லை.",
            offlineSyncNow: "இப்போது ஒத்திசை",
            offlineSignIn: "இணைப்பு வந்ததும் உள்நுழைக",
            offlineNeedsLogin: "ஆஃப்லைனில் வேலை செய்ய, முதலில் ஆன்லைனில் விற்பனை அல்லது ஆர்டர் பக்கத்தைத் திறக்கவும்.",
            offlineNoProducts: "டயர் பட்டியல் இன்னும் சேமிக்கப்படவில்லை. ஆன்லைனில் பட்டியலைத் திறக்கவும்.",
            offlineSelectProduct: "டயரைத் தேர்ந்தெடுக்கவும்",
            offlineInvalidOrder: "ஆர்டரைச் சேமிப்பதற்கு முன் அளவைத் தேர்ந்தெடுக்கவும்.",
            offlineQueued: "இந்த சாதனத்தில் சேமிக்கப்பட்டது. இணைப்பு திரும்பியதும் ஒத்திசைக்கப்படும்.",
            offlineNeedsReview: "இந்த உருப்படி ஒத்திசைக்கப்படவில்லை. இருப்பு அல்லது விவரங்களைச் சரிபார்த்து மீண்டும் உள்ளிடவும்.",
            offlineAuthNeeded: "ஒத்திசைக்க ஆன்லைனில் இந்தக் கடை கணக்கில் மீண்டும் உள்நுழைக.",
            offlineRemove: "நீக்கு",
            offlineSavedSale: "விற்பனை ஒத்திசைக்கச் சேமிக்கப்பட்டது.",
            offlineSavedOrder: "ஆர்டர் ஒத்திசைக்கச் சேமிக்கப்பட்டது.",
            offlineOnline: "ஆன்லைன்",
            offline: "ஆஃப்லைன்",
            offlineSyncing: "சேமித்த மாற்றங்கள் ஒத்திசைக்கப்படுகின்றன",
            offlinePending: "{count} சேமித்த மாற்றங்கள் ஒத்திசைக்க காத்திருக்கின்றன",
            offlineAttention: "{count} சேமித்த மாற்றங்களை சரிபார்க்க வேண்டும்",
            offlineStorageError: "இந்த உலாவியில் ஆஃப்லைன் சேமிப்பு கிடைக்கவில்லை.",
            offlineSaveError: "ஆஃப்லைன் ஒத்திசைவுக்காக இதைச் சேமிக்க முடியவில்லை."
        }
    };

    const storedLanguage = window.sessionStorage.getItem("eurogrip-language");
    const language = messages[storedLanguage] ? storedLanguage : "en";
    document.documentElement.lang = language;

    function applyLanguage(nextLanguage) {
        const selected = messages[nextLanguage] ? nextLanguage : "en";
        window.sessionStorage.setItem("eurogrip-language", selected);
        document.documentElement.lang = selected;
        window.EurogripOfflineMessages = messages[selected];
        document.querySelectorAll("[data-i18n]").forEach((element) => {
            const value = messages[selected][element.dataset.i18n];
            if (value) {
                element.textContent = value;
            }
        });
        window.dispatchEvent(new Event("eurogrip-language-change"));
    }

    document.querySelectorAll("[data-offline-language]").forEach((button) => {
        button.addEventListener("click", (event) => {
            event.preventDefault();
            applyLanguage(button.dataset.offlineLanguage);
        });
    });
    applyLanguage(language);
})();
