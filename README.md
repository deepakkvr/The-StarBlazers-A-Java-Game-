# StarBlazers Game 

A classic 2D space shooter game built entirely in **Java** using **Swing** and **AWT**. This project demonstrates core Object-Oriented Programming (OOP) principles, custom graphical rendering, and game engineering concepts without relying on external game engines.

## Game Overview
Command a starship, defend against waves of alien invaders, and survive as long as you can!
- **Endless Waves:** Difficulty increases as you progress through levels.
- **Dynamic Combat:** Dodge enemy fire and return fire with your own arsenal.
- **Lives System:** Manage your resources carefully; you only have 3 lives!

## Technical Highlights
This project was built to demonstrate proficiency in **Core Java** and **Software Engineering** concepts:
- **Game Layout & Rendering**: Implements a custom **Game Loop** using `javax.swing.Timer` and **Double Buffering** (via `JPanel.paintComponent`) to ensure smooth, flicker-free rendering at 50 FPS.
- **Object-Oriented Design**: Utilizes a modular architecture with inner classes (`Enemy`, `Bullet`, `GamePanel`) to encapsulate logic and state.
- **Event Handling**: Implements `KeyListener` and `ActionListener` interfaces for responsive user input and state updates.
- **Collision Detection**: Uses Axis-Aligned Bounding Box (AABB) logic (`Rectangle.intersects`) for precise hit-detection between sprites.
- **Resource Management**: Efficiently loads and manages assets (Images, WAV Audio Clips) using `ImageIO` and `javax.sound`.

## How to Run


### Manual Compilation
Prerequisites: Java Development Kit (JDK) installed.
```bash
# Compile the game
javac StarBlazersGame.java

# Run the game
java StarBlazersGame
```

## Controls
| Key | Action |
| :--- | :--- |
| **Left / Right Arrow** | Move Ship |
| **Spacebar** | Fire Bullet |
| **P** | Pause / Resume |
| **R** | Restart (Game Over/Pause) |
| **Q** | Quit Game |
| **S** | Start Game (Menu) |



---

