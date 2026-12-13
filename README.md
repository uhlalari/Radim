# Radim 💗

Um player de música para Android feito com Kotlin Multiplatform, Jetpack Compose e Material 3 Expressive.

> Feminino sem ser infantil, fofo sem ser poluído, tecnológico sem ser frio.
> Um acessório digital lindo, daqueles que dá vontade de abrir só para olhar.

Projeto de estudo pessoal.

## Stack

| Camada | Tecnologia |
| --- | --- |
| UI | Jetpack Compose + Material 3 Expressive |
| Lógica compartilhada | Kotlin Multiplatform (`shared`) |
| Estado | ViewModel multiplataforma + `StateFlow` |
| Player | Media3 · MediaSessionService (toca em segundo plano, com notificação) |
| Biblioteca local | MediaStore (SAF para importação vem depois) |
| Capas | Coil |
| Dados da pessoa | Room (KMP) + SQLite embutido: favoritas, playlists e histórico |
| iOS (futuro) | AVFoundation — targets já previstos em `shared/build.gradle.kts` |

## Estrutura

```
Radim/
├── androidApp/            # App Android: Activity, design system, telas
│   └── src/main/kotlin/com/uhlalari/radim/
│       ├── designsystem/  # tema (cores, tipografia, formas, movimento) e componentes
│       ├── navigation/    # navegação principal + mini player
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

## MVP — versão 1.0

- [x] Design System Material 3 e navegação
- [x] Home e busca
- [x] Biblioteca local com MediaStore
- [x] Player Media3 em segundo plano
- [x] Fila, shuffle e repeat (com tela Tocando agora)
- [x] Room: favoritos, playlists e histórico
- [ ] Importação de arquivos
- [ ] Downloads de fontes autorizadas
- [ ] Tela de downloads e estados
- [ ] Testes unitários e de interface

Depois: letras sincronizadas, equalizador, sleep timer, estatísticas e recomendações.

## Como rodar

Requisitos: JDK 17+ e Android SDK com a plataforma 37.2.

```bash
./gradlew :androidApp:installDebug
./gradlew :shared:testAndroidHostTest
```
