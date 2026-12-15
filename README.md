# Radim 💗

Um player de música para Android feito com Kotlin Multiplatform, Jetpack Compose e Material 3 Expressive.


Projeto de estudo pessoal.

## Stack

| Camada | Tecnologia |
| --- | --- |
| UI | Jetpack Compose + Material 3 Expressive |
| Lógica compartilhada | Kotlin Multiplatform (`shared`) |
| Estado | ViewModel multiplataforma + `StateFlow` (MVI: estado, ações e avisos de "Desfazer") |
| Navegação | Navigation 3: pilha de telas salva pelo sistema, voltar preditivo, trilho lateral em tela larga |
| Player | Media3 · MediaSessionService (toca em segundo plano, com notificação) |
| Biblioteca local | MediaStore (SAF para importação vem depois) |
| Capas | Coil |
| Vidro fosco | Haze (desfoque do que passa atrás da navegação e do mini player) |
| Dados da pessoa | Room (KMP) + SQLite embutido: favoritas, playlists, histórico e categorias |
| iOS (futuro) | AVFoundation — targets já previstos em `shared/build.gradle.kts` |

## Estrutura

```
Radim/
├── androidApp/            # App Android: Activity, design system, telas
│   └── src/main/kotlin/com/uhlalari/radim/
│       ├── designsystem/  # tema (cores, tipografia, formas, movimento) e componentes
│       ├── navigation/    # rotas (Navigation 3), menu/trilho, mini player e Snackbar
│       └── feature/       # telas
│       ├── playback/      # RadimPlaybackService (ExoPlayer + MediaSession)
│       └── di/            # AppContainer (injeção manual)
└── shared/                # Kotlin Multiplatform
    └── src/
        ├── commonMain/kotlin/com/uhlalari/radim/
        │   ├── core/common/   # utilitários
        │   ├── domain/        # modelos, contratos (repositório, player), casos de uso
        │   ├── data/          # implementações dos repositórios e fontes
        │   └── presentation/  # ViewModels, UI state e ações
        └── androidMain/kotlin/com/uhlalari/radim/
            ├── data/local/    # MediaStoreMusicLibraryRepository
            └── playback/      # Media3PlayerController (MediaController)
```

| Camada | Responsabilidade |
| --- | --- |
| Presentation | ViewModels, UI State e ações |
| Domain | Entidades, regras e casos de uso (sem Android) |
| Data | Implementações dos repositórios |
| Design System | Componentes, cores e tipografia |

## Design

- **Base:** `MaterialExpressiveTheme` com `MotionScheme.expressive()`.
- **Cores:** rosa, lilás e pêssego sobre neutros quentes, com tema claro e escuro.
- **Tipografia:** [Fraunces](https://github.com/undercasetype/Fraunces) nos títulos e [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans) nas informações (ambas sob a SIL Open Font License, ver `licenses/`).
- **Vidro:** superfícies translúcidas com borda luminosa sobre um fundo de bolhas suaves.
- **Mini player:** cápsula flutuante translúcida acima da navegação.
- **Busca:** `SearchBar` do Material 3, que abre em tela cheia com as tocadas recentemente.
- **Tela larga:** no celular deitado ou no tablet, o menu vira trilho lateral e o Tocando agora põe a capa ao lado dos controles.

## Acessibilidade

- Arrastar música até a categoria também funciona pelo TalkBack (ações "Adicionar a Funk"…).
- Ícones de categoria com nome falado ("Óculos Juliet", "Microfone"…) e títulos marcados como cabeçalho.
- Contraste mínimo de 4,5:1 nos textos, inclusive o rosa sobre o vidro no modo claro.
- Com "Remover animações" ligado, o app troca as molas expressivas por movimento padrão.
- Apagar ou tirar música não pede confirmação: o Snackbar oferece **Desfazer**.

## Segurança e privacidade

- Sem permissão de internet: nada sai do aparelho.
- A sessão de música aceita só o próprio app, o sistema (tela de bloqueio, Bluetooth, notificação) e o Android Auto; outros apps são recusados.
- O player só abre músicas da biblioteca de mídia do Android (`content://media/...`).
- Backup restrito ao banco do Radim (favoritas, playlists, categorias, histórico).
- O histórico guarda no máximo 500 reproduções dos últimos 90 dias.

## MVP — versão 1.0

- [x] Design System Material 3 e navegação
- [x] Home e busca
- [x] Biblioteca local com MediaStore
- [x] Player Media3 em segundo plano
- [x] Fila, shuffle e repeat (com tela Tocando agora)
- [x] Room: favoritos, playlists e histórico
- [x] Categorias com ícones (óculos Juliet desenhado à mão) e arrastar e soltar
- [x] Testes unitários, de banco (com migração) e de interface
- [ ] Importação de arquivos

Depois: letras sincronizadas, equalizador, sleep timer, estatísticas e recomendações.

## Como rodar

Requisitos: JDK 17+ e Android SDK com a plataforma 37.2.

```bash
./gradlew :androidApp:installDebug
```

Testes:

```bash
./gradlew :shared:testAndroidHostTest
```

Os dois abaixo precisam de um emulador ou celular conectado:

```bash
./gradlew :shared:connectedAndroidDeviceTest
```

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```
