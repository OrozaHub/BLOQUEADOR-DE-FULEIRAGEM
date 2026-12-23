# Bloqueador

Aplicativo Android minimalista que utiliza um `AccessibilityService` para monitorar a barra de endereços do Google Chrome no celular e bloquear o acesso a domínios configurados, com uma trava de espera de 10 minutos para desativação.

## Funcionalidades

- Bloqueio automático de sites no Google Chrome do Android (padrão inicial: `instagram.com`, `x.com`, `twitter.com`).
- Caixa de texto na tela principal para adicionar novos sites a qualquer momento.
- Remoção de sites protegida pela trava de 10 minutos (só é possível remover sites após desativar o bloqueio).
- Se você sair do app ou desligar a tela durante a contagem de 10 minutos, o cronômetro zera.

## Estrutura do Projeto

- `app/src/main/java/com/meu/bloqueador/MainActivity.kt` — Tela principal com status, cronômetro de 10 minutos, gerenciador de sites e atalho para Acessibilidade.
- `app/src/main/java/com/meu/bloqueador/ChromeBlockerService.kt` — Serviço de acessibilidade que verifica a URL no Chrome e retorna para a tela inicial ao detectar um domínio bloqueado.
- `app/src/main/java/com/meu/bloqueador/BlockedDomainsStore.kt` — Persistência e normalização dos domínios bloqueados em `SharedPreferences`.
- `app/src/main/res/xml/accessibility_service_config.xml` — Configuração do serviço de acessibilidade.
- `app/src/main/AndroidManifest.xml` — Declaração da activity e do serviço.
- `.github/workflows/build-apk.yml` — Workflow do GitHub Actions para compilar o APK automaticamente.

## Como gerar o APK instalável pelo GitHub (sem instalar nada no PC)

1. Crie um repositório no GitHub e envie todos os arquivos desta pasta para a branch `main` (ou `master`).
2. No GitHub, acesse a aba **Actions** do repositório.
3. Clique na execução do workflow **Build Android APK**.
4. Ao final da execução, baixe o artefato **`bloqueador-debug-apk`** (ele contém o arquivo `app-debug.apk`).
5. Transfira o `app-debug.apk` para o seu celular Android e abra-o para instalar (habilitando a instalação de fontes desconhecidas, se solicitado).

## Como gerar o APK localmente (Android Studio)

1. Abra a pasta do projeto no Android Studio.
2. Aguarde a sincronização do Gradle.
3. No menu superior, acesse **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. O arquivo será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Como ativar no celular

1. Abra o app **Bloqueador**.
2. Toque em **Abrir Configurações de Acessibilidade**.
3. Encontre **Bloqueador** na lista de serviços instalados e ative-o.
4. No Android 13+, caso a opção apareça bloqueada ("Configuração restrita"), acesse **Configurações → Apps → Bloqueador → menu (⋮) → Permitir configurações restritas** e tente novamente.
