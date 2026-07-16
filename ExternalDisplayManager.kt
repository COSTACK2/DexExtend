package com.dexextend.app

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display

/**
 * Encapsula toda a lógica de detecção de monitor/TV externo usando
 * exclusivamente a API pública android.hardware.display.DisplayManager.
 *
 * Isso cobre tanto conexão via cabo USB-C -> HDMI/DisplayPort quanto
 * telas adicionadas via Wireless Display (Miracast) / Chromecast,
 * pois em ambos os casos o Android as expõe como um "Display" adicional
 * no sistema.
 */
class ExternalDisplayManager(context: Context) {

    interface Listener {
        fun onExternalDisplayConnected(display: Display)
        fun onExternalDisplayDisconnected()
    }

    private val displayManager =
        context.applicationContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private var listener: Listener? = null
    private var currentExternalDisplay: Display? = null

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            val display = displayManager.getDisplay(displayId) ?: return
            if (isExternalDisplay(display)) {
                currentExternalDisplay = display
                listener?.onExternalDisplayConnected(display)
            }
        }

        override fun onDisplayRemoved(displayId: Int) {
            if (currentExternalDisplay?.displayId == displayId) {
                currentExternalDisplay = null
                listener?.onExternalDisplayDisconnected()
            }
        }

        override fun onDisplayChanged(displayId: Int) {
            // Pode indicar mudança de resolução/orientação do monitor conectado
        }
    }

    fun start(listener: Listener) {
        this.listener = listener
        displayManager.registerDisplayListener(displayListener, null)

        // Verifica se já existe um display externo conectado no momento em que
        // o app/serviço inicia (ex: app aberto com o cabo já plugado)
        findCurrentExternalDisplay()?.let {
            currentExternalDisplay = it
            listener.onExternalDisplayConnected(it)
        }
    }

    fun stop() {
        displayManager.unregisterDisplayListener(displayListener)
        listener = null
    }

    fun getConnectedDisplay(): Display? = currentExternalDisplay

    private fun findCurrentExternalDisplay(): Display? {
        return displayManager.displays.firstOrNull { isExternalDisplay(it) }
    }

    /**
     * O display padrão do próprio aparelho tem sempre displayId == Display.DEFAULT_DISPLAY.
     * Qualquer outro display "presentation-capable" é considerado um monitor/TV externo.
     */
    private fun isExternalDisplay(display: Display): Boolean {
        if (display.displayId == Display.DEFAULT_DISPLAY) return false
        val flags = display.flags
        return (flags and Display.FLAG_PRESENTATION) != 0 || display.displayId != Display.DEFAULT_DISPLAY
    }

    /**
     * Escolhe o melhor "Display.Mode" (resolução x taxa de atualização) disponível,
     * respeitando as preferências de performance do usuário.
     * Isso é essencial para reduzir delay: taxas de atualização mais altas
     * diminuem a percepção de latência mesmo sem mudar o pipeline de vídeo.
     */
    fun pickBestDisplayMode(display: Display, preferHighRefresh: Boolean): Display.Mode {
        val modes = display.supportedModes
        return if (preferHighRefresh) {
            modes.maxByOrNull { it.refreshRate } ?: display.mode
        } else {
            // Prioriza estabilidade: pega o modo "nativo" reportado pelo sistema
            display.mode
        }
    }
}
