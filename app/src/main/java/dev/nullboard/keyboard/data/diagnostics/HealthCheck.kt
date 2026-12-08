package dev.nullboard.keyboard.data.diagnostics

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import dev.nullboard.keyboard.data.security.LocalVault
import dev.nullboard.keyboard.data.settings.KeyboardSettings

/**
 * Self-checks for the settings screen: configuration out of range, missing
 * permissions, the IME not being selected, a broken Keystore or a declared
 * network permission. It never inspects user text.
 */
object HealthCheck {

    enum class Status(val marker: String) { Ok("✓"), Warn("!"), Info("·") }

    data class Check(val title: String, val detail: String, val status: Status)

    fun run(
        context: Context,
        settings: KeyboardSettings,
        learnedWords: Int,
        contextPatterns: Int,
        inkTemplates: Int,
        micGranted: Boolean,
    ): List<Check> = buildList {
        val internet = runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions
                ?.any { it == Manifest.permission.INTERNET } == true
        }.getOrDefault(false)
        add(
            Check(
                "Permiso de red",
                if (internet) "INTERNET declarado (debería ser opcional y explícito)" else "sin INTERNET",
                if (internet) Status.Warn else Status.Ok,
            ),
        )

        val vaultOk = runCatching {
            val vault = LocalVault()
            val sealed = vault.seal("nullboard")
            sealed != "nullboard" && vault.open(sealed) == "nullboard"
        }.getOrDefault(false)
        add(
            Check(
                "Cifrado en reposo",
                if (vaultOk) "Keystore disponible" else "Keystore no disponible: se guarda en texto plano",
                if (vaultOk) Status.Ok else Status.Warn,
            ),
        )

        val currentIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        )
        val selected = currentIme?.startsWith(context.packageName) == true
        add(
            Check(
                "IME activo",
                if (selected) "Nullboard es el teclado actual" else "el teclado actual no es Nullboard",
                if (selected) Status.Ok else Status.Warn,
            ),
        )

        add(
            Check(
                "Micrófono",
                if (micGranted) "permiso concedido" else "sin permiso: el dictado no funcionará",
                if (micGranted) Status.Ok else Status.Warn,
            ),
        )

        val heightOk = settings.keyHeightDp in 40..72
        add(
            Check(
                "Altura de tecla",
                "${settings.keyHeightDp} dp" + if (heightOk) "" else " (fuera de 40–72)",
                if (heightOk) Status.Ok else Status.Warn,
            ),
        )

        val sizeOk = settings.fontSizeSp in 14..28
        add(
            Check(
                "Tamaño de letra",
                "${settings.fontSizeSp} sp" + if (sizeOk) "" else " (fuera de 14–28)",
                if (sizeOk) Status.Ok else Status.Warn,
            ),
        )

        add(
            Check(
                "Aprendizaje",
                "$learnedWords palabras · $contextPatterns patrones · $inkTemplates trazos" +
                    if (settings.incognito) " · incógnito activo" else "",
                Status.Info,
            ),
        )
    }
}
