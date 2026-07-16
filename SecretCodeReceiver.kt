package com.dexextend.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Como o DexExtend não tem ícone/launcher, a única forma "manual" de abrir
 * a tela principal (fora da notificação persistente) é digitando o código
 * secreto no app Telefone/Discador do Android:
 *
 *     *#*#3398#*#*
 *
 * Isso funciona porque o sistema (Telephony) dispara o broadcast
 * "android.provider.Telephony.SECRET_CODE" sempre que um código nesse
 * formato é digitado no discador, sem precisar tocar em "Ligar".
 *
 * Aviso honesto: esse recurso depende do app Discador/Telefone do aparelho
 * suportar o disparo desse broadcast. Funciona no discador padrão do
 * Android (AOSP) e no discador da Samsung na maioria dos modelos, mas
 * alguns discadores de terceiros ou versões customizadas podem bloquear
 * esse comportamento.
 */
class SecretCodeReceiver : BroadcastReceiver() {

    companion object {
        const val SECRET_CODE = "3398"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(openIntent)
    }
}
