# Alexys App

Aplicativo Android (Kotlin + Jetpack Compose, sem Material 3) do agente pessoal.

## Estrutura

- `app/src/main/java/com/alexys/app/`
  - `MainActivity.kt`: ponto de entrada.
  - `ui/tema/`: paleta escura própria e espaçamentos.
  - `ui/chat/`: tela de chat (bolhas e barra de entrada).
  - `atualizacao/`: consulta a última release no GitHub e avisa quando há versão nova.
- `app/src/main/res/font/`: fontes (Inter, licença OFL).
- `.github/workflows/build-apk.yml`: compila o APK de debug a cada push na `main`.
- `.github/workflows/release.yml`: publica uma release com o APK (acionado manualmente).
- `version.json`: versão atual, usada na release.

## Como compilar

Requisitos: JDK 17 e Android SDK (ou Android Studio).

Na primeira vez, gere o wrapper do Gradle com o Android Studio ou com `gradle wrapper --gradle-version 8.7`. Depois:

```bash
./gradlew :app:assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/`.

## Pendências

- Integração com o repositório do agente (envio de pedidos via API do GitHub). O token fica nas preferências criptografadas do aparelho, digitado pelo usuário, nunca no código.
- Roteamento local/delegar (ligar `src/roteador` do repositório do agente).
- Assinatura de release com keystore, guardada nos Secrets.
- Substituir o `TelaChat` por um fluxo que chame o agente.

## Token do GitHub

Em **Config** (canto superior direito do chat), cole o token de acesso ao repositório do agente. Ele é guardado em armazenamento criptografado do aparelho (`EncryptedSharedPreferences`), nunca no código. A tela mostra só o início e o fim do valor.

## Aviso de atualização

Ao abrir, o app consulta a última release pública do repositório. Se a versão for diferente da instalada, aparece um aviso no topo do chat com o botão **Baixar**, que abre o APK no navegador. Nada é instalado sozinho. Para publicar uma versão nova, aumente `versionName` e `versionCode` em `app/build.gradle.kts` e `version.json`, e rode o workflow **release**.

## Segurança

Nenhum token ou chave fica no repositório. Ações de risco pedem aprovação pelo modal, conforme a política do repositório do agente.


## Telas

- **Alexys** (chat): conversa com o agente. Cada envio pede aprovação.
- **Atividade**: linha do tempo das execuções do agente, lida da API do GitHub. Só leitura.
- **Config → Configurar agente**: nome do agente, ferramentas e nível de acesso de cada uma, e token.
