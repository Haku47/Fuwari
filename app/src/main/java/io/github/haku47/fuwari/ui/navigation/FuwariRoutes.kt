package io.github.haku47.fuwari.ui.navigation

object FuwariRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val AUTH = "auth"
    const val PATH = "tab_path"
    const val AKSARA = "tab_aksara"
    const val PRACTICE = "tab_practice"
    const val LEADERBOARD = "tab_leaderboard"
    const val PROFILE = "tab_profile"
    const val ABOUT = "about"
    const val LICENSES = "licenses"
    const val CUSTOM_DECKS = "custom_decks"
    const val JFT_SSW = "jft_ssw"
    const val STORIES = "stories"
    const val BUNPOU = "bunpou"
    const val MINI_MOSHI = "mini_moshi"
    const val DICTIONARY = "dictionary"
    const val CONJUGATION = "conjugation"
    const val KEIGO_LAB = "keigo_lab"
    const val COURSE_CATALOG = "course_catalog"
    const val DOJO_SHOP = "dojo_shop"
    const val LESSON = "lesson/{lessonId}?refill={refill}"

    fun lesson(lessonId: String, isRefill: Boolean = false): String =
        "lesson/$lessonId?refill=$isRefill"
}
