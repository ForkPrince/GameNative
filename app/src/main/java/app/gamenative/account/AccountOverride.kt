package app.gamenative.account

object AccountOverride {
    const val REMOVED = true

    fun signedIn(actual: Boolean): Boolean = !REMOVED && actual

    fun showAccountUi(): Boolean = !REMOVED
}
