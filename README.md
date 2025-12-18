# 🚀 Skyrockets - 3D Space Shooter

A complete 3D space shooter game for Android built with Kotlin and OpenGL ES 2.0.

## 🎮 Features

- **3D Graphics**: OpenGL ES 2.0 rendering with starfield background
- **Touch Controls**: Drag to move your spaceship
- **Keyboard Support**: WASD keys for emulator testing
- **Auto-fire**: Continuous laser shooting
- **Health System**: Take damage from enemy collisions
- **Score System**: Earn points by destroying enemies
- **Complete Game Loop**: Start → Play → Game Over → Restart

## 📱 Requirements

- Android SDK 26+ (Android 8.0 Oreo)
- OpenGL ES 2.0 support

## 🎯 How to Play

1. **Start**: Tap "START GAME" on the main menu
2. **Move**: Drag your finger on the screen to move the spaceship
3. **Shoot**: Automatic - your ship fires continuously
4. **Survive**: Dodge enemies and destroy them for points
5. **Game Over**: When health reaches zero, see your final score
6. **Retry**: Tap "PLAY AGAIN" or return to main menu

## ⌨️ Keyboard Controls (Emulator)

| Key | Action |
|-----|--------|
| W / ↑ | Move Up |
| S / ↓ | Move Down |
| A / ← | Move Left |
| D / → | Move Right |

## 🛠️ Build Instructions

### Prerequisites
- Android Studio Arctic Fox or newer
- JDK 11+

### Build & Run
```bash
# Clone the repository
git clone https://github.com/yourusername/skyrockets.git
cd skyrockets

# Build debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

Or simply open the project in Android Studio and click "Run".

## 📁 Project Structure

```
app/src/main/java/com/example/skyrockets/
├── MainActivity.kt          # Main activity with screens & controls
├── engine/
│   ├── GameLoop.kt          # Game logic & update loop
│   ├── GameRenderer.kt      # OpenGL ES 2.0 renderer
│   └── ShaderProgram.kt     # Shader management
├── game/
│   ├── GameObject.kt        # Base class for all game objects
│   ├── Player.kt            # Player spaceship
│   ├── Enemy.kt             # Enemy ships
│   ├── Bullet.kt            # Laser projectiles
│   ├── Starfield.kt         # Background stars
│   └── GameState.kt         # Game state enum
└── math/
    ├── Vector3.kt           # 3D vector operations
    └── Matrix4.kt           # 4x4 matrix operations
```

## 🎨 Technical Details

- **Rendering**: OpenGL ES 2.0 with custom vertex/fragment shaders
- **Collision**: AABB (Axis-Aligned Bounding Box) detection
- **Architecture**: Simple, beginner-friendly code structure
- **Performance**: Targets 60 FPS on low-end devices

## 📄 License

MIT License - Feel free to use, modify, and distribute.

## 🎮 Gameplay

- Destroy enemies: +100 points
- Enemy collision: -20 health
- Starting health: 100

---

Made with ❤️ in Kotlin
