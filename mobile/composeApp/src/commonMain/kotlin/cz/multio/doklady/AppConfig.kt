package cz.multio.doklady

/**
 * Pevné nastavení aplikace. Klient nic nezadává – aplikace míří na server účetní kanceláře
 * a podle přihlášeného účtu ukáže jeho klientský portál (jeho firmu).
 */
object AppConfig {
    /** Adresa serveru s klientskými portály (stejná jako PUBLIC_URL na serveru). 2.2: podle varianty aplikace (Doklady / Daňové přiznání). */
    val SERVER_URL: String get() = Flavor.serverUrl

    /** 2.2: varianta „Daňové přiznání“ – samostatná aplikace jen na přiznání (registrace, podklady, platba, výsledek). */
    val TAX_PRODUCT: Boolean get() = Flavor.taxProduct
    val APP_NAME: String get() = Flavor.appName

    /** Odkazy z pozvánek: multiodoklady://activate?code=ABCD-EFGH (stejné jako APP_SCHEME na serveru). */
    val APP_SCHEME: String get() = Flavor.scheme

    /** Číslo sestavení – musí sedět s versionCode v composeApp/build.gradle.kts (portál podle něj nabízí aktualizaci). */
    const val VERSION_CODE = 12
    const val VERSION_NAME = "2.2.0"
}


/** Varianta aplikace – na Androidu z BuildConfig (productFlavors doklady / priznani), na iPhonu zatím Doklady. */
expect object Flavor {
    val serverUrl: String
    val taxProduct: Boolean
    val appName: String
    val scheme: String
}
