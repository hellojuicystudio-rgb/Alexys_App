# Alexys App

Aplicativo Android (Kotlin + Jetpack Compose, sem Material 3) do agente pessoal.

## Estrutura

- `app/src/main/java/com/alexys/app/`
  - `MainActivity.kt`: ponto de entrada.
  - `ui/tema/`: paleta escura própria e espaçamentos.
  - `ui/chat/`: tela de chat (bolhas e barra de entrada).
  - `atualizacao/`: consulta a última release no GitHub e avisa quando há versão nova.
- `.github/workflows/build-apk.yml`: compila o APK de debug a cada push na `main`.
- `.github/workflows/release.yml`: publica uma release com o APK (acionado manualmente).
- `version.json`: versão atual, usada na release.

## Como compilar

Requisitos: JDK 17 e Android SDK (ou Android Studio).

O build oficial roda no GitHub Actions (`build-apk.yml`), que usa Gradle 8.7 e JDK 17. Para compilar localmente, instale o Gradle 8.7 e rode:

```bash
gradle :app:assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/`.

## Pendências

- Fontes Inter (licença OFL) ainda não foram adicionadas em `app/src/main/res/font/`; o app usa a fonte padrão do sistema.
- Roteamento local/delegar (ligar `src/roteador` do repositório do agente).
- Assinatura de release com keystore, guardada nos Secrets.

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
