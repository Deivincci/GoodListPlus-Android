package com.esco60.goodlistplus.util

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Gestión del consentimiento del usuario para AdMob (GDPR + state privacy).
 *
 * Google AdMob requiere desde 2024 integrar el SDK de User Messaging Platform
 * (UMP) para mostrar un formulario de consent a usuarios en regiones con
 * requisitos de privacidad (UE + Reino Unido + algunos estados de EE.UU.).
 * Fuera de esas regiones el flujo es transparente — no se muestra nada.
 *
 * Uso: `ConsentManager.requestConsent(activity) { canShowAds -> ... }`.
 * El callback se invoca una vez resuelto el consent (con o sin éxito).
 * Si `canShowAds == true`, se puede inicializar MobileAds y cargar anuncios.
 */
object ConsentManager {

    private const val TAG = "ConsentManager"

    fun requestConsent(
        activity: Activity,
        onConsentResolved: (canShowAds: Boolean) -> Unit
    ) {
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        val consentInformation: ConsentInformation =
            UserMessagingPlatform.getConsentInformation(activity)

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                // Info del consent actualizada. Si hace falta mostrar formulario,
                // se muestra ahora (modal). Si no hace falta, el callback se
                // invoca inmediatamente con formError == null.
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Log.w(TAG, "Form error: ${formError.message}")
                    }
                    onConsentResolved(consentInformation.canRequestAds())
                }
            },
            { requestError ->
                Log.w(TAG, "Request error: ${requestError.message}")
                // Aunque haya error consultando el estado, miramos si la última
                // decisión almacenada permite mostrar ads (fail-safe).
                onConsentResolved(consentInformation.canRequestAds())
            }
        )
    }
}
