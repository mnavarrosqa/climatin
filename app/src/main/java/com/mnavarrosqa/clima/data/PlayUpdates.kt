package com.mnavarrosqa.clima.data

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Versiones nuevas para quien instaló desde Google Play (la de GitHub tiene su propio aviso, ver
 * [Updates]). Usa la actualización "flexible" de Play: se baja en segundo plano mientras se usa la
 * app y al terminar se ofrece reiniciar. Play no da el nombre de la versión, solo su número.
 */
object PlayUpdates {

    private var manager: AppUpdateManager? = null
    private var info: AppUpdateInfo? = null

    private val _progress = MutableStateFlow<Float?>(null)
    /** Avance de la descarga (0 a 1) mientras Play baja la versión nueva, o null. */
    val progress: StateFlow<Float?> = _progress.asStateFlow()

    private val _ready = MutableStateFlow(false)
    /** Ya está bajada: falta reiniciar la app para instalarla. */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val listener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.PENDING, InstallStatus.DOWNLOADING -> {
                val total = state.totalBytesToDownload()
                _progress.value = if (total > 0) (state.bytesDownloaded().toFloat() / total).coerceIn(0f, 1f) else 0f
            }
            InstallStatus.DOWNLOADED -> {
                _progress.value = null
                _ready.value = true
            }
            // Cancelada o fallida: vuelve el aviso con "Actualizar".
            InstallStatus.CANCELED, InstallStatus.FAILED -> _progress.value = null
            else -> Unit
        }
    }

    private fun manager(context: Context): AppUpdateManager =
        manager ?: AppUpdateManagerFactory.create(context.applicationContext).also {
            it.registerListener(listener)
            manager = it
        }

    /**
     * La versión nueva que ofrece Play, o null si no hay (o si Play no responde: no es un error
     * que valga la pena mostrar). Si ya quedó bajada de antes, se marca lista para reiniciar.
     */
    suspend fun check(context: Context): AppRelease? = try {
        val found = manager(context).appUpdateInfo.await()
        info = found
        if (found.installStatus() == InstallStatus.DOWNLOADED) _ready.value = true
        val available = found.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
            found.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
        if (available || _ready.value) {
            AppRelease(versionName = "", versionCode = found.availableVersionCode().toLong(), apkUrl = "", notes = null, fromPlay = true)
        } else {
            null
        }
    } catch (cancel: CancellationException) {
        throw cancel
    } catch (_: Exception) {
        null
    }

    /** Empieza la descarga: Play muestra su confirmación y después baja sola. */
    fun start(activity: Activity): Boolean {
        val current = info ?: return false
        return runCatching {
            @Suppress("DEPRECATION")
            manager(activity).startUpdateFlowForResult(current, activity, AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE), REQUEST_CODE)
        }.getOrDefault(false)
    }

    /** Instala lo bajado: Play cierra la app, la actualiza y la vuelve a abrir. */
    fun restart(context: Context) {
        runCatching { manager(context).completeUpdate() }
    }

    private const val REQUEST_CODE = 4127
}
