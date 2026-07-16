# DexExtend

Alternativa de terceiros ao Samsung DeX, feita 100% com APIs públicas do Android
(DisplayManager, Presentation, TileService). **Não é** e **não pretende ser** uma
cópia idêntica do DeX — o app deixa isso explícito na própria interface (ver
seção "Limitações honestas" abaixo).

## ⚠️ Este app NÃO tem ícone (igual o "Boost DevX" do seu print)

A partir desta versão, `MainActivity` não tem mais a categoria `LAUNCHER` no
`AndroidManifest.xml`. Na prática isso quer dizer:

- Depois de instalar o APK, **não aparece botão "Abrir"** no instalador.
- O app **não aparece na gaveta de apps nem na tela inicial**.
- Ele só existe, do ponto de vista do usuário, como o **tile "DexExtend"**
  nas Configurações rápidas — exatamente como o "Boost DevX" no seu print.
- O app continua listado em **Ajustes > Apps** (isso o Android nunca deixa
  esconder, com ou sem root).

### Como abrir a tela de configurações mesmo sem ícone

Como pedido, o app não é "abrível" normalmente. Ainda assim, deixei duas
portas de entrada discretas para as configurações (modo, qualidade,
resolução etc.), já que isso não pode ser configurado só pelo tile:

1. **Notificação persistente**: quando o modo está ativo, toque na
   notificação "DexExtend ativo" para abrir a tela.
2. **Código secreto no discador**: abra o app Telefone e digite
   `*#*#3398#*#*` (sem apertar ligar). Isso funciona porque o Android
   dispara um broadcast interno (`SECRET_CODE`) quando um código nesse
   formato é digitado — é o mesmo mecanismo usado por menus de teste
   escondidos de fábrica. **Aviso honesto**: alguns discadores
   modificados/de terceiros não repassam esse broadcast; no discador
   padrão do Android e da Samsung costuma funcionar.

Se você preferir trocar o código `3398` por outro, edite o valor de
`android:host` no `<receiver>` do `SecretCodeReceiver` no
`AndroidManifest.xml`.

## O que já está pronto neste projeto

- `DexExtendTileService.kt` — cria o botão **DexExtend** que aparece na lista
  de "Botões disponíveis" do painel de Configurações rápidas assim que o APK
  é instalado (igual "Modo escuro", "Não perturbar" etc). Toque curto liga/desliga.
  **Importante**: como não há mais ícone/launcher, o toque *longo* no tile
  não abre mais nada automaticamente (esse comportamento padrão do Android
  depende de existir uma Activity com categoria LAUNCHER) — use a notificação
  ou o código secreto acima para chegar às configurações.
- `ExternalDisplayManager.kt` — detecta a conexão de monitor/TV externo via
  `DisplayManager` (cabo USB-C→HDMI/DisplayPort ou tela sem fio/Miracast).
- `DexExtendPresentation.kt` — desenha a "área de trabalho estendida" no
  monitor/TV usando `android.app.Presentation`, com otimizações de baixa
  latência (maior taxa de atualização suportada, camadas de hardware, sem
  animações de transição).
- `DisplayMonitorService.kt` — serviço em primeiro plano com notificação
  persistente e botão "Desligar", que mantém tudo funcionando mesmo com o
  app em segundo plano.
- `SecretCodeReceiver.kt` — única forma manual de abrir a tela do app.
- `MainActivity.kt` / `SettingsActivity.kt` — interface completa em
  português, tema escuro gradiente roxo/preto estilo One UI, com toggle
  grande, status de conexão, botão "Restaurar" e todas as configurações
  (modo espelhado/estendido, qualidade, resolução, prioridade de latência).

## Limitações honestas (também exibidas dentro do app)

Um app comum de terceiros, sem root, **não tem acesso** ao protocolo DeX da
Samsung nem aos drivers proprietários de vídeo usados por ele. Por isso:

- O **modo espelhado** de fato usa a duplicação de tela nativa que o próprio
  Android já ativa sozinho ao detectar um monitor HDMI — o app apenas
  detecta isso e ajusta a taxa de atualização/latência.
- O **modo estendido** aqui é uma área de trabalho própria (grade de apps)
  desenhada no monitor via `Presentation`; tocar em um app o abre em uma
  janela separada — não é "múltiplas janelas redimensionáveis dentro do
  mesmo desktop" como no DeX real, pois isso depende de APIs de sistema
  (assinatura Samsung) que não existem para apps de terceiros.
- Sem root/API privada, não é possível reduzir a latência ao nível de uma
  saída de vídeo por hardware dedicado (como o DeX faz). O app usa as
  melhores otimizações disponíveis em nível de aplicativo (Display.Mode de
  maior refresh rate, aceleração de hardware, remoção de overhead de
  composição).

## Passo a passo para compilar

1. Instale o **Android Studio** (versão Koala/2024.1 ou mais recente):
   https://developer.android.com/studio
2. Abra o Android Studio → **File > Open** → selecione a pasta `DexExtend`
   deste projeto (a pasta que contém o arquivo `settings.gradle`).
3. Aguarde o **Gradle Sync** automático (o Android Studio baixa o Gradle
   Wrapper e as dependências sozinho na primeira abertura — é necessário
   estar conectado à internet nesse passo).
4. Se pedir para criar o Gradle Wrapper, aceite (`File > Sync Project with
   Gradle Files` também funciona).
5. Conecte um celular Android (modo desenvolvedor + depuração USB ativada)
   ou use um emulador, e clique em **Run ▶** para testar direto.
6. Para gerar o **APK final**:
   - Menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
   - O arquivo `app-debug.apk` será gerado em
     `app/build/outputs/apk/debug/`.
   - Para um APK de release assinado (recomendado para instalar fora do
     Android Studio): **Build > Generate Signed Bundle / APK**, escolha
     **APK**, crie/selecione um keystore e siga o assistente.
7. Instale o APK gerado no celular (transferindo o arquivo e tocando nele,
   com "instalar apps de fontes desconhecidas" liberado, ou via
   `adb install app-release.apk`).

## Como testar o tile depois de instalar

1. Instale o APK (não vai aparecer botão "Abrir" nem ícone — isso é esperado).
2. Deslize para abrir as **Configurações rápidas** → toque no ícone de
   **editar/lápis** ("Editar botões" / "Add tiles").
3. O botão **DexExtend** vai aparecer na lista de botões disponíveis assim
   que o TileService for registrado pelo sistema (geralmente já na primeira
   abertura do painel após instalar) — arraste-o para a área ativa.
4. Toque nele para ligar/desligar o modo.
5. Para configurar modo/qualidade/resolução, use a notificação persistente
   (quando ativo) ou o código `*#*#3398#*#*` no discador, como explicado
   acima.

## Estrutura do projeto

```
DexExtend/
├── build.gradle, settings.gradle, gradle.properties
└── app/
    ├── build.gradle
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/dexextend/app/
        │   ├── DexExtendApp.kt            (Application + canal de notificação)
        │   ├── Prefs.kt                    (todas as configurações salvas)
        │   ├── DexExtendTileService.kt     (Quick Settings Tile)
        │   ├── ExternalDisplayManager.kt   (detecção de monitor/TV)
        │   ├── DexExtendPresentation.kt    (UI desenhada no monitor)
        │   ├── DisplayMonitorService.kt    (serviço em foreground)
        │   ├── MainActivity.kt
        │   └── SettingsActivity.kt
        └── res/
            ├── layout/  (activity_main, activity_settings, presentation_desktop, item_desktop_app)
            ├── drawable/ (ícones e gradientes)
            ├── values/  (strings em pt-BR, cores, temas, estilos)
            └── xml/     (regras de backup exigidas pelo Android 12+)
```
