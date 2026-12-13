import { LanguageCode } from '@/types';

export interface TranslationStrings {
  nav: {
    home: string;
    scan: string;
    chat: string;
    recipes: string;
    profile: string;
  };
  home: {
    eyebrow: string;
    title: string;
    greetingMorning: string;
    greetingAfternoon: string;
    greetingEvening: string;
    searchPlaceholder: string;
    bannerEyebrow: string;
    bannerTitle: string;
    bannerSub: string;
    scanFood: string;
    popularRecipes: string;
    seeAll: string;
    featuredRecipe: string;
    recentlyScanned: string;
    noResults: string;
    noResultsSub: string;
  };
  scan: {
    eyebrow: string;
    title: string;
    subtitle: string;
    scanFood: string;
    uploadGallery: string;
    tipTitle: string;
    tipSub: string;
  };
  chat: {
    header: string;
    assistantTag: string;
    assistantTitle: string;
    welcome: string;
    tryAsking: string;
    inputPlaceholder: string;
    newChat: string;
  };
  recipes: {
    eyebrow: string;
    title: string;
    subtitle: string;
    searchPlaceholder: string;
    savedTab: string;
    historyTab: string;
    savedHeader: string;
    manage: string;
    done: string;
    emptySavedTitle: string;
    emptySavedSub: string;
    emptyHistoryTitle: string;
    emptyHistorySub: string;
    clearHistory: string;
    clearHistorySub: string;
  };
  profile: {
    title: string;
    hello: string;
    journey: string;
    myProfile: string;
    editProfile: string;
    editProfileSub: string;
    personalInfo: string;
    cookingExperience: string;
    cookingPreferences: string;
    dietary: string;
    allergies: string;
    language: string;
    defaultServings: string;
    appSettings: string;
    notifications: string;
    appearance: string;
    soundHaptics: string;
    supportInfo: string;
    helpSupport: string;
    about: string;
    howItWorks: string;
    privacy: string;
    aiDisclaimer: string;
    dataStorage: string;
    clearHistory: string;
    resetPrefs: string;
  };
  common: {
    back: string;
    save: string;
    cancel: string;
    continue: string;
    retry: string;
    startCooking: string;
    watchVideo: string;
    saveRecipe: string;
    saved: string;
    remove: string;
    servings: string;
    est: string;
    viewRecipe: string;
  };
  videos: {
    header: string;
    eyebrow: string;
    titleSuffix: string;
    subtitlePrefix: string;
    searchPlaceholder: string;
    searchButton: string;
    loadingEyebrow: string;
    loadingTitle: string;
    loadingSubPrefix: string;
    cancelSearch: string;
    emptyEyebrow: string;
    emptyTitle: string;
    emptySub: string;
    errorEyebrow: string;
    errorTitle: string;
    errorSub: string;
    offlineEyebrow: string;
    offlineTitle: string;
    offlineSub: string;
    configEyebrow: string;
    configTitle: string;
    configSub: string;
    quotaEyebrow: string;
    quotaTitle: string;
    quotaSub: string;
    cachedBannerTitle: string;
    cachedBannerSub: string;
    watchOnYouTube: string;
    searchYouTube: string;
    externalFallbackEyebrow: string;
    externalFallbackTitle: string;
    externalFallbackSub: string;
    findMore: string;
    findMoreSubPrefix: string;
    viewRecipeInstructions: string;
    retry: string;
    launchErrorTitle: string;
    playerHeader: string;
    playerLoading: string;
    playerUnavailableEyebrow: string;
    playerUnavailableTitle: string;
    playerEmbedDisabled: string;
    playerPrivateOrDeleted: string;
    playerAgeRestricted: string;
    playerInvalidId: string;
    playerNetworkError: string;
    playerPlaybackError: string;
  };
  onboarding: {
    splashTagline: string;
    slide1Eyebrow: string;
    slide1Title: string;
    slide1Sub: string;
    slide1Cta: string;
    slide2Eyebrow: string;
    slide2Title: string;
    slide2Sub: string;
    slide2Cta: string;
    slide3Eyebrow: string;
    slide3Title: string;
    slide3Sub: string;
    slide3Cta: string;
    skipIntro: string;
    step1Header: string;
    step1Eyebrow: string;
    step1Title: string;
    step1Sub: string;
    profilePicture: string;
    profilePictureSub: string;
    nicknameLabel: string;
    nicknamePlaceholder: string;
    experienceLabel: string;
    expBeginner: string;
    expBeginnerSub: string;
    expIntermediate: string;
    expIntermediateSub: string;
    expExperienced: string;
    expExperiencedSub: string;
    step2Header: string;
    step2Eyebrow: string;
    step2Title: string;
    step2Sub: string;
    step3Header: string;
    step3Eyebrow: string;
    step3Title: string;
    step3Sub: string;
    allergyCalloutTitle: string;
    allergyCalloutDesc: string;
    finishSetup: string;
    completeEyebrow: string;
    completeTitle: string;
    completeSub: string;
    startExploring: string;
    saveErrorTitle: string;
    saveErrorDesc: string;
    galleryDeniedTitle: string;
    galleryDeniedDesc: string;
    openSettings: string;
    notNow: string;
  };
}

const en: TranslationStrings = {
  nav: {
    home: 'Home',
    scan: 'Scan',
    chat: 'AI Chat',
    recipes: 'My Recipes',
    profile: 'Profile',
  },
  home: {
    eyebrow: 'YOUR DAILY KITCHEN',
    title: "What's cooking today?",
    greetingMorning: 'Good morning',
    greetingAfternoon: 'Good afternoon',
    greetingEvening: 'Good evening',
    searchPlaceholder: 'Search recipes, dishes, or ingredients…',
    bannerEyebrow: 'PHOTO → RECIPE',
    bannerTitle: 'Have a food photo?',
    bannerSub: "Discover what's on your plate and learn how to cook it.",
    scanFood: 'Scan Food',
    popularRecipes: 'Popular recipes',
    seeAll: 'See all',
    featuredRecipe: 'Featured recipe',
    recentlyScanned: 'Recently scanned',
    noResults: 'No matching recipes found',
    noResultsSub: 'Try another dish name, ingredient, or reset the category filter.',
  },
  scan: {
    eyebrow: 'AI FOOD RECOGNITION',
    title: 'Scan your food',
    subtitle: "Take or upload a photo. I'll suggest what it might be.",
    scanFood: 'Scan Food',
    uploadGallery: 'Upload from Gallery',
    tipTitle: 'For the best match',
    tipSub: 'Frame one dish, use good light, and keep the food in focus.',
  },
  chat: {
    header: 'AI Cooking Assistant',
    assistantTag: 'Recipic AI',
    assistantTitle: 'Your friendly kitchen companion.',
    welcome:
      "Hi! I'm your Recipic cooking assistant. I can help you discover recipes, understand ingredients, learn cooking techniques, and make delicious meals with what you have. What would you like to cook today?",
    tryAsking: 'Try asking',
    inputPlaceholder: 'Ask me anything about cooking…',
    newChat: 'New Conversation',
  },
  recipes: {
    eyebrow: 'YOUR COLLECTION',
    title: 'My Recipes',
    subtitle: 'Your favorite dishes, ready whenever you are.',
    searchPlaceholder: 'Search saved recipes',
    savedTab: 'Saved Recipes',
    historyTab: 'Scan History',
    savedHeader: 'Saved recipes',
    manage: 'Manage',
    done: 'Done',
    emptySavedTitle: 'Your recipe collection is waiting!',
    emptySavedSub: 'Save recipes you love and find them here whenever you need them.',
    emptyHistoryTitle: 'No scan history yet',
    emptyHistorySub: 'Dishes you scan with Recipic will appear here automatically.',
    clearHistory: 'Clear Scan History',
    clearHistorySub: 'Review before clearing',
  },
  profile: {
    title: 'Profile',
    hello: 'Hello',
    journey: 'Your cooking journey starts here.',
    myProfile: 'My Profile',
    editProfile: 'Edit Profile',
    editProfileSub: 'Nickname and profile photo',
    personalInfo: 'Personal Information',
    cookingExperience: 'Cooking Experience',
    cookingPreferences: 'Cooking Preferences',
    dietary: 'Dietary Preferences',
    allergies: 'Allergies and Food Restrictions',
    language: 'Preferred Language',
    defaultServings: 'Default Servings',
    appSettings: 'App Settings',
    notifications: 'Notifications',
    appearance: 'Appearance',
    soundHaptics: 'Sound and Haptics',
    supportInfo: 'Support and Information',
    helpSupport: 'Help and Support',
    about: 'About Recipic',
    howItWorks: 'How Recipic Works',
    privacy: 'Privacy Policy',
    aiDisclaimer: 'AI Disclaimer',
    dataStorage: 'Data and Storage',
    clearHistory: 'Clear Scan History',
    resetPrefs: 'Reset App Preferences',
  },
  common: {
    back: 'Back',
    save: 'Save Changes',
    cancel: 'Cancel',
    continue: 'Continue',
    retry: 'Try Again',
    startCooking: 'Start Cooking',
    watchVideo: 'Watch Video',
    saveRecipe: 'Save Recipe',
    saved: 'Saved',
    remove: 'Remove',
    servings: 'servings',
    est: 'est.',
    viewRecipe: 'View Recipe',
  },
  videos: {
    header: 'Cooking Videos',
    eyebrow: 'YOUTUBE RECOMMENDATIONS',
    titleSuffix: 'Videos',
    subtitlePrefix: 'Beginner-friendly cooking tutorials for',
    searchPlaceholder: 'Search cooking videos or dishes…',
    searchButton: 'Search',
    loadingEyebrow: 'LOADING VIDEOS',
    loadingTitle: 'Finding cooking tutorials...',
    loadingSubPrefix: 'Searching YouTube demonstrations for',
    cancelSearch: 'Cancel Search',
    emptyEyebrow: 'NO VIDEOS FOUND',
    emptyTitle: 'No cooking videos found right now.',
    emptySub: 'You can still follow the recipe instructions or try searching YouTube directly.',
    errorEyebrow: 'VIDEO SEARCH ERROR',
    errorTitle: "Couldn't load cooking videos.",
    errorSub: 'Check your connection and try the video search again.',
    offlineEyebrow: 'NETWORK STATUS',
    offlineTitle: "You're offline",
    offlineSub: 'Connect to the internet and tap Retry to search YouTube tutorials.',
    configEyebrow: 'YOUTUBE SETUP REQUIRED',
    configTitle: 'In-app YouTube search is not configured yet.',
    configSub:
      'Live video cards require YouTube API setup on the server. You can still search YouTube directly below.',
    quotaEyebrow: 'SEARCH LIMIT REACHED',
    quotaTitle: 'YouTube search is temporarily busy.',
    quotaSub: 'Daily search quota was reached. You can still open YouTube directly below.',
    cachedBannerTitle: 'Showing previously loaded results (offline)',
    cachedBannerSub: 'Connect to the internet and tap Retry to refresh.',
    watchOnYouTube: 'Watch on YouTube',
    searchYouTube: 'Search YouTube',
    externalFallbackEyebrow: 'EXTERNAL YOUTUBE SEARCH',
    externalFallbackTitle: 'Open search results in YouTube',
    externalFallbackSub:
      'Opens YouTube externally for this dish. No in-app API results were loaded.',
    findMore: 'Find More Cooking Videos',
    findMoreSubPrefix: 'Open YouTube search for',
    viewRecipeInstructions: 'View Recipe Instructions',
    retry: 'Retry',
    launchErrorTitle: 'Could not open YouTube',
    playerHeader: 'Cooking Video',
    playerLoading: 'Loading YouTube player...',
    playerUnavailableEyebrow: 'IN-APP PLAYBACK UNAVAILABLE',
    playerUnavailableTitle: "This video can't play inside Recipic.",
    playerEmbedDisabled:
      'The video creator disabled embedded playback. You can still open the original video using Watch on YouTube below.',
    playerPrivateOrDeleted:
      'This video is private, deleted, or no longer available for embedded playback.',
    playerAgeRestricted:
      'This video is age-restricted and cannot be played in the embedded player. Use Watch on YouTube below to view it directly.',
    playerInvalidId: 'This video link is invalid or incomplete.',
    playerNetworkError:
      'Could not load the embedded YouTube player. Check your connection or open it using Watch on YouTube below.',
    playerPlaybackError:
      'The embedded YouTube player encountered a playback error. You can still open the video using Watch on YouTube below.',
  },
  onboarding: {
    splashTagline: 'Discover food. Learn to cook.',
    slide1Eyebrow: 'GET STARTED  /  01',
    slide1Title: "Discover What's on Your Plate",
    slide1Sub:
      'Take a photo of any dish and let Recipic help you identify it and discover how to make it.',
    slide1Cta: 'Get Started',
    slide2Eyebrow: 'GET STARTED  /  02',
    slide2Title: 'Learn Recipes Step by Step',
    slide2Sub:
      'Get ingredients, simple cooking instructions, and helpful tips designed for beginners.',
    slide2Cta: 'Continue',
    slide3Eyebrow: 'GET STARTED  /  03',
    slide3Title: 'Your Friendly Kitchen Companion',
    slide3Sub:
      'Ask questions, explore ingredients, and get cooking suggestions whenever you need help.',
    slide3Cta: 'Set Up My Profile',
    skipIntro: 'Skip Introduction',
    step1Header: 'Profile setup',
    step1Eyebrow: 'SETUP  /  01 OF 03',
    step1Title: 'Tell us about yourself',
    step1Sub: 'A few details help tailor your cooking experience.',
    profilePicture: 'Profile picture',
    profilePictureSub: 'Optional · Add a photo later',
    nicknameLabel: 'Nickname',
    nicknamePlaceholder: 'Enter your nickname',
    experienceLabel: 'Cooking experience',
    expBeginner: 'Beginner',
    expBeginnerSub: 'Help me learn the basics',
    expIntermediate: 'Intermediate',
    expIntermediateSub: 'I know my way around a kitchen',
    expExperienced: 'Experienced',
    expExperiencedSub: 'I cook often and confidently',
    step2Header: 'Preferences',
    step2Eyebrow: 'SETUP  /  02 OF 03',
    step2Title: 'How do you like to eat?',
    step2Sub: 'Choose as many preferences as you like. You can change them later.',
    step3Header: 'Food restrictions',
    step3Eyebrow: 'SETUP  /  03 OF 03',
    step3Title: 'Allergies & restrictions',
    step3Sub: "Choose ingredients you'd like to avoid so Recipic can personalize suggestions.",
    allergyCalloutTitle: 'Verify allergens yourself',
    allergyCalloutDesc:
      'AI can miss allergens. Always check labels, cross-contact risks, and ingredient lists before cooking.',
    finishSetup: 'Finish Setup',
    completeEyebrow: 'SETUP COMPLETE',
    completeTitle: "You're Ready to Cook!",
    completeSub: "Let's discover something delicious today.",
    startExploring: 'Start Exploring',
    saveErrorTitle: 'Could not save your preferences',
    saveErrorDesc: 'Please tap Finish Setup again to save your cooking profile.',
    galleryDeniedTitle: 'Photo access needed',
    galleryDeniedDesc:
      'Allow photo access in Android settings to choose a profile picture, or continue without one.',
    openSettings: 'Open Settings',
    notNow: 'Not Now',
  },
};

const tl: TranslationStrings = {
  nav: {
    home: 'Home',
    scan: 'I-scan',
    chat: 'AI Chat',
    recipes: 'Mga Resipi',
    profile: 'Profile',
  },
  home: {
    eyebrow: 'ARAW-ARAW NA KUSINA',
    title: 'Anong lulutuin ngayon?',
    greetingMorning: 'Magandang umaga',
    greetingAfternoon: 'Magandang hapon',
    greetingEvening: 'Magandang gabi',
    searchPlaceholder: 'Maghanap ng resipi, ulam, o sangkap…',
    bannerEyebrow: 'LARAWAN → RESIPI',
    bannerTitle: 'May larawan ng pagkain?',
    bannerSub: 'Alamin kung anong ulam ito at matutong lutuin ito.',
    scanFood: 'I-scan ang Pagkain',
    popularRecipes: 'Mga sikat na resipi',
    seeAll: 'Tingnan lahat',
    featuredRecipe: 'Tampok na resipi',
    recentlyScanned: 'Kamakailang na-scan',
    noResults: 'Walang nahanap na resipi',
    noResultsSub: 'Subukan ang ibang pangalan ng ulam o sangkap.',
  },
  scan: {
    eyebrow: 'AI FOOD RECOGNITION',
    title: 'I-scan ang pagkain',
    subtitle: 'Kumuha o mag-upload ng larawan para matukoy ang ulam.',
    scanFood: 'I-scan ang Pagkain',
    uploadGallery: 'Pumili sa Gallery',
    tipTitle: 'Para sa mas malinaw na resulta',
    tipSub: 'Isang ulam lang sa frame, maliwanag ang ilaw, at malinaw ang kuha.',
  },
  chat: {
    header: 'AI Cooking Assistant',
    assistantTag: 'Recipic AI',
    assistantTitle: 'Ang iyong kasama sa kusina.',
    welcome:
      'Kumusta! Ako ang iyong Recipic cooking assistant. Matutulungan kita sa mga resipi, sangkap, at paraan ng pagluluto. Ano ang gusto mong lutuin ngayon?',
    tryAsking: 'Subukang itanong',
    inputPlaceholder: 'Magtanong kahit ano tungkol sa pagluluto…',
    newChat: 'Bagong Usapan',
  },
  recipes: {
    eyebrow: 'IYONG KOLEKSYON',
    title: 'Mga Resipi Ko',
    subtitle: 'Mga paboritong ulam, handa anumang oras.',
    searchPlaceholder: 'Maghanap sa naka-save na resipi',
    savedTab: 'Naka-save',
    historyTab: 'Kasaysayan ng Scan',
    savedHeader: 'Naka-save na resipi',
    manage: 'Pamahalaan',
    done: 'Tapos',
    emptySavedTitle: 'Wala pang naka-save na resipi',
    emptySavedSub: 'Pindutin ang Save Recipe sa kahit anong ulam para i-save ito.',
    emptyHistoryTitle: 'Wala pang scan history',
    emptyHistorySub: 'Lilitaw dito ang mga pagkaing na-scan mo gamit ang Recipic.',
    clearHistory: 'Burahin ang Scan History',
    clearHistorySub: 'Suriin bago burahin',
  },
  profile: {
    title: 'Profile',
    hello: 'Kumusta',
    journey: 'Dito nagsisimula ang iyong pagluluto.',
    myProfile: 'Aking Profile',
    editProfile: 'I-edit ang Profile',
    editProfileSub: 'Palayaw at larawan sa profile',
    personalInfo: 'Personal na Impormasyon',
    cookingExperience: 'Karanasan sa Pagluluto',
    cookingPreferences: 'Mga Kagustuhan sa Pagluluto',
    dietary: 'Mga Kagustuhan sa Diyeta',
    allergies: 'Allergy at Bawal na Pagkain',
    language: 'Wika',
    defaultServings: 'Karaniwang Bilang ng Serving',
    appSettings: 'Mga Setting ng App',
    notifications: 'Mga Abiso',
    appearance: 'Hitsura at Tema',
    soundHaptics: 'Tunog at Haptics',
    supportInfo: 'Tulong at Impormasyon',
    helpSupport: 'Tulong at Suporta',
    about: 'Tungkol sa Recipic',
    howItWorks: 'Paano Gumagana ang Recipic',
    privacy: 'Patakaran sa Privacy',
    aiDisclaimer: 'Paalala tungkol sa AI',
    dataStorage: 'Data at Storage',
    clearHistory: 'Burahin ang Scan History',
    resetPrefs: 'I-reset ang mga Kagustuhan',
  },
  common: {
    back: 'Bumalik',
    save: 'I-save ang Pagbabago',
    cancel: 'Kanselahin',
    continue: 'Magpatuloy',
    retry: 'Subukan Muli',
    startCooking: 'Simulan ang Pagluluto',
    watchVideo: 'Manood ng Video',
    saveRecipe: 'I-save ang Resipi',
    saved: 'Naka-save',
    remove: 'Alisin',
    servings: 'servings',
    est: 'tantiya',
    viewRecipe: 'Tingnan ang Resipi',
  },
  videos: {
    header: 'Mga Video sa Pagluluto',
    eyebrow: 'MGA REKOMENDASYON SA YOUTUBE',
    titleSuffix: 'Mga Video',
    subtitlePrefix: 'Mga gabay sa pagluluto para sa',
    searchPlaceholder: 'Maghanap ng cooking video o ulam…',
    searchButton: 'Hanapin',
    loadingEyebrow: 'NAGHAHANAP NG VIDEO',
    loadingTitle: 'Naghahanap ng mga cooking tutorial...',
    loadingSubPrefix: 'Naghahanap sa YouTube para sa',
    cancelSearch: 'Kanselahin ang Paghahanap',
    emptyEyebrow: 'WALANG NAHANAP NA VIDEO',
    emptyTitle: 'Walang nahanap na cooking video ngayon.',
    emptySub: 'Maaari mong sundan ang resipi o direktang maghanap sa YouTube.',
    errorEyebrow: 'ERROR SA PAGHAHANAP',
    errorTitle: 'Hindi ma-load ang mga cooking video.',
    errorSub: 'Suriin ang iyong koneksyon at subukang maghanap muli.',
    offlineEyebrow: 'KATAYUAN NG NETWORK',
    offlineTitle: 'Offline ka ngayon',
    offlineSub: 'Kumonekta sa internet at pindutin ang Subukan Muli para maghanap sa YouTube.',
    configEyebrow: 'KAILANGAN NG YOUTUBE SETUP',
    configTitle: 'Hindi pa naka-configure ang in-app YouTube search.',
    configSub:
      'Kailangan ng YouTube API setup sa server para sa live video cards. Maaari kang maghanap nang direkta sa YouTube sa ibaba.',
    quotaEyebrow: 'NAABOT ANG LIMITASYON',
    quotaTitle: 'Pansamantalang abala ang YouTube search.',
    quotaSub: 'Naabot ang pang-araw-araw na quota. Maaari mong buksan nang direkta ang YouTube sa ibaba.',
    cachedBannerTitle: 'Ipinapakita ang naunang na-load na resulta (offline)',
    cachedBannerSub: 'Kumonekta sa internet at pindutin ang Subukan Muli para i-refresh.',
    watchOnYouTube: 'Panoorin sa YouTube',
    searchYouTube: 'Maghanap sa YouTube',
    externalFallbackEyebrow: 'DIREKTANG PAGHAHANAP SA YOUTUBE',
    externalFallbackTitle: 'Buksan ang resulta sa YouTube',
    externalFallbackSub:
      'Bubuksan ang YouTube app o browser para sa ulam na ito. Walang na-load na in-app API result.',
    findMore: 'Maghanap ng Higit Pang Video',
    findMoreSubPrefix: 'Buksan ang YouTube search para sa',
    viewRecipeInstructions: 'Tingnan ang mga Hakbang sa Resipi',
    retry: 'Subukan Muli',
    launchErrorTitle: 'Hindi mabuksan ang YouTube',
    playerHeader: 'Cooking Video',
    playerLoading: 'Nilo-load ang YouTube player...',
    playerUnavailableEyebrow: 'HINDI MAGAMIT ANG IN-APP PLAYER',
    playerUnavailableTitle: 'Hindi ma-play ang video na ito sa loob ng Recipic.',
    playerEmbedDisabled:
      'Naka-disable ang embedded playback ng creator. Maaari mo pa rin itong buksan gamit ang Panoorin sa YouTube sa ibaba.',
    playerPrivateOrDeleted:
      'Ang video na ito ay pribado, nabura na, o hindi na available sa embedded player.',
    playerAgeRestricted:
      'May age restriction ang video na ito at hindi ma-play sa embedded player. Gamitin ang Panoorin sa YouTube sa ibaba.',
    playerInvalidId: 'Hindi wasto o kulang ang link ng video na ito.',
    playerNetworkError:
      'Hindi ma-load ang embedded YouTube player. Suriin ang koneksyon o buksan ito sa Panoorin sa YouTube sa ibaba.',
    playerPlaybackError:
      'Nagkaroon ng error sa pag-play ng video. Maaari mo pa rin itong buksan sa Panoorin sa YouTube sa ibaba.',
  },
  onboarding: {
    splashTagline: 'Tuklasin ang pagkain. Matutong magluto.',
    slide1Eyebrow: 'MAGSIMULA  /  01',
    slide1Title: 'Alamin ang Nasa Plato Mo',
    slide1Sub:
      'Kumuha ng larawan ng kahit anong ulam at tutulungan ka ng Recipic na tukuyin at lutuin ito.',
    slide1Cta: 'Magsimula',
    slide2Eyebrow: 'MAGSIMULA  /  02',
    slide2Title: 'Matutong Magluto nang Sunod-sunod',
    slide2Sub:
      'Makakuha ng kumpletong sangkap, malinaw na hakbang, at tip na angkop sa baguhan.',
    slide2Cta: 'Magpatuloy',
    slide3Eyebrow: 'MAGSIMULA  /  03',
    slide3Title: 'Ang Iyong Kasama sa Kusina',
    slide3Sub:
      'Magtanong tungkol sa sangkap, kapalit sa kusina, at mga mungkahi sa pagluluto anumang oras.',
    slide3Cta: 'I-set Up ang Profile Ko',
    skipIntro: 'Laktawan ang Panimula',
    step1Header: 'Pag-set up ng profile',
    step1Eyebrow: 'SETUP  /  01 NG 03',
    step1Title: 'Magpakilala sa amin',
    step1Sub: 'Makakatulong ito upang maangkop ang iyong karanasan sa pagluluto.',
    profilePicture: 'Larawan sa profile',
    profilePictureSub: 'Opsyonal · Puwedeng magdagdag mamaya',
    nicknameLabel: 'Palayaw',
    nicknamePlaceholder: 'Ilagay ang iyong palayaw',
    experienceLabel: 'Karanasan sa pagluluto',
    expBeginner: 'Baguhan',
    expBeginnerSub: 'Tulungan akong matuto ng mga pangunahing hakbang',
    expIntermediate: 'Katamtaman',
    expIntermediateSub: 'Sanay na akong gumalaw sa kusina',
    expExperienced: 'Sanay na',
    expExperiencedSub: 'Madalas at kumpiyansa akong magluto',
    step2Header: 'Mga Kagustuhan',
    step2Eyebrow: 'SETUP  /  02 NG 03',
    step2Title: 'Ano ang gusto mong kainin?',
    step2Sub: 'Pumili ng lahat ng naaangkop. Puwede mo itong baguhin anumang oras.',
    step3Header: 'Mga bawal na pagkain',
    step3Eyebrow: 'SETUP  /  03 NG 03',
    step3Title: 'Allergy at bawal na pagkain',
    step3Sub: 'Piliin ang mga sangkap na gusto mong iwasan para maangkop ng Recipic ang mungkahi.',
    allergyCalloutTitle: 'Suriin mismo ang mga allergen',
    allergyCalloutDesc:
      'Maaaring may makaligtaang allergen ang AI. Laging basahin ang label ng sangkap at mag-ingat sa cross-contact bago magluto.',
    finishSetup: 'Tapusin ang Setup',
    completeEyebrow: 'TAPOS NA ANG SETUP',
    completeTitle: 'Handa Ka Nang Magluto!',
    completeSub: 'Tuklasin natin ang masarap na lulutuin ngayon.',
    startExploring: 'Simulan ang Paggalugad',
    saveErrorTitle: 'Hindi na-save ang iyong mga kagustuhan',
    saveErrorDesc: 'Pindutin muli ang Tapusin ang Setup upang i-save ang iyong profile.',
    galleryDeniedTitle: 'Kailangan ng pahintulot sa larawan',
    galleryDeniedDesc:
      'Payagan ang access sa larawan sa settings ng Android o magpatuloy nang walang larawan.',
    openSettings: 'Buksan ang Settings',
    notNow: 'Hindi Ngayon',
  },
};

const ceb: TranslationStrings = {
  nav: {
    home: 'Home',
    scan: 'I-scan',
    chat: 'AI Chat',
    recipes: 'Mga Resipi',
    profile: 'Profile',
  },
  home: {
    eyebrow: 'IMONG ADLAW-ADLAW NGA KUSINA',
    title: 'Unsay lutuon karon?',
    greetingMorning: 'Maayong buntag',
    greetingAfternoon: 'Maayong hapon',
    greetingEvening: 'Maayong gabii',
    searchPlaceholder: 'Pangita og resipi, sud-an, o sagol…',
    bannerEyebrow: 'LITRATO → RESIPI',
    bannerTitle: 'Naa kay litrato sa pagkaon?',
    bannerSub: 'Hibal-i unsang sud-ana ug kat-oni unsaon pagluto.',
    scanFood: 'I-scan ang Pagkaon',
    popularRecipes: 'Mga sikat nga resipi',
    seeAll: 'Tan-awa tanan',
    featuredRecipe: 'Piniling resipi',
    recentlyScanned: 'Bag-ohay lang gi-scan',
    noResults: 'Walay nakit-an nga resipi',
    noResultsSub: 'Sulayi ang laing ngalan sa sud-an o sagol.',
  },
  scan: {
    eyebrow: 'AI FOOD RECOGNITION',
    title: 'I-scan ang pagkaon',
    subtitle: 'Pagkuha o pag-upload og litrato aron mailhan ang sud-an.',
    scanFood: 'I-scan ang Pagkaon',
    uploadGallery: 'Pili sa Gallery',
    tipTitle: 'Alang sa mas klaro nga resulta',
    tipSub: 'Usa lang ka sud-an sa frame, hayag ang suga, ug klaro ang kuha.',
  },
  chat: {
    header: 'AI Cooking Assistant',
    assistantTag: 'Recipic AI',
    assistantTitle: 'Imong higala sa kusina.',
    welcome:
      'Kumusta! Ako ang imong Recipic cooking assistant. Makatabang ko sa mga resipi, sagol, ug pamaagi sa pagluto. Unsay gusto nimong lutoon karon?',
    tryAsking: 'Sulayi pagpangutana',
    inputPlaceholder: 'Pangutana bisan unsa bahin sa pagluto…',
    newChat: 'Bag-ong Panaghisgot',
  },
  recipes: {
    eyebrow: 'IMONG KOLEKSYON',
    title: 'Akong mga Resipi',
    subtitle: 'Imong paboritong sud-an, andam bisan kanus-a.',
    searchPlaceholder: 'Pangita sa gi-save nga resipi',
    savedTab: 'Gi-save nga Resipi',
    historyTab: 'Kasaysayan sa Scan',
    savedHeader: 'Gi-save nga resipi',
    manage: 'Dumala',
    done: 'Human',
    emptySavedTitle: 'Wala pay gi-save nga resipi',
    emptySavedSub: 'Pindota ang Save Recipe sa bisan unsang sud-an aron ma-save kini.',
    emptyHistoryTitle: 'Wala pay scan history',
    emptyHistorySub: 'Makita dinhi ang mga pagkaon nga imong gi-scan sa Recipic.',
    clearHistory: 'Papasa ang Scan History',
    clearHistorySub: 'Susiha una papason',
  },
  profile: {
    title: 'Profile',
    hello: 'Kumusta',
    journey: 'Dinhi magsugod ang imong pagluto.',
    myProfile: 'Akong Profile',
    editProfile: 'I-edit ang Profile',
    editProfileSub: 'Angga ug litrato sa profile',
    personalInfo: 'Personal nga Impormasyon',
    cookingExperience: 'Kasinatian sa Pagluto',
    cookingPreferences: 'Mga Gusto sa Pagluto',
    dietary: 'Mga Gusto sa Diyeta',
    allergies: 'Allergy ug Gidili nga Pagkaon',
    language: 'Pinulongan',
    defaultServings: 'Kasagarang Kadaghanon sa Serving',
    appSettings: 'Mga Setting sa App',
    notifications: 'Mga Pahibalo',
    appearance: 'Hitsura ug Tema',
    soundHaptics: 'Tingog ug Haptics',
    supportInfo: 'Tabang ug Impormasyon',
    helpSupport: 'Tabang ug Suporta',
    about: 'Mahitungod sa Recipic',
    howItWorks: 'Giunsa Paglihok ang Recipic',
    privacy: 'Polisiya sa Privacy',
    aiDisclaimer: 'Pahinumdom bahin sa AI',
    dataStorage: 'Data ug Storage',
    clearHistory: 'Papasa ang Scan History',
    resetPrefs: 'I-reset ang mga Gusto',
  },
  common: {
    back: 'Balik',
    save: 'I-save ang Kausaban',
    cancel: 'Kanselahon',
    continue: 'Padayon',
    retry: 'Sulayi Pag-usab',
    startCooking: 'Sugdi ang Pagluto',
    watchVideo: 'Tan-aw og Video',
    saveRecipe: 'I-save ang Resipi',
    saved: 'Gi-save',
    remove: 'Tangtangon',
    servings: 'servings',
    est: 'bana-bana',
    viewRecipe: 'Tan-awa ang Resipi',
  },
  videos: {
    header: 'Mga Video sa Pagluto',
    eyebrow: 'MGA REKOMENDASYON SA YOUTUBE',
    titleSuffix: 'Mga Video',
    subtitlePrefix: 'Mga giya sa pagluto alang sa',
    searchPlaceholder: 'Pangita og cooking video o sud-an…',
    searchButton: 'Pangita',
    loadingEyebrow: 'NAGPANGITA OG VIDEO',
    loadingTitle: 'Nagpangita og mga cooking tutorial...',
    loadingSubPrefix: 'Nagpangita sa YouTube alang sa',
    cancelSearch: 'Kanselahon ang Pagpangita',
    emptyEyebrow: 'WALAY NAKIT-AN NGA VIDEO',
    emptyTitle: 'Walay nakit-an nga cooking video karon.',
    emptySub: 'Mahimo nimong sundon ang resipi o direktang mangita sa YouTube.',
    errorEyebrow: 'SAYOP SA PAGPANGITA',
    errorTitle: 'Dili ma-load ang mga cooking video.',
    errorSub: 'Susiha ang imong koneksyon ug sulayi pagpangita pag-usab.',
    offlineEyebrow: 'KAHIMTANG SA NETWORK',
    offlineTitle: 'Offline ka karon',
    offlineSub: 'Konektar sa internet ug pindota ang Sulayi Pag-usab aron makapangita sa YouTube.',
    configEyebrow: 'KINAHANGLAN OG YOUTUBE SETUP',
    configTitle: 'Wala pa ma-configure ang in-app YouTube search.',
    configSub:
      'Kinahanglan og YouTube API setup sa server alang sa live video cards. Mahimo gihapon kang mangita direkta sa YouTube sa ubos.',
    quotaEyebrow: 'NAABOT ANG LIMITASYON',
    quotaTitle: 'Busy karon ang YouTube search.',
    quotaSub: 'Naabot ang inadlaw nga quota. Mahimo nimong ablihan direkta ang YouTube sa ubos.',
    cachedBannerTitle: 'Nagpakita sa naunang na-load nga resulta (offline)',
    cachedBannerSub: 'Konektar sa internet ug pindota ang Sulayi Pag-usab aron ma-refresh.',
    watchOnYouTube: 'Tan-awa sa YouTube',
    searchYouTube: 'Pangita sa YouTube',
    externalFallbackEyebrow: 'DIREKTA NGA PAGPANGITA SA YOUTUBE',
    externalFallbackTitle: 'Ablihi ang resulta sa YouTube',
    externalFallbackSub:
      'Moabli sa YouTube app o browser alang niining sud-ana. Walay na-load nga in-app API result.',
    findMore: 'Pangita og Dugang nga Video',
    findMoreSubPrefix: 'Ablihi ang YouTube search alang sa',
    viewRecipeInstructions: 'Tan-awa ang mga Lakang sa Resipi',
    retry: 'Sulayi Pag-usab',
    launchErrorTitle: 'Dili maablihan ang YouTube',
    playerHeader: 'Cooking Video',
    playerLoading: 'Nag-load sa YouTube player...',
    playerUnavailableEyebrow: 'DILI MAGAMIT ANG IN-APP PLAYER',
    playerUnavailableTitle: 'Dili ma-play kini nga video sulod sa Recipic.',
    playerEmbedDisabled:
      'Gi-disable sa creator ang embedded playback. Mahimo gihapon nimo kini ablihan gamit ang Tan-awa sa YouTube sa ubos.',
    playerPrivateOrDeleted:
      'Pribado, napapas na, o wala na magamit kini nga video sa embedded player.',
    playerAgeRestricted:
      'Adunay age restriction kini nga video ug dili ma-play sa embedded player. Gamita ang Tan-awa sa YouTube sa ubos.',
    playerInvalidId: 'Dili sakto o kulang ang video link.',
    playerNetworkError:
      'Dili ma-load ang embedded YouTube player. Susiha ang imong koneksyon o ablihi kini sa Tan-awa sa YouTube sa ubos.',
    playerPlaybackError:
      'Adunay sayop sa pag-play sa video. Mahimo gihapon nimo kini ablihan sa Tan-awa sa YouTube sa ubos.',
  },
  onboarding: {
    splashTagline: 'Diskobreha ang pagkaon. Kat-oni ang pagluto.',
    slide1Eyebrow: 'SUGDI  /  01',
    slide1Title: 'Hibal-i ang Naa sa Imong Plato',
    slide1Sub:
      'Pagkuha og litrato sa bisan unsang sud-an ug tabangan ka sa Recipic nga mailhan ug maluto kini.',
    slide1Cta: 'Sugdi Karon',
    slide2Eyebrow: 'SUGDI  /  02',
    slide2Title: 'Kat-oni ang Resipi Lakang-lakang',
    slide2Sub:
      'Makakuha og klarong sagol, sayon nga pamaagi sa pagluto, ug mga tip alang sa bag-o pa.',
    slide2Cta: 'Padayon',
    slide3Eyebrow: 'SUGDI  /  03',
    slide3Title: 'Imong Higala sa Kusina',
    slide3Sub:
      'Pangutana bahin sa mga sagol, puli sa kusina, ug sugyot sa pagluto bisan kanus-a.',
    slide3Cta: 'I-set Up ang Akong Profile',
    skipIntro: 'Laktawi ang Pasiuna',
    step1Header: 'Pag-set up sa profile',
    step1Eyebrow: 'SETUP  /  01 SA 03',
    step1Title: 'Isulti kanamo ang bahin nimo',
    step1Sub: 'Makatabang kini aron mohaom ang imong kasinatian sa pagluto.',
    profilePicture: 'Litrato sa profile',
    profilePictureSub: 'Opsyonal · Mahimo rang magdugang unya',
    nicknameLabel: 'Angga',
    nicknamePlaceholder: 'Isulat ang imong angga',
    experienceLabel: 'Kasinatian sa pagluto',
    expBeginner: 'Bag-o pa',
    expBeginnerSub: 'Tabangi ko nga makakat-on sa sinugdanan',
    expIntermediate: 'Kasarangan',
    expIntermediateSub: 'Anad na ko gamay sa kusina',
    expExperienced: 'Anad na kaayo',
    expExperiencedSub: 'Kanunay ug masaligon ko nga magluto',
    step2Header: 'Mga Gusto',
    step2Eyebrow: 'SETUP  /  02 SA 03',
    step2Title: 'Unsay imong ganahan kaonon?',
    step2Sub: 'Pilia tanan nga mohaom nimo. Mahimo nimo kining usbon bisan kanus-a.',
    step3Header: 'Mga gidili nga pagkaon',
    step3Eyebrow: 'SETUP  /  03 SA 03',
    step3Title: 'Allergy ug gidili nga pagkaon',
    step3Sub: 'Pilia ang mga sagol nga gusto nimong likayan aron mahaom ang mga sugyot sa Recipic.',
    allergyCalloutTitle: 'Susiha mismo ang mga allergen',
    allergyCalloutDesc:
      'Mahimong masaypan o makaligtaan sa AI ang mga allergen. Basaha kanunay ang label ug likayi ang cross-contact una magluto.',
    finishSetup: 'Humanon ang Setup',
    completeEyebrow: 'HUMAN NA ANG SETUP',
    completeTitle: 'Andam Ka Nang Magluto!',
    completeSub: 'Magdiskobre kita og lamian nga lutuon karon.',
    startExploring: 'Sugdi ang Pagsuhid',
    saveErrorTitle: 'Wala ma-save ang imong mga gusto',
    saveErrorDesc: 'Pindota pag-usab ang Humanon ang Setup aron ma-save ang imong profile.',
    galleryDeniedTitle: 'Kinahanglan og pagtugot sa litrato',
    galleryDeniedDesc:
      'Tugoti ang access sa litrato sa Android settings aron makapili og litrato, o padayon nga walay litrato.',
    openSettings: 'Ablihi ang Settings',
    notNow: 'Dili Karon',
  },
};

export const Translations: Record<LanguageCode, TranslationStrings> = {
  en,
  tl,
  ceb,
};

export const LANGUAGE_LABELS: Record<LanguageCode, string> = {
  en: 'English',
  tl: 'Filipino / Tagalog',
  ceb: 'Cebuano / Bisaya',
};
