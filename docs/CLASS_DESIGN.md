# Class Designs - LeMon: Labyrinth Explorers Monsters

---

## Package Structure

```text
lemon-final-polishing/
├── Main.java                 # Entry point, menu loop
├── LeMon.java                # Monster entity + factory methods
├── Battle.java               # Battle logic & state machine
├── Player.java               # Player character & party management
├── Console.java              # Facade for View abstraction
├── View.java                 # Interface (backend abstraction)
├── ConsoleView.java          # Text-mode backend
├── SwingView.java            # GUI backend
├── StoryPanel.java           # Story rendering + music
├── BattlePanel.java          # Battle overlay rendering
├── Assets.java               # Resource loading (images, audio)
├── ArtDims.java              # Scaled dimension utilities
├── PhaseOne.java             # Phase 1 story
├── PhaseTwo.java             # Phase 2 story
├── PhaseThree.java           # Phase 3 story
├── PhaseFour.java            # Phase 4 story
├── Move.java                 # Base move class
├── HealMove.java             # Healing move subclass
├── Type.java                 # Element type enum + multipliers
├── Item.java                 # Abstract item base
├── HealingItem.java          # Healing item
├── BattleItem.java           # Battle-only attack boost
├── KeyItem.java              # Key/progression item
├── ReviveItem.java           # Revive fainted LeMon
├── Items.java                # Item catalog (constants)
├── Checkpoint.java           # Save state (deep copies)
├── InvalidMoveException.java # Custom exception
└── Tests.java                # Unit tests
```

---

## Class Diagrams

These diagrams provide a simplified overview of the main class relationships in LeMon.

### 1. Core Entity Structure

```mermaid
classDiagram
    LeMon <|-- Player
    LeMon --> Move
    Player --> Item
```

### 2. Item Structure

```mermaid
classDiagram
    Item <|-- HealingItem
    Item <|-- BattleItem
    Item <|-- KeyItem
    Item <|-- ReviveItem
```

### 3. View Structure

```mermaid
classDiagram
    View <|.. ConsoleView
    View <|.. SwingView
    Console --> View
```



---

## Class Responsibilities

### Main.java
- **Entry point** (`public static void main(String[])`)
- Parses `--console` / `--gui` flags
- Runs main menu loop (1–6 options + Run Tests)
- Delegates to `PhaseOne`..`PhaseFour` based on choice
- Handles `Exception` from story phases

### LeMon.java
- **Monster entity** with stats, type, moves, and HP
- **Factory methods** for all game monsters:
  - `mya()` — LIGHT, 120 HP, speed 80
  - `bat()` — DARK, 50 HP, speed 60
  - `worm()` — GROUND, 100 HP, speed 40
  - `ghoul()` — UNDEAD, 150 HP, speed 50
  - `guardian()` — ROCK, **2000 max HP**, starts at 1000 via `takeDamage(1000)`
  - `mimic()` — DARK, 500 HP, speed 70
  - `susieQuestion()` — UNDEAD, 999 HP, speed 100 (unwinnable)
- Battle operations: `takeDamage()`, `heal()`, `attackBoost`, `copy()`

### Battle.java
- **Turn-based battle engine** with state machine
- **State**: `ONGOING`, `WON`, `LOST`
- Turn order determined by `speed` comparison
- Core methods:
  - `useMove(move, user, target)` — damage calculation + type multiplier
  - `useItem(item, target)` — item usage
  - `switchLeMon()` — switching costs a turn
  - `executeTurn()` — executes one full turn
  - `checkWinner()` — handles fainting and battle results
- **Banner callbacks** (`Consumer<String>`):
  - `onPlayerMove`, `onOpponentMove`, `onPlayerItem`
  - `onFainted`, `onBattleEnd`
- Records `lastPlayerMoveName`, `lastOpponentMoveName`
- Reward: `Item reward` (e.g., Lemon Tea)
- Defeat → `player.returnToCheckpoint()`

### Player.java
- **Party management** (maximum 2 active LeMons)
- **Storage** for additional LeMons
- **Bag** (maximum 8 items from `Items` catalog)
- **Checkpoint system**: `reachCheckpoint()`, `returnToCheckpoint()`, `healAll()`, `resetAllBoosts()`
- `useItem(Item, LeMon)` throws `InvalidMoveException`

### Console.java
- **Static facade** over the `View` interface
- **Text polishing**: `TYPO_FIXES` map and `PROTECTED_DISPLAY_LINES` set
- `polishForDisplay(String)` — normalizes quotes and hyphens and removes Markdown
- Delegates all input/output operations to the selected `View` implementation
- Methods include `choose()`, `pause()`, `scene()`, `narrate()`, `say()`, `battleStart()`, and `battleEnd()`

### View.java (Interface)
- **Backend abstraction** for console and GUI implementations
- Defines methods for input, menus, banners, scenes, dialogue, battle overlays, bag display, and closing
- Allows the game logic to remain independent of its presentation backend

### ConsoleView.java
- **Text backend** — wraps `System.in` and `System.out`
- Word-wrapping at 78 characters (68 text + 6 indent)
- Groups consecutive `say()` lines from the same speaker
- Implements all `View` methods as console output

### SwingView.java
- **GUI backend** — `JFrame` + `StoryPanel` + `JLayeredPane`
- **Main menu**: `main-menu.png` art with `ImageHotspot` click regions
- Music: `Clip` for `main-menu.wav`, with frame-accurate pause/resume
- Fullscreen toggle (F11 / top-right icon)
- Delegates story and battle rendering to `StoryPanel` and `BattlePanel`

### StoryPanel.java
- **Story rendering** — backgrounds, portraits, and text boxes
- **Pagination** with typing effect (`visibleChars`)
- **Music management**: `startPhaseMusic()`, `stopMusic()`
- **Black screen mode**: `setBlackScreen(true)` for `narrateBlack()`
- **Glitch effect**: screen distortion and sound
- Choice buttons with click handling

### BattlePanel.java
- **Battle overlay** drawn on `JLayeredPane` over the story
- **Command panel**: Fight / Bag / LeMon / Run (art: `battle-options.png`)
- **Move strip**: horizontal move list (art: `battle-moves.png`)
- **Bag panel**: 8-row grid (art: `bag.png`)
- **HP bars** (10-character visual)
- **Banner system** (per turn):
  - `KIND_MOVE` (player/enemy), `KIND_ITEM`, `KIND_FAINT`, `KIND_END`
  - `CountDownLatch` per banner for click/Enter acknowledgment
- **Faint portrait** fades to 35% alpha
- **End announcement**: centered "YOU WON" (green + reward) / "YOU LOSE" (red)

### Assets.java
- **Resource loader** — classpath → `assets/` → `out/assets/`
- **Images**: `BufferedImage` cache with missing-art fallback (magenta)
- **Audio**: `Clip` loading and global `musicEnabled` flag
- Methods: `art()`, `music()`, `isMusicEnabled()`, `setMusicEnabled()`

### ArtDims.java
- **Scaling utilities** for responsive GUI
- `menuSize()` — scales to fit the window while maintaining aspect ratio
- `screenSize()`, `battleSize()`, and related dimension utilities

---

## Phase Classes

| Class | Responsibility |
|-------|----------------|
| `PhaseOne` | Dialogue-only intro; single choice ("Who wouldn't" / "Hell nah") |
| `PhaseTwo` | Tutorial Bat battle, exploration, Guardian boss, Crown key |
| `PhaseThree` | Four crossroads (L/R choices); LLLL = Ending 2, RRRR = Phase 4 |
| `PhaseFour` | Mimic battle, Ancient Scroll, Leave/Bring choice → endings |

---

## Data Classes

### Type.java (enum)

```java
public enum Type {
    NORMAL, FIRE, WATER, GRASS, ELECTRIC, ICE,
    FIGHTING, POISON, GROUND, FLYING, PSYCHIC,
    BUG, ROCK, GHOST, DRAGON, DARK, STEEL, FAIRY,
    LIGHT, UNDEAD
}
```

- `multiplier(Type attacker, Type defender)` — type chart logic
- ROCK ×0.65 against all types
- LIGHT ×2 against DARK and UNDEAD
- DARK ×2 against LIGHT
- Same-type matchups ×0.65
- Other matchups ×1.0

### Move.java
- Fields: `name`, `type`, `power`, `pp`, `maxPp`
- `use(LeMon user, LeMon target)` — damage = power × type multiplier × attack boost (minimum 1)
- `HealMove` overrides `use()` to heal the user instead

### Item.java
- **Abstract item base**
- `canUseOn(LeMon)` — default `!target.isFainted()`
- `use(LeMon)` — abstract method that returns a message

### Items.java
- Constants for all 8 bag items with names, descriptions, and healing amounts
- `ALL_HEALING_ITEMS` list for bag ordering

### Checkpoint.java
- **Deep copies** of party and storage (via `LeMon.copy()`)
- Bag items are shared because they are immutable
- `load()` returns fresh copies each time

---

## Testing

### Tests.java

Approximately 345 unit tests covering:

- Type multipliers
- Move damage and healing formulas
- Item usage rules
- LeMon copying, fainting, and attack boosts
- Battle state transitions and speed order
- Player party, storage, bag, and checkpoint behavior
- Phase flow outcomes
- Banner callback sequences (move, faint, and end)

```java
// Example test structure
assertTrue("battleWon_whenOpponentFaints", () -> {
    Battle b = new Battle(p, LeMon.bat());
    b.useMove(
        p.getParty().get(0).getMoves()[0],
        p.getParty().get(0),
        b.getOpponent()
    );
    return b.getState() == Battle.State.WON;
});
```

---

## Key Design Patterns

| Pattern | Location |
|---------|----------|
| **Factory Method** | `LeMon.mya()`, `bat()`, `guardian()`, etc. |
| **Strategy** | `View` interface → `ConsoleView` / `SwingView` |
| **Template Method** | `Item.use()` abstract, subclasses implement |
| **Observer-ish** | `Battle` banner `Consumer` callbacks |
| **Facade** | `Console` static methods delegate to `View` |
| **Singleton-ish** | `Assets` static cache, `Items` constants |
| **State Machine** | `Battle.State` (`ONGOING` / `WON` / `LOST`) |
| **Command** | `BattlePanel` buttons → `ActionListener` lambdas |

---

## Rendering Optimization Notes

- Keep class diagrams focused on architectural relationships rather than listing every method.
- Avoid duplicating the same class members across multiple diagrams unless the additional context is necessary.
- Keep detailed implementation explanations in the Class Responsibilities section instead of expanding every Mermaid diagram.
- Split large diagrams by subsystem to reduce the amount of work required by GitHub's Mermaid renderer.
- These diagrams are architectural summaries; they do not replace the actual Java source code or a complete UML specification.
