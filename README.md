# 🎮 GameBase

A modern Android app for discovering games, saving favorites, reading gaming news and reviews, and exploring game details in one place.

Built with Kotlin and Jetpack Compose.

## Features

- **Home dashboard** with featured games and curated sections
- **Game discovery** with search and genre filtering
- **Game details** including genre, developer, rating, price, release year, description, and artwork
- **Favorites** persisted locally with Room
- **Reviews and news** loaded from remote WordPress/REST content
- **In-app articles** opened with an embedded WebView
- **AI chat** screen available from the main navigation
- **Dark Material 3 UI** with animated navigation and responsive Compose layouts

## Screens

The app currently includes:

- Home
- Search
- Favorites
- Reviews
- News
- AI Chat
- Game Details
- In-app Web Pages

## Technology

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM with repository-based data access |
| Local storage | Room |
| Networking | Retrofit, Gson, OkHttp |
| Images | Coil |
| Navigation | Navigation Compose |
| Dependency injection | Hilt |
| Minimum Android version | Android 7.0 / API 24 |
| Target SDK | 36 |

## Project structure

```
app/src/main/java/ir/mrghost/gamebase/
├── data/          # Local and remote data sources
├── screens/       # Compose screens
├── viewmodel/     # UI state and business logic
├── ui/theme/      # Material theme definitions
├── utils/         # Shared UI and utility code
├── AppModule.kt   # Dependency injection configuration
└── MainActivity.kt
```

## Data sources

Game content is provided by the app's local game repository. Favorites are stored on-device in a Room database.

Reviews and news use remote REST services. Some builds can also use optional API credentials configured through `local.properties`.

Create or update `local.properties` when needed:

```properties
RAWG_API_KEY=your_rawg_key
GAPGPT_API_KEY=your_gapgpt_key
```

Do not commit `local.properties` or API keys to version control.

## Build and run

1. Clone the repository:

   ```bash
   git clone https://github.com/MRGHOST2007/Game-Base.git
   cd Game-Base
   ```

2. Open the project in Android Studio.
3. Add any required local API keys to `local.properties`.
4. Sync Gradle and run the `app` configuration on an emulator or Android device.

The project requires Android Studio with Kotlin and Jetpack Compose support.

## Adding a game

Game entries can be added to the local game repository. Each game should have a unique ID and include its title, genre, developer, description, rating, price, release year, and image resource.

## Contributing

Contributions are welcome:

1. Fork the repository.
2. Create a feature branch.
3. Make and test your changes.
4. Open a pull request with a clear description.

## License

No license file is currently included. Please contact the repository owner before redistributing the project.

## Author

**Amir Mahdi Heidary**

- GitHub: [@MRGHOST2007](https://github.com/MRGHOST2007)

---

Built with ❤️ using Kotlin and Jetpack Compose.
