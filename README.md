```{=html}
<p align="center">
```
`<img src="assets/logo.jpg" alt="LEMon game logo" width="320">`{=html}
```{=html}
</p>
```
```{=html}
<h1 align="center">
```
LEMon: Labyrinth Explorers Monsters
```{=html}
</h1>
```
```{=html}
<p align="center">
```
A Java adventure combining visual novel storytelling, labyrinth
exploration, puzzles, and turn-based monster battles.
```{=html}
</p>
```
```{=html}
<p align="center">
```
`<strong>`{=html}Developed by Team Lemon`</strong>`{=html} · OOP 101 ---
Object-Oriented Programming
```{=html}
</p>
```

------------------------------------------------------------------------

## Overview

**LEMon** follows **Susie** as she enters an unfamiliar labyrinth in
search of treasure and lost history. Along the way, she encounters
LEMon, solves puzzles, explores mysterious places, and makes choices
that shape her journey.

The game is designed as a short, single-player adventure and a practical
application of Java and object-oriented programming.

## Game Information

  Detail                 Information
  ---------------------- -----------------------------------------
  Title                  LEMon: Labyrinth Explorers Monsters
  Genre                  RPG / Visual Novel / Adventure
  Programming language   Java
  Interface              Java Swing and console
  Gameplay               Single-player
  Developer              Team Lemon
  Course                 OOP 101 --- Object-Oriented Programming

> **Project status:** \[Add status here --- for example: Completed, In
> development, or Prototype.\]

## Game Features

-   **Labyrinth exploration** --- Choose paths and discover new areas.
-   **Visual novel storytelling** --- Follow the story through dialogue,
    character sprites, and scene backgrounds.
-   **Interactive dialogue** --- Make choices during selected
    conversations.
-   **Turn-based battles** --- Fight opponents using LEMon and their
    moves.
-   **Type system** --- Use type strengths and weaknesses when choosing
    attacks.
-   **Party and inventory management** --- Manage LEMon, storage, and
    items.
-   **Puzzles** --- Solve challenges involving routes, memory, levers,
    and locked doors.
-   **Checkpoint saving** --- Save progress at designated safe locations
    and return to a checkpoint.

## Screenshots

Add screenshots of the actual game in the placeholders below. Save the
images in the `assets/screenshots/` folder, then replace each
placeholder path with the correct filename.

  ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  Main Menu                                                                        Story / Dialogue
  -------------------------------------------------------------------------------- ------------------------------------------------------------------------------------------
  `<!-- Replace with: ![Main menu](assets/screenshots/main-menu.png) -->`{=html}   `<!-- Replace with: ![Story dialogue](assets/screenshots/story-dialogue.png) -->`{=html}
  **\[Add main menu screenshot\]**                                                 **\[Add story/dialogue screenshot\]**

  ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  ---------------------------------------------------------------------------------------------------------------------------------------------------------------
  Exploration                                                                          Battle
  ------------------------------------------------------------------------------------ --------------------------------------------------------------------------
  `<!-- Replace with: ![Exploration](assets/screenshots/exploration.png) -->`{=html}   `<!-- Replace with: ![Battle](assets/screenshots/battle.png) -->`{=html}
  **\[Add exploration screenshot\]**                                                   **\[Add battle screenshot\]**

  ---------------------------------------------------------------------------------------------------------------------------------------------------------------

  -----------------------------------------------------------------------------------------------------------------------------------------------------------
  Inventory                                                                        Puzzle
  -------------------------------------------------------------------------------- --------------------------------------------------------------------------
  `<!-- Replace with: ![Inventory](assets/screenshots/inventory.png) -->`{=html}   `<!-- Replace with: ![Puzzle](assets/screenshots/puzzle.png) -->`{=html}
  **\[Add inventory screenshot\]**                                                 **\[Add puzzle screenshot\]**

  -----------------------------------------------------------------------------------------------------------------------------------------------------------

## Getting Started

### Requirements

Before running the game, make sure you have:

-   Java Development Kit (JDK) **\[insert required version\]** or a
    compatible version.
-   A terminal or command prompt.
-   The project source files and required assets.

Check your installed Java version with:

``` bash
java -version
javac -version
```

### Download the Project

Clone the repository:

``` bash
git clone https://github.com/altheakayelava-debug/LeMon-OOP-Final_Project.git
cd LeMon-OOP-Final_Project
```

Alternatively, download the repository as a ZIP file from GitHub and
extract it.

### Compile the Game

Open a terminal in the directory containing the `.java` source files.

``` bash
javac -encoding UTF-8 -d out *.java
```

> If the Java source files are stored in a separate folder, move into
> that folder first or update the command to match the project's
> directory structure.

### Run the Game

To launch the graphical version:

``` bash
java -cp out Main --gui
```

> **Optional:** \[Add instructions for launching the console version, if
> supported.\]

## Controls and Gameplay

Add the controls and instructions used in the current game build. Update
this section to match the actual keys and buttons.

  Action                 Control
  ---------------------- ----------------------
  Navigate menus         \[Add key / button\]
  Select an option       \[Add key / button\]
  Advance dialogue       \[Add key / button\]
  Choose a battle move   \[Add key / button\]
  Open the inventory     \[Add key / button\]
  Return / go back       \[Add key / button\]

### Saving Progress

Progress can be saved at designated safe locations. Reach a checkpoint
to save, then use the game's available checkpoint option to continue
from that point.

> \[Add any additional details about how saving and loading work in the
> current build.\]

## Story and Endings

The adventure follows Susie through four phases:

1.  **The Invitation** --- Susie receives an offer from Hans.
2.  **The First Floor** --- Susie enters the labyrinth, meets Mya, and
    faces the first challenges.
3.  **The Crossroads** --- Susie makes a series of route choices.
4.  **The Last Room** --- Susie reaches the final room and faces a
    decision involving an ancient scroll.

The story includes branching choices and multiple endings.

```{=html}
<details>
```
```{=html}
<summary>
```
`<strong>`{=html}Show the complete game flow
(spoilers)`</strong>`{=html}
```{=html}
</summary>
```
### Phase 1 --- The Invitation

Susie is introduced to the Gearson Company, visits Hans's office, and
receives his offer. Declining the offer leads to a secret ending;
accepting it continues the adventure.

### Phase 2 --- The First Floor

Susie arrives outside the labyrinth, Mya joins the party, and the player
receives an initial item and checkpoint. The player completes a tutorial
battle, explores the first floor, solves the challenge involving the
Crowned Guardian, obtains the Crown, and opens the stone gate.

### Phase 3 --- The Crossroads

Susie reaches the second floor and makes four LEFT-or-RIGHT choices.
Choosing LEFT at every crossroads leads to the Yellow King ending. Mixed
choices reveal a spatial illusion and return the player to the first
crossroads. Choosing RIGHT at every crossroads allows the story to
continue.

### Phase 4 --- The Last Room

Susie enters the final room, receives an item and checkpoint, and faces
the Mimic. After obtaining the Ancient Scroll, the player chooses
whether to leave it or take it. The decision determines the final
outcome.

```{=html}
</details>
```
## Technologies and Object-Oriented Programming

The project demonstrates Java programming and object-oriented design
through its game systems.

-   **Classes and objects** --- Represent the player, LEMon, items,
    battles, and game phases.
-   **Encapsulation** --- Manage object data through controlled methods.
-   **Inheritance** --- Share common item behavior through an item
    hierarchy.
-   **Polymorphism** --- Allow different item types to implement their
    own `use()` behavior.
-   **Abstraction** --- Define common behavior through abstract classes
    and interfaces.
-   **Collections** --- Manage parties, storage, and inventory.
-   **Exception handling** --- Handle invalid actions and runtime
    errors.

### Technologies Used

-   Java
-   Java Swing
-   Git and GitHub **\[confirm tools used by the team\]**

## Documentation

More detailed project documentation can be added here as separate files.

  -----------------------------------------------------------------------------
  Document                                  Description
  ----------------------------------------- -----------------------------------
  [Game Flow](docs/GAME_FLOW.md)            Detailed story progression,
                                            choices, and endings.

  [Class Design](docs/CLASS_DESIGN.md)      Main classes, attributes, methods,
                                            and relationships.

  [OOP Concepts](docs/OOP_CONCEPTS.md)      Explanation of the OOP concepts
                                            demonstrated in the project.

  [Story                                    Additional information about the
  Inspiration](docs/STORY_INSPIRATION.md)   game's creative influences.
  -----------------------------------------------------------------------------

> **Team note:** Create these files in the `docs/` folder or update the
> links to match the documentation files that actually exist. Remove any
> link that is not being used.

## Known Limitations

-   Saving is restricted to designated safe locations. Players must
    reach a checkpoint to save their progress.

Add any other known bugs, incomplete features, or compatibility
limitations here:

-   \[Add known issue or limitation.\]
-   \[Add known issue or limitation.\]

## Story Inspiration

The game's story was heavily inspired by **"Finding the World That
Doesn't Exist" by Wifies**, particularly its concept of a cognitive
hazard: the idea that discovering something that should not be perceived
can affect the person who encounters it.

The Yellow King and the warning about the crossroads also influenced the
game's atmosphere and story direction. LEMon develops these inspirations
into its own setting, characters, events, and interpretation of the
Yellow King.

This section acknowledges creative inspiration; it does not imply
ownership of the original work or its concepts.

## Contributors

```{=html}
<p align="center">
```
`<img src="assets/jose.png" alt="Jose's portrait" width="150">`{=html}
`<br>`{=html} `<strong>`{=html}Jose Lorenzo L. Aguila`</strong>`{=html}
`<br>`{=html}
`<a href="https://github.com/JoseAguila-Git">`{=html}JoseAguila-Git`</a>`{=html}
`<br>`{=html} Lead Developer; Research Paper Editing and Revision
```{=html}
</p>
```
```{=html}
<p align="center">
```
`<img src="assets/lheo.png" alt="Lheo's portrait" width="150">`{=html}
`<br>`{=html} `<strong>`{=html}Lheo Anthony S.
Gonzales`</strong>`{=html} `<br>`{=html}
`<a href="https://github.com/Axle713">`{=html}Axle713`</a>`{=html}
`<br>`{=html} Project Leader; Assets Creator; Lead Story Writer;
Designer; Assistant Developer; Research Paper Editing and Revision
```{=html}
</p>
```
```{=html}
<p align="center">
```
`<img src="assets/lava.png" alt="Althea's portrait" width="150">`{=html}
`<br>`{=html} `<strong>`{=html}Althea Kaye E. Lava`</strong>`{=html}
`<br>`{=html}
`<a href="https://github.com/altheakayelava-debug">`{=html}altheakayelava-debug`</a>`{=html}
`<br>`{=html} Documentation; Story Writer; Assets Creator; Designer;
Assistant Developer; Research Paper Editing and Revision
```{=html}
</p>
```
## Music Credits

The following credits were supplied by the team. Confirm the exact track
titles, artist spellings, and license or permission details before the
final release.

  ---------------------------------------------------------------------------------------------------------------------------
  Game Section            Artist / Credit         Source
                          Supplied                
  ----------------------- ----------------------- ---------------------------------------------------------------------------
  Labyrinth Theme         Cleyton Kauffman        [SoundCloud](https://soundcloud.com/cleytonkauffman)

  Pause Menu              YannZ                   [itch.io](https://yannz41.itch.io) ·
                                                  [Spotify](https://open.spotify.com/intl-it/artist/76CUcHd0t0XViSm9YBbHBw)

  Phase 1                 Purple Cat --- confirm  \[Add source link\]
                          artist spelling and     
                          track title             

  Susie?                  Credit supplied:        [Cynic Music](https://cynicmusic.com) ·
                          cynicmusic.com /        [Pixelsphere](https://pixelsphere.org)
                          pixelsphere.org ---     
                          confirm exact artist    
                          and track title         
  ---------------------------------------------------------------------------------------------------------------------------

**YannZ contact supplied by the team:** yziango@gmail.com

Music credits identify the supplied creators and sources. Team Lemon
does not claim ownership of credited music. Credit information alone
does not grant permission to reuse a track; follow the applicable
license or obtain permission where required.

## Acknowledgments

We thank our instructor, **Ms. Fatima Marie P. Agdon, MSCS**, for her
guidance and support throughout the project. We also acknowledge the
artists and creators whose work contributes to the game's atmosphere,
and our teammates for their contributions to development, storytelling,
assets, design, and documentation.

------------------------------------------------------------------------

```{=html}
<p align="center">
```
Developed with care by `<strong>`{=html}Team Lemon`</strong>`{=html}
`<br>`{=html} OOP 101 --- Object-Oriented Programming
```{=html}
</p>
```
