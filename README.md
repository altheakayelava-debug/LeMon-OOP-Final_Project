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

The adventure follows Susie through four phases, with branching choices that lead to different endings.

> **Spoiler Warning:** The flow below reveals major story events, choices, and endings.

<details>
<summary>View the complete game flow</summary>

### Main Menu — `Main.java`

- Play Phase 1 — The Invitation
- Play Phase 2 — The First Floor
- Play both phases — Phases 1 and 2
- Run the tests
- Exit
- Play Phase 3 — The Crossroads
- Play Phase 4 — The Last Room
- Play all four phases

### Phase 1: The Invitation — `PhaseOne.java`

Susie is introduced to the Gearson Company, visits Hans’s office, and receives his offer.

```text
Accept Hans’s offer?
├── Decline
│   └── Secret Ending 1 — Decline Hans’s Offer
│       └── Return to Main Menu
└── Accept
    └── Continue to Phase 2
```

### Phase 2: The First Floor — `PhaseTwo.java`

```text
Arrive outside the labyrinth
    ↓
Mya joins the party
    ↓
Receive Lemon Candy and save an entrance checkpoint
    ↓
Enter the first corridor
    ↓
Complete the tutorial battle against a Bat
    ↓
Discover a locked stone gate with a crown-shaped slot
    ↓
Explore the left path and encounter the Worm and Ghoul
    ↓
Reach the Guardian’s Antechamber checkpoint
    ↓
Enter the Guardian’s Chamber
    ↓
Throw a stone at the stalactite
    ↓
Battle and defeat the Crowned Guardian
    ↓
Obtain the Crown and Guardian’s Crumb
    ↓
Return to the stone gate and open it using the Crown
    ↓
Descend the stairs and meet the strange man
    ↓
Hear his warning: “Don’t turn left.”
    ↓
Continue to Phase 3
```

### Phase 3: The Crossroads — `PhaseThree.java`

Susie reaches the second floor and must choose **LEFT** or **RIGHT** at four crossroads.

```text
Which route was taken?
├── LEFT → LEFT → LEFT → LEFT
│   └── Ending 2 — The Yellow King
│       └── Return to Main Menu
│
├── Mixed LEFT and RIGHT choices
│   └── Discover the labyrinth’s spatial illusion
│       └── Return to the first crossroad and try again
│
└── RIGHT → RIGHT → RIGHT → RIGHT
    └── Continue to Phase 4
```

### Phase 4: The Last Room — `PhaseFour.java`

```text
Open the last gate and enter the room
    ↓
Receive a Friendship Cookie
    ↓
Heal the party and save a checkpoint
    ↓
Approach the huge chest
    ↓
Battle and defeat the Mimic
    ↓
Obtain the Ancient Scroll and Mimic’s Treasure Potion
    ↓
What does Susie do with the scroll?
├── Leave it
│   ↓
│   Leave the labyrinth
│   ↓
│   Return to Gearson Company and report
│   ↓
│   True Ending
│
└── Bring it
    ↓
    The gate turns yellow
    ↓
    Touch the gate and enter a replica room
    ↓
    Encounter the false Susie
    ↓
    Battle Susie?
    ↓
    Susie is replaced and the King is freed
    ↓
    Ending 3 — Susie?

    ↓
Return to Main Menu
    ↓
Exit
    ↓
Display a closing message and close the program
```

</details>

## ‧₊˚ ┊ Proposed Class Design

The following classes describe the design implemented in the LeMon Java source code. The table lists selected attributes and methods.

| Class | Purpose | Main Attributes | Main Methods |
| --- | --- | --- | --- |
| `Player` | Represents Susie and manages her party, storage, inventory, location, and checkpoint. | `name`, `party`, `storage`, `bag`, `location`, `lastCheckpoint` | `addLeMon()`, `swapWithStorage()`, `addItem()`, `useItem()`, `viewLeMon()`, `viewBag()`, `move()`, `reachCheckpoint()`, `returnToCheckpoint()` |
| `LeMon` | Represents a monster and manages its combat information. | `name`, `type`, `maxHp`, `hp`, `speed`, `attackBoost`, `moves` | `attack()`, `takeDamage()`, `heal()`, `isFainted()`, `addMove()`, `getMove()`, `isFasterThan()`, `copy()` |
| `Battle` | Manages combat actions, turn order, enemy responses, and battle results. | `player`, `playerLeMon`, `opponentLeMon`, `reward`, `turn`, `state`, `mustSwitch` | `startBattle()`, `useMove()`, `useItem()`, `switchLeMon()`, `executeTurn()`, `checkWinner()`, `isOver()` |
| `Move` | Represents an attack and calculates damage using power, type effectiveness, and attack boost. | `name`, `type`, `power` | `use()`, `getName()`, `getType()`, `getPower()` |
| `HealMove` | Extends `Move` to heal the user instead of damaging the opponent. | Uses inherited move information. | Overrides `use()` |
| `Item` *(abstract)* | Defines shared item information and the contract for using an item. | `name`, `description` | Abstract `use()`, `canUseOn()`, `getName()`, `getDescription()` |
| `HealingItem` | Extends `Item` to restore HP to an injured, non-fainted LeMon. | `healAmount` | Overrides `use()` and `canUseOn()` |
| `ReviveItem` | Extends `Item` to revive a fainted LeMon. | `fraction` | Overrides `use()` and `canUseOn()` |
| `BattleItem` | Extends `Item` to change a LeMon's attack multiplier. | `multiplier` | Overrides `use()` |
| `KeyItem` | Extends `Item` to represent story keys, including the Crown and Ancient Scroll. | `doorId` | Overrides `use()` and `canUseOn()`; provides `getDoorId()` |
| `Items` | Provides named healing-item factories and inventory helpers. | Item-name constants, healing constants, `NAMES`, `HEALS` | `lemonCandy()`, `lemonTea()`, `create()`, `bagIndex()`, `owns()`, `bagLabels()` |
| `Checkpoint` | Stores a snapshot of the player's location, party, storage, and inventory. | `location`, `party`, `storage`, `bag` | `getLocation()`, `getParty()`, `getStorage()`, `getBag()` |
| `Main` | Starts the application and controls the main-menu loop. | No instance attributes. | `main()` |
| `PhaseOne` | Presents the invitation story and Hans's offer. | No instance attributes. | `play()` |
| `PhaseTwo` | Handles first-floor exploration, encounters, and the Guardian battle. | No instance attributes. | `play()` |
| `PhaseThree` | Handles crossroads choices and determines whether the story continues to Phase 4. | No instance attributes. | `play()` |
| `PhaseFour` | Handles the last room, Mimic battle, scroll decision, and final endings. | No instance attributes. | `play()` |

### Presentation Interface

| Type | Purpose | Selected Methods |
| --- | --- | --- |
| `View` *(interface)* | Defines common input and display operations. | `readLine()`, `choose()`, `mainMenu()`, `narrate()`, `say()`, `message()`, `close()` |
| `ConsoleView` | Implements `View` for console interaction. | Implements the input and display operations defined by `View`. |
| `SwingView` | Implements `View` for the Swing graphical interface. | Implements the input and display operations defined by `View`. |
| `Console` | Delegates story input and output to the selected `View`. | `enableGui()`, `useConsole()`, `choose()`, `narrate()`, `say()`, `message()` |

### Supporting Types

| Type | Purpose |
| --- | --- |
| `BattlePanel` | Displays the graphical battle interface. |
| `StoryPanel` | Displays graphical story scenes and dialogue. |
| `Assets` | Supports loading game assets. |
| `Type` *(enum)* | Defines combat types and calculates effectiveness through `multiplierAgainst()`. |
| `InvalidMoveException` | Extends `Exception` to report invalid move selections and item-use requests. |
| `Tests` | Provides built-in tests through `runAll()`. |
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
| <img src="assets/jose.png" alt="Jose's portrait" width="150"><br>Jose Lorenzo L. Aguila | [JoseAguila-Git](https://github.com/JoseAguila-Git) | Lead Developer; Research Paper Editing and Revision |
| <img src="assets/lheo.png" alt="Lheo's portrait" width="150"><br>Lheo Anthony S. Gonzales | [Axle713](https://github.com/Axle713) | Project Leader; Assets Creator; Lead Story Writer; Designer; Assistant Developer; Research Paper Editing and Revision |
| <img src="assets/lava.png" alt="Althea's portrait" width="150"><br>Althea Kaye E. Lava | [altheakayelava-debug](https://github.com/altheakayelava-debug) | Documentation; Story Writer; Assets Creator; Designer; Assistant Developer; Research Paper Editing and Revision |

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
