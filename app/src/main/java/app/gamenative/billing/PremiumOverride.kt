package app.gamenative.billing

object PremiumOverride {
    const val REMOVED = true

    fun member(actual: Boolean): Boolean = REMOVED || actual

    fun showPremiumUi(): Boolean = !REMOVED
}
