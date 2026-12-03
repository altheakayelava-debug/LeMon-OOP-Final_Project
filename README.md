## ‧₊˚ ┊ Overview

**LEMon: Labyrinth Explorers Monsters** is a Java game project that combines visual novel storytelling, labyrinth exploration, and turn-based monster battles.

Players follow **Susie** as she enters an unknown labyrinth in search of treasure and lost history. Along the way, they encounter LEMon, solve puzzles, and make dialogue choices that shape their experience.

The project aims to deliver a short adventure that can be completed in a single sitting. It also serves as a practical application of Java and object-oriented programming, bringing together character data, items, exploration, and battle mechanics.

<p align="center">
  <img src="assets/logo.jpg" alt="LEMon game logo" width="100%">
</p>

### Intended Player Activities

- 🗺️ Explore the labyrinth by choosing where you want to go.
- 💬 Experience the story through dialogue, character sprites, and scene backgrounds.
- ⚔️ Battle monsters using LEMon with different stats, types, and moves.
- 🧩 Solve puzzles to progress through the labyrinth.
- 🎒 Manage a party of LEMon and an inventory of items.
- 💾 Save progress at designated safe locations and continue later.

## ‧₊˚ ┊ Inspiration of the Story

The story of this game is heavily inspired by “Finding the World That Doesn’t Exist” by Wifies, particularly its concept of a cognitive hazard—the idea that seeing or discovering something that should not be perceived can gradually corrupt or affect the mind of the person who encounters it.

One of the main inspirations for our story is the Yellow King, who serves as the primary antagonist of our game. While Wifies' story presents the Yellow King as a god-like entity, our interpretation changes this concept by portraying the Yellow King as a powerful and mysterious king. Despite this difference, the character retains the idea of being an overwhelming and dangerous presence whose existence is connected to the darker mysteries of the story.

Another major inspiration is the crossroads decision, particularly the warning of “At the crossroads, don't turn left.” This concept influenced the way our story approaches mysterious choices and warnings. The idea that a seemingly simple decision can lead a person toward something they were never meant to encounter contributes to the sense of tension and uncertainty throughout the game.

Overall, Finding the World That Doesn't Exist served as a major creative influence on the game's story, especially in its use of psychological corruption, the mysterious Yellow King, and the significance of the crossroads. However, our game develops these ideas into its own narrative, with its own interpretation of the Yellow King, setting, events, and story progression.

## ‧₊˚ ┊ Project Objectives

The project aims to:

1. Present Susie's journey through an interactive visual novel experience.
2. Combine exploration, puzzles, and combat in a compact adventure.
3. Develop a battle system with stats, types, moves, and damage computation.
4. Organize items, key items, and LEMon through an inventory system.
5. Support saving and loading progress at designated checkpoints.
6. Demonstrate Java and OOP concepts through the game's design.

### Target Users

| User | Intended Experience |
| --- | --- |
| Students learning Java | See how classes, objects, inheritance, collections, and game logic work together. |
| Casual gamers and lore enthusiasts | Enjoy a short adventure with storytelling, exploration, and strategic battles. |

## ‧₊˚ ┊ Planned Features

| Feature | Description |
| --- | --- |
| Exploration | Navigate the map by choosing where you want to go. |
| Visual Novel Storytelling | Follow the narrative through dialogue, character sprites, and backgrounds. |
| Interactive Dialogue | Choose responses in selected conversations to influence the story experience. |
| Turn-Based Battles | Choose moves, fight opponents, and earn items after victories. |
| Type System | Use type strengths, weaknesses, and effectiveness when planning attacks. |
| Inventory System | Store and organize items, key items, and LEMon, and use battle items during combat. |
| Labyrinth Puzzles | Progress through lever puzzles, memory challenges, locked doors, and a maze. |
| Checkpoint Saving | Save at designated safe locations and load saved progress. |

## ‧₊˚ ┊ Game Flow

```text
Main Menu
├── New Game
├── Continue
├── Options
└── Quit

New Game
    ↓
Phase 1: Introduction
    Story opening, character introductions, and gameplay tutorials
    ↓
Phase 2: Outside the Labyrinth
    Labyrinth background and distribution of LEMon
    ↓
Phase 3: First Floor
    First mandatory battle, lever puzzle, and a locked door
    ↓
Phase 4: Second Floor
    Memory puzzle and a second locked door
    ↓
Phase 5: Third Floor
    Maze exploration and a mandatory battle
    ↓
Phase 6: Final Floor
    Final battle and discovery of the treasure
    ↓
Ending: Leaving the Labyrinth
    Story conclusion
    ↓
Return to Main Menu
```

## ‧₊˚ ┊ Proposed Class Design

The proposal identifies the following core classes. Names and methods below describe the intended design rather than a verified source directory.

| Class | Purpose | Main Attributes | Main Methods |
| --- | --- | --- | --- |
| `Player` | Represents the player character and their resources. | `name`, `party`, `bag` | `move()`, `useItem()`, `viewLEMon()` |
| `LeMon` | Represents a monster and its combat data. | `HP`, `name`, `type`, `moves` | `attack()`, `takeDamage()` |
| `Item` | Provides the parent class for usable items. | `name`, `description` | `use()` |
| `Battle` | Manages combat turns and determines the winner. | `playerLEMon`, `opponentLeMon`, `turn` | `startBattle()`, `executeTurn()`, `checkWinner()` |

## ‧₊˚ ┊ Object-Oriented Programming Concepts

### 📦 Classes and Objects

Classes define game elements such as the player, monsters, items, and battles. Individual objects hold their own state, such as a particular LEMon's name, health, and type.

### 🔒 Encapsulation

Attributes such as health are intended to be private and updated through controlled methods. For example, `takeDamage()` changes a LEMon's HP while ensuring that its value does not fall below zero.

### 🧬 Inheritance

The proposed item hierarchy uses `Item` as a parent class for specialized items, such as `HealingItem` and `BattleItem`. Subclasses share common item attributes while defining their own behavior.

### 🎭 Polymorphism

Different item subclasses can provide their own implementation of `use()`. Calling the same method through an `Item` reference allows the appropriate item behavior to run, such as restoring health for a healing item.

### 💡 Abstraction

Abstract classes and methods are intended to expose actions such as attacks while keeping their detailed damage calculations and fainting logic inside the implementation.

### 🛠️ Additional Java Concepts

- **Methods:** Organize actions such as attacking and receiving damage.
- **Exception handling:** Handle invalid actions, missing files, and other runtime errors without abruptly ending the game.
- **Collections:** Use structures such as `ArrayList<LeMon>` and `ArrayList<Item>` to manage the player's party and inventory.

## ‧₊˚ ┊ Getting Started

### Requirements

- A Java Development Kit (JDK) compatible with the project.
- An editor or IDE with Java support.
- The game's source files and required assets.

### Obtain the Project

Download the ZIP from the [project repository](https://github.com/altheakayelava-debug/LeMon-OOP-Final_Project), or clone it:

```bash
git clone https://github.com/altheakayelava-debug/LeMon-OOP-Final_Project.git
cd LeMon-OOP-Final_Project
```

**Launch instructions:** 
### Compile and Run

Open a terminal in the project's source folder, where the `.java` files are located.

Compile the Java source files using UTF-8 encoding:

```bash
javac -encoding UTF-8 -d out *.java
```

Launch the game in graphical mode:

```bash
java -cp out Main --gui
```

## ‧₊˚ ┊ Project Limitation

**Saving is restricted to designated safe locations.** Players must reach a checkpoint to save their progress while exploring the labyrinth.

## ‧₊˚ ┊ Contributors

| Member | GitHub | Responsibilities |
| --- | --- | --- |
| Jose Lorenzo L. Aguila | [JoseAguila-Git](https://github.com/JoseAguila-Git) | Lead Developer; Research Paper Editing and Revision |
| Lheo Anthony S. Gonzales | [Axle713](https://github.com/Axle713) | Project Leader; Assets Creator; Lead Story Writer; Designer; Assistant Developer; Research Paper Editing and Revision |
| Althea Kaye E. Lava | [altheakayelava-debug](https://github.com/altheakayelava-debug) | Documentation; Story Writer; Assets Creator; Designer; Assistant Developer; Research Paper Editing and Revision |

## ‧₊˚ ┊ Music Credits

The following credits were supplied by the team. Exact track titles and license or permission details remain to be confirmed.

| Game Section | Artist / Credit Supplied | Source |
| --- | --- | --- |
| Labyrinth Theme | Cleyton Kauffman | [SoundCloud](https://soundcloud.com/cleytonkauffman) |
| Pause Menu | YannZ | [itch.io](https://yannz41.itch.io) · [Spotify](https://open.spotify.com/intl-it/artist/76CUcHd0t0XViSm9YBbHBw) |
| Phase 1 | Purple Cat - artist spelling and track title to be confirmed | Source link to be added |
| Susie? | Credit supplied: cynicmusic.com / pixelsphere.org; exact artist and track title to be confirmed | [Cynic Music](https://cynicmusic.com) · [Pixelsphere](https://pixelsphere.org) |

**YannZ contact:** yziango@gmail.com

Music credits identify the supplied creators and sources. No ownership of the credited music is claimed, and this README does not grant permission to reuse those tracks.

## ‧₊˚ ┊ Acknowledgment

We thank our instructor, **Ms. Fatima Marie P. Agdon, MSCS**, for her guidance and support throughout the project. We also acknowledge the artists and creators whose work contributes to the game's atmosphere, and our teammates for their work on development, storytelling, assets, design, and documentation.

---

Developed by **Team Lemon** for **OOP 101 - Object-Oriented Programming**.
