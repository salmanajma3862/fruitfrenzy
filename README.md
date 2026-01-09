# 🍎 Fruit Frenzy

A fun and addictive fruit-catching game built with Kotlin and Jetpack Compose.

<!-- Add your gameplay GIF here -->
<!-- ![Gameplay Demo](screenshots/gameplay.gif) -->

## ✨ Features

- **Smooth Drag Controls** - Responsive basket movement with satisfying physics
- **6+ Fruit Types** - Apples, bananas, oranges, grapes, strawberries, and watermelons
- **Combo System** - Chain catches for multiplier bonuses up to 5x
- **Power-Ups** - Magnet, Shield, Slow-Mo, Size Up, and Score Boost
- **Dynamic Difficulty** - Progressive levels from Orchard to Endless Frenzy
- **Special Events** - Rainbow Rush, Fruit Tornado, and Coin Rain
- **Beautiful Visuals** - Particle effects, animations, and dynamic backgrounds
- **Lives System** - Strategic gameplay with hearts and recovery mechanics

## 📱 Screenshots

<!-- Add your screenshots in a screenshots/ folder -->
<!-- 
| Main Menu | Gameplay | Game Over |
|-----------|----------|-----------|
| ![Menu](screenshots/menu.png) | ![Game](screenshots/gameplay.png) | ![Over](screenshots/gameover.png) |
-->

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM with ViewModel
- **Minimum SDK:** 24 (Android 7.0)
- **Target SDK:** 36

## 🚀 Getting Started

### Prerequisites

- Android Studio Ladybug or newer
- JDK 11+
- Android SDK 36

### Build & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/salmanajma3862/fruitfrenzy.git
   ```

2. Open in Android Studio

3. Sync Gradle and run on emulator or device

## 🎮 How to Play

1. **Drag** the basket left/right to catch falling fruits
2. **Catch** good fruits for points (🍎🍌🍊🍇🍓🍉)
3. **Avoid** bombs (💣), rotten fruit, peppers (🌶️), and lightning (⚡)
4. **Collect** power-ups for special abilities
5. **Build combos** for multiplier bonuses
6. **Survive** as long as possible!

## 📂 Project Structure

```
app/src/main/java/com/salmanajmal/fruitfrenzy/
├── MainActivity.kt          # Entry point
├── game/                     # Game loop logic
├── models/                   # Data classes (GameState, FallingObject)
├── ui/
│   ├── components/          # Basket, HUD, FallingObjects, Effects
│   ├── screens/             # GameScreen, MainMenu, GameOver, Pause
│   └── theme/               # Colors and theming
└── audio/                   # Sound management
```

## 🤝 Contributing

Contributions are welcome! Feel free to:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Salman Ajmal**

- GitHub: [@salmanajma3862](https://github.com/salmanajma3862)

---

⭐ If you found this project helpful, please give it a star!
