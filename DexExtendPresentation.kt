package com.dexextend.app

import android.app.Presentation
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Display
import android.view.View
import android.view.WindowManager
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Janela desenhada diretamente na tela externa via android.app.Presentation
 * (API pública, disponível desde o Android 4.2). É este mecanismo que
 * permite o "modo estendido": um conteúdo diferente do que está sendo
 * mostrado no celular, renderizado nativamente pela GPU no monitor/TV.
 *
 * Otimizações de baixa latência aplicadas aqui:
 *  - Janela com aceleração de hardware (herdada do manifest + LayoutParams)
 *  - Uso do modo de exibição (Display.Mode) de maior taxa de atualização
 *    disponível, quando o usuário priorizar performance
 *  - Nenhuma animação de transição / sem overdraw desnecessário
 */
class DexExtendPresentation(
    context: Context,
    display: Display,
    private val preferredMode: Display.Mode?
) : Presentation(context, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.presentation_desktop)

        applyLowLatencyWindowSettings()
        updateClock()
        loadInstalledApps()
    }

    private fun applyLowLatencyWindowSettings() {
        val win = window ?: return
        val params = win.attributes

        // Força o Android a usar o modo de exibição com maior taxa de
        // atualização suportado pelo monitor/TV (ex.: 60Hz -> 120Hz),
        // o que reduz drasticamente a percepção de atraso na tela grande.
        if (preferredMode != null) {
            params.preferredDisplayModeId = preferredMode.modeId
        }
        win.attributes = params

        // Remove animações de entrada/saída da janela para diminuir o
        // tempo entre "conectar" e "primeira imagem estável" no monitor.
        win.setWindowAnimations(0)
        win.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)

        // Usa a árvore de views inteira em uma camada de hardware,
        // evitando recomposição de software a cada frame.
        window.decorView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
    }

    private fun updateClock() {
        val clock = findViewById<TextView>(R.id.textClock)
        val fmt = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
        clock?.text = fmt.format(Date())
    }

    /**
     * Preenche a grade de "área de trabalho" com os apps instalados no
     * aparelho. Tocar em um item abre o app em uma Activity comum -
     * essa é a aproximação possível de "multitarefa em janelas" usando
     * apenas APIs públicas (ver aviso de limitações no app).
     */
    private fun loadInstalledApps() {
        val grid = findViewById<GridLayout>(R.id.gridApps) ?: return
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_DEFAULT_ONLY)
            .sortedBy { it.loadLabel(pm).toString() }
            .take(24) // limite para não sobrecarregar a grade

        val inflater = layoutInflater
        for (resolveInfo in apps) {
            val itemView = inflater.inflate(R.layout.item_desktop_app, grid, false)
            val icon = itemView.findViewById<ImageView>(R.id.imgAppIcon)
            val name = itemView.findViewById<TextView>(R.id.textAppName)

            val label = resolveInfo.loadLabel(pm).toString()
            val drawable: Drawable = resolveInfo.loadIcon(pm)
            icon.setImageDrawable(drawable)
            name.text = label

            itemView.setOnClickListener {
                val packageName = resolveInfo.activityInfo.packageName
                val launch = pm.getLaunchIntentForPackage(packageName)
                launch?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(it)
                }
            }

            grid.addView(itemView)
        }
    }
}
