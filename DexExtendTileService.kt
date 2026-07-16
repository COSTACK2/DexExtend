package com.dexextend.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * Este serviço é o que faz o "DexExtend" aparecer na lista de botões
 * disponíveis do painel de Configurações rápidas, junto com "Modo escuro",
 * "Não perturbar", etc. Isso acontece automaticamente assim que o APK é
 * instalado - não é preciso nenhuma configuração extra pelo usuário além
 * de "adicionar" o tile pela edição dos botões (mesmo fluxo de qualquer
 * outro tile do sistema).
 *
 * Toque curto  -> liga/desliga o DexExtend
 * Toque longo  -> por padrão do próprio Android, abre a Activity principal
 *                 do app dono do tile (não precisa de código adicional)
 */
class DexExtendTileService : TileService() {

    companion object {
        /**
         * Pede ao sistema para chamar onStartListening() de novo em todos
         * os tiles ativos do app, atualizando o ícone/estado exibido.
         */
        fun requestTileUpdate(context: Context) {
            requestListeningState(
                context,
                ComponentName(context, DexExtendTileService::class.java)
            )
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        refreshTileState()
    }

    override fun onClick() {
        super.onClick()

        val active = with(Prefs) { this@DexExtendTileService.isActive }
        val newState = !active
        with(Prefs) { this@DexExtendTileService.isActive = newState }

        if (newState) {
            val intent = Intent(this, DisplayMonitorService::class.java)
                .setAction(DisplayMonitorService.ACTION_START)
            startForegroundService(intent)
        } else {
            val intent = Intent(this, DisplayMonitorService::class.java)
                .setAction(DisplayMonitorService.ACTION_STOP)
            startService(intent)
        }

        refreshTileState()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        refreshTileState()
    }

    private fun refreshTileState() {
        val tile = qsTile ?: return
        val active = with(Prefs) { this@DexExtendTileService.isActive }

        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_dexextend)

        // A cor azul-clara de "ativo" (Tile.STATE_ACTIVE) é aplicada
        // automaticamente pelo próprio tema do sistema (One UI/QS),
        // exatamente como nos tiles nativos "Modo escuro" e "Não perturbar".
        tile.updateTile()
    }
}
