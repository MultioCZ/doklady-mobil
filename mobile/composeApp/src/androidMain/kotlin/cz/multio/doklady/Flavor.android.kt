package cz.multio.doklady

actual object Flavor {
    actual val serverUrl: String = BuildConfig.SERVER_URL
    actual val taxProduct: Boolean = BuildConfig.TAX_PRODUCT
    actual val appName: String = BuildConfig.APP_TITLE
    actual val scheme: String = BuildConfig.APP_SCHEME
}
