package com.example.data

data class BlockMatch(
    val matchedWord: String,
    val category: String // "DOMAIN", "KEYWORD", "APP"
)

object BlocklistData {

    // Common adult / porn domains
    val ADULT_DOMAINS = setOf(
        "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "chaturbate.com",
        "redtube.com", "youporn.com", "eporner.com", "spankbang.com", "tubegalore.com",
        "beeg.com", "brazzers.com", "naughtyamerica.com", "bangbros.com", "stripchat.com",
        "camsoda.com", "livejasmin.com", "hqporner.com", "tnaflix.com", "rule34.xxx",
        "gelbooru.com", "danbooru.donmai.us", "luscious.net", "hentaihaven.xxx",
        "hanime.tv", "heavy-r.com", "motherless.com", "bonga-cams.com", "bongacams.com",
        "onlyfans.com", "fansly.com", "cam4.com", "myfreecams.com", "flirt4free.com",
        "empflix.com", "slutload.com", "daftsex.com", "javfinder.la", "javhd.com",
        "javlibrary.com", "missav.com", "jable.tv", "avgle.com", "fapello.com",
        "coomer.party", "kemono.party", "leakgirls.com", "nhentai.net", "hitomi.la",
        "asmr.one", "erome.com", "porntrex.com", "txxx.com", "upornia.com",
        "pornhat.com", "tube8.com", "xtube.com", "drtuber.com", "4tube.com",
        "thumbzilla.com", "cliphunter.com", "sunporno.com", "porn.com", "sex.com",
        "xxxbunker.com", "gotporn.com", "zbporn.com", "paradisebirds.com", "fapster.xxx"
    )

    // Keywords in English, Bengali, and Romanized forms
    val ADULT_KEYWORDS = setOf(
        // English
        "porn", "xxx", "xvideos", "pornhub", "xnxx", "xhamster", "erotic", "nsfw",
        "brazzers", "hentai", "sex video", "adult video", "camgirl", "chaturbate",
        "onlyfans", "redtube", "youporn", "spankbang", "eporner", "beeg", "tubegalore",
        "hardcore sex", "blowjob", "creampie", "milf", "incest", "tits", "pussy",
        "vagina", "dildo", "masturbat", "orgasm", "gangbang", "threesome",
        "shemale", "bdsm", "fetish", "cumshot", "deepthroat", "handjob", "boob",
        "deep fake porn", "leak tape", "sex scandal", "escort service", "erotic massage",
        "nude pics", "naked girl", "naked woman", "nude photo", "strip club", "softcore",
        
        // Bengali & Romanized Bengali
        "চটি", "চটি গল্প", "যৌন", "যৌন মিলন", "যৌন ভিডিও", "মাগী", "চোদা", "চুদাচুদি",
        "বৌদি সেক্স", "খারাপ ভিডিও", "খোলামেলা ভিডিও", "ল্যাংটা", "উলঙ্গ",
        "choti", "choti golpo", "chuda", "chudachudi", "magi", "boudi sex",
        "boudi chuda", "bangla sex", "kharap video", "langta", "shongom"
    )

    // Known adult or bypass app packages
    val ADULT_OR_BYPASS_APPS = setOf(
        "com.chaturbate.android",
        "com.onlyfans.android",
        "com.tinder",
        "com.bumble.app",
        "org.torproject.torbrowser",
        "com.duckduckgo.mobile.android" // if strict mode prevents bypass browsers
    )

    // Browsers to monitor for URL and page content
    val BROWSER_PACKAGES = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "org.mozilla.fenix",
        "com.sec.android.app.sbrowser",
        "com.sec.android.app.sbrowser.beta",
        "com.microsoft.emmx",
        "com.brave.browser",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.touch",
        "com.ucmobile.intl",
        "com.UCMobile",
        "com.vivaldi.browser",
        "com.kiwibrowser.browser",
        "mark.via.gp",
        "com.duckduckgo.mobile.android"
    )

    // System settings and package management apps where uninstall/force-stop could be triggered
    val SYSTEM_SETTINGS_PACKAGES = setOf(
        "com.android.settings",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller"
    )

    fun checkIsAdultContent(rawText: String, customKeywords: Set<String>): BlockMatch? {
        if (rawText.isBlank()) return null
        val lower = rawText.lowercase().trim()

        // 1. Check custom keywords
        for (custom in customKeywords) {
            val kw = custom.lowercase().trim()
            if (kw.isNotEmpty() && lower.contains(kw)) {
                return BlockMatch(matchedWord = custom, category = "KEYWORD")
            }
        }

        // 2. Check adult domains
        for (domain in ADULT_DOMAINS) {
            if (lower.contains(domain)) {
                return BlockMatch(matchedWord = domain, category = "DOMAIN")
            }
        }

        // 3. Check adult keywords (exact match or word boundary where applicable)
        for (kw in ADULT_KEYWORDS) {
            // Check for short words with boundary check or direct inclusion for phrases
            if (kw.length <= 4) {
                val regex = Regex("\\b${Regex.escape(kw)}\\b", RegexOption.IGNORE_CASE)
                if (regex.containsMatchIn(lower)) {
                    return BlockMatch(matchedWord = kw, category = "KEYWORD")
                }
            } else {
                if (lower.contains(kw)) {
                    return BlockMatch(matchedWord = kw, category = "KEYWORD")
                }
            }
        }

        return null
    }
}
