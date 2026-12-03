<p align="center">
  <img src="assets/logo.jpg" alt="LEMon game logo" width="100%">
</p>

<h1 align="center">LEMon: Labyrinth Explorers Monsters</h1>

<p align="center">
  A Java adventure combining visual novel storytelling, labyrinth exploration, puzzles, and turn-based monster battles.
</p>

<p align="center">
  <strong>Developed by Team Lemon</strong> · OOP 101 — Object-Oriented Programming
</p>

---

## Overview

**LEMon** follows **Susie** as she enters an unfamiliar labyrinth in search of treasure and lost history. Along the way, she encounters LEMon, solves puzzles, explores mysterious places, and makes choices that shape her journey.

The game is designed as a short, single-player adventure and a practical application of Java and object-oriented programming.

## Game Information

| Detail | Information |
| --- | --- |
| Title | LEMon: Labyrinth Explorers Monsters |
| Genre | RPG / Visual Novel / Adventure |
| Programming language | Java |
| Interface | Java Swing |
| Gameplay | Single-player |
| Developer | Team Lemon |
| Course | OOP 101 — Object-Oriented Programming |

> **Project status:** COMPLETED

## Game Features

- **Labyrinth exploration** — Choose paths and discover new areas.
- **Visual novel storytelling** — Follow the story through dialogue, character sprites, and scene backgrounds.
- **Interactive dialogue** — Make choices during selected conversations.
- **Turn-based battles** — Fight opponents using LEMon and their moves.
- **Type system** — Use type strengths and weaknesses when choosing attacks.
- **Party and inventory management** — Manage LEMon, storage, and items.

## Game Screenshots

| Main Menu | 
| :---: | 
| ![Main Menu](assets/screenshot/main-menu.jpg) | 

| Story / Dialogue |
| :---: |
| ![Story Dialogue](assets/screenshot/story-dialogue.jpg) |

| Exploration | 
| :---: | 
| ![Exploration](assets/screenshot/exploration.jpg) |

| Battle |
| :---: |
| ![Battle](assets/screenshot/battle.jpg) |

| Inventory |
| :---: |
| ![Inventory](assets/screenshot/inventory.jpg) |

## Getting Started

### Requirements

Before running the game, make sure you have:

- Java Development Kit (JDK) 21 or a compatible version.
- A terminal or command prompt.
- The project source files and required assets.

Check your installed Java version with:

```bash
java -version
javac -version
```

### Download the Project

Clone the repository:

```bash
git clone https://github.com/altheakayelava-debug/LeMon-OOP-Final_Project.git
cd LeMon-OOP-Final_Project
```

Alternatively, download the repository as a ZIP file from GitHub and extract it.

### Compile the Game

Open a terminal in the directory containing the `.java` source files.

```bash
javac -encoding UTF-8 -d out *.java
```

> If the Java source files are stored in a separate folder, move into that folder first or update the command to match the project's directory structure.

### Run the Game

To launch the graphical version:

```bash
java -cp out Main --gui
```


## Navigation and Controls

The game supports both mouse and keyboard input. However, **using the mouse cursor is highly recommended** for the best gameplay experience.

The game's interface is primarily designed around a point-and-click navigation system, allowing players to interact with menus, buttons, dialogue, and other in-game elements directly through the screen.

- **Recommended Input:** Mouse Cursor (Point and Click)
- **Alternative Input:** Keyboard
- **Navigation:** Click on on-screen buttons and interactive elements.

For the intended gameplay experience, we recommend using the mouse cursor as the primary method of interaction.

### Loading Progress

The game does not feature a manual save system. Instead, players can load specific phases of the game through the available loading options on the title screen.

Each loading option allows players to start or revisit a particular phase without requiring a previous save file.


## Story and Endings

The adventure follows Susie through four phases:

1. **The Invitation** — Susie receives an offer from Hans.
2. **The First Floor** — Susie enters the labyrinth, meets Mya, and faces the first challenges.
3. **The Crossroads** — Susie makes a series of route choices.
4. **The Last Room** — Susie reaches the final room and faces a decision involving an ancient scroll.

The story includes branching choices and multiple endings.

<details>
<summary><strong>Show the complete game flow (spoilers)</strong></summary>

### Phase 1 — The Invitation

Susie is introduced to the Gearson Company, visits Hans's office, and receives his offer. Declining the offer leads to a secret ending; accepting it continues the adventure.

### Phase 2 — The First Floor

Susie arrives outside the labyrinth, Mya joins the party, and the player receives an initial item and checkpoint. The player completes a tutorial battle, explores the first floor, solves the challenge involving the Crowned Guardian, obtains the Crown, and opens the stone gate.

### Phase 3 — The Crossroads

Susie reaches the second floor and makes four LEFT-or-RIGHT choices. Choosing LEFT at every crossroads leads to the Yellow King ending. Mixed choices reveal a spatial illusion and return the player to the first crossroads. Choosing RIGHT at every crossroads allows the story to continue.

### Phase 4 — The Last Room

Susie enters the final room, receives an item and checkpoint, and faces the Mimic. After obtaining the Ancient Scroll, the player chooses whether to leave it or take it. The decision determines the final outcome.

</details>

## Technologies and Object-Oriented Programming

The project demonstrates Java programming and object-oriented design through its game systems.

- **Classes and objects** — Represent the player, LEMon, items, battles, and game phases.
- **Encapsulation** — Manage object data through controlled methods.
- **Inheritance** — Share common item behavior through an item hierarchy.
- **Polymorphism** — Allow different item types to implement their own `use()` behavior.
- **Abstraction** — Define common behavior through abstract classes and interfaces.
- **Collections** — Storage, and inventory.
- **Exception handling** — Handle invalid actions and runtime errors.
**Phase Loading** — Allows players to start or revisit specific game phases directly from the title screen without a manual save system.
  
### Technologies Used

- Java
- Java Swing
- Git and GitHub

## Documentation

More detailed project documentation can be added here as separate files.

| Document | Description |
| --- | --- |
| [Game Flow](docs/GAME_FLOW.md) | Detailed story progression, choices, and endings. |
| [Class Design](docs/CLASS_DESIGN.md) | Main classes, attributes, methods, and relationships. |
| [OOP Concepts](docs/OOP_CONCEPTS.md) | Explanation of the OOP concepts demonstrated in the project. |
| [Story Inspiration](docs/STORY_INSPIRATION.md) | Additional information about the game's creative influences. |


## Story Inspiration

The game's story was heavily inspired by **“Finding the World That Doesn't Exist” by Wifies**, particularly its concept of a cognitive hazard: the idea that discovering something that should not be perceived can affect the person who encounters it.

**[REDACTED]** and the warning about the crossroads also influenced the game's atmosphere and story direction. LEMon develops these inspirations into its own setting, characters, events, and interpretation of **[REDACTED]**.

This section acknowledges creative inspiration; it does not imply ownership of the original work or its concepts.

## Contributors

<p align="center">
  <img src="assets/jose.png" alt="Jose's portrait" width="150">
  <br>
  <strong>Jose Lorenzo L. Aguila</strong>
  <br>
  <a href="https://github.com/JoseAguila-Git">JoseAguila-Git</a>
  <br>
  Lead Developer
</p>

<p align="center">
  <img src="assets/lheo.png" alt="Lheo's portrait" width="150">
  <br>
  <strong>Lheo Anthony S. Gonzales</strong>
  <br>
  <a href="https://github.com/Axle713">Axle713</a>
  <br>
  Project Leader; Lead Story Writer; Designer
</p>

<p align="center">
  <img src="assets/lava.png" alt="Althea's portrait" width="150">
  <br>
  <strong>Althea Kaye E. Lava</strong>
  <br>
  <a href="https://github.com/altheakayelava-debug">altheakayelava-debug</a>
  <br>
  Story Writer; Assets Creator; Designer; Debugger
</p>

## Music Credits

The following credits were supplied by the team. Confirm the exact track titles, artist spellings, and license or permission details before the final release.

| Game Section | Artist / Credit Supplied | Source |
| --- | --- | --- |
| Labyrinth Theme | Cleyton Kauffman | [SoundCloud](https://soundcloud.com/cleytonkauffman) |
| Phase 1 | Purple Cat | [Opengameart](https://opengameart.org/)  |
| Susie? |cynicmusic.com / pixelsphere.org  | [Cynic Music](https://cynicmusic.com) · [Pixelsphere](https://pixelsphere.org) |


Music credits identify the supplied creators and sources. Team Lemon does not claim ownership of credited music. Credit information alone does not grant permission to reuse a track; follow the applicable license or obtain permission where required.

*Additional Credit Notice:* Some music used in the game was obtained from [OpenGameArt](https://opengameart.org/), a platform where creators share their work, including music available for free use under specified terms. Some creators do not wish to receive individual attribution. We respect their preferences and acknowledge the platform as one of our music sources. All music remains subject to its respective licensing terms and usage conditions.

*Licensing Notice:* Not all music available on OpenGameArt is free to use without restrictions. Individual tracks may have different licenses, attribution requirements, and usage conditions. Users should check the applicable license for each track before reusing or redistributing it.

## Acknowledgments

We thank our instructor, **Ms. Fatima Marie P. Agdon, MSCS**, for her guidance and support throughout the project. We also acknowledge the artists and creators whose work contributes to the game's atmosphere, and our teammates for their contributions to development, storytelling, assets, design, and documentation.


## Development Tools and Technologies

The following tools were utilized throughout the development process to assist with implementation, coding, research, and documentation.

- **Codex** – AI-assisted software development and code implementation.
- **OpenCode** – AI-assisted coding and development workflow.
- **ChatGPT** – AI-assisted research, documentation, brainstorming, and development support.

---

<p align="center">
  Developed with care by <strong>Team Lemon</strong>
  <br>
  OOP 101 — Object-Oriented Programming
</p>


<div align="center">

## Thank You for Visiting!

Thank you for taking the time to explore our repository. We hope you enjoyed learning about our project!

<img src="assets/shu.jpg" alt="Shu" width="250">

### And always remember Shu's words.
### 🌾 Welcome to the Ricefields! 🌾 

</div>
