# Game Flow - LeMon: Labyrinth Explorers Monsters

## Overview

LeMon is a Japanese-style RPG where the player guides Susie through a mysterious labyrinth. The game is divided into **four distinct phases**, each with its own story, mechanics, and endings. The core loop involves exploration, dialogue choices, turn-based battles, and puzzle-solving.

---

## Full Game Flow Diagram

```text
┌──────────────────────────────────────────────────────────────────────────┐
│                                MAIN MENU                                 │
│          (Title screen: `main-menu.png` art with clickable hotspots)     │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                  ┌─────────────────┴─────────────────┐
                  │                                   │
                  ▼                                   ▼
       ┌──────────────────────┐            ┌──────────────────────┐
       │      Choice 1–4      │            │       Choice 5       │
       │      Play Phase      │            │       Exit/Quit      │
       └──────────┬───────────┘            └──────────────────────┘
                  │
                  ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                         PHASE 1: THE INVITATION                          │
│                       (Dialogue-only introduction)                       │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                       ┌────────────┴────────────┐
                       │                         │
                       ▼                         ▼
            ┌─────────────────────┐   ┌─────────────────────┐
            │ Choice: "Who        │   │ Choice: "Hell       │
            │ wouldn't"           │   │ nah"                │
            └──────────┬──────────┘   └──────────┬──────────┘
                       │                         │
                       ▼                         ▼
            ┌─────────────────────┐   ┌─────────────────────┐
            │   PHASE 1 COMPLETE  │   │   SECRET ENDING 1   │
            │   Hooks to Phase 2  │   │   Decline Hans Offer│
            └──────────┬──────────┘   └─────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                         PHASE 2: THE FIRST FLOOR                          │
│                (Tutorial battle + exploration + Guardian boss)           │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                 ┌──────────────────┼──────────────────┐
                 │                  │                  │
                 ▼                  ▼                  ▼
       ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
       │ Tutorial Battle │ │ Optional Worm   │ │ Mandatory Ghoul │
       │      (Bat)      │ │   Encounter     │ │     Battle      │
       └────────┬────────┘ └────────┬────────┘ └────────┬────────┘
                │                  │                   │
                └──────────────────┴───────────────────┘
                                    │
                                    ▼
                    ┌──────────────────────────────┐
                    │       GUARDIAN BATTLE        │
                    │  Rock-type, 2000 HP maximum  │
                    │  1000 HP starting HP         │
                    └──────────────┬───────────────┘
                                   │
                         ┌─────────┴─────────┐
                         │                   │
                         ▼                   ▼
              ┌──────────────────┐ ┌──────────────────┐
              │     VICTORY      │ │      DEFEAT      │
              │    Crown Key     │ │ Return to        │
              │                  │ │ checkpoint       │
              └────────┬─────────┘ └────────┬─────────┘
                       │                    │
                       ▼                    │
              ┌──────────────────┐          │
              │    Open Gate     │◄─────────┘
              └────────┬─────────┘
                       │
                       ▼
              ┌──────────────────────┐
              │  Talk to Crazy Man   │
              └──────────┬───────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                            PHASE 2 COMPLETE                              │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                                    ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                         PHASE 3: THE CROSSROADS                          │
│                       (Four sequential path choices)                     │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                                    ▼
                    ┌──────────────────────────────┐
                    │  Four Left/Right Decisions   │
                    └──────────────┬───────────────┘
                                   │
                     ┌─────────────┼─────────────┐
                     │             │             │
                     ▼             ▼             ▼
              ┌────────────┐ ┌────────────┐ ┌────────────┐
              │    LLLL    │ │   Mixed    │ │    RRRR    │
              │            │ │    Path    │ │            │
              │  Ending 2  │ │  Restart   │ │  Phase 4   │
              └────────────┘ └────────────┘ └─────┬──────┘
                                                  │
                                                  ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                         PHASE 4: THE LAST ROOM                           │
│                       (Mimic battle + final choice)                       │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                                    ▼
                         ┌────────────────────┐
                         │    Mimic Battle    │
                         │   Dark-type        │
                         │   500 HP           │
                         └─────────┬──────────┘
                                   │
                                   ▼
                         ┌────────────────────┐
                         │  Find Ancient      │
                         │      Scroll        │
                         └─────────┬──────────┘
                                   │
                         ┌─────────┴─────────┐
                         │                   │
                         ▼                   ▼
              ┌──────────────────┐ ┌──────────────────┐
              │   Leave Scroll   │ │   Bring Scroll   │
              └────────┬─────────┘ └────────┬─────────┘
                       │                    │
                       ▼                    ▼
              ┌──────────────────┐ ┌──────────────────────┐
              │   TRUE ENDING    │ │      ENDING 3        │
              │                  │ │      SUSIE?          │
              │   FIN~~          │ │      Fin~~           │
              │   Outside        │ │      Yellow Gate     │
              │   Labyrinth      │ │      Replica Room    │
              └──────────────────┘ │      Susie? Battle   │
                                   └──────────────────────┘
```

---

## Phase-by-Phase Flow

### Phase 1: The Invitation

| Step | Location | Action |
|------|----------|--------|
| 1 | Gearson - The City | Prologue narration |
| 2 | Gearson Company - Front Gate | Dialogue with GUARD |
| 3 | Gearson Company - The Stairs | Walking narration |
| 4 | Gearson Company - Top Floor | MAID opens door |
| 5 | Gearson Company - Hans's Office | Conversation with HANS |
| 6 | **Choice Point** | "Who wouldn't" or "Hell nah" |

**Outcomes:**
- **Who wouldn't**: Receive Gearson Bandage → Phase 1 Complete → Phase 2
- **Hell nah**: Secret Ending 1 (decline Hans offer)

---

### Phase 2: The First Floor

| Step | Location | Action |
|------|----------|--------|
| 1 | Outside the Labyrinth | Mya joins party; Lemon Candy given |
| 2 | Labyrinth Entrance - First Corridor | **Tutorial Battle** vs Bat |
| 3 | The Labyrinth - The Fork | Encounter the locked gate |
| 4 | The Left Path - Bloodied Hall | Pick up Cave Mushroom |
| 5 | [Optional] Worm Nest | Search → Worm Battle |
| 6 | The Left Path - Ghoul Tunnel | **Mandatory Ghoul Battle** |
| 7 | Guardian's Antechamber | Checkpoint saved |
| 8 | The Guardian's Chamber | Study/Walk/Throw stone options |
| 9 | [If throw] Guardian Battle | Obtain Crown Key item |
| 10 | Back at the Gate | Use Crown to open gate |
| 11 | Below the Gate | Talk to Crazy Man (get warning) |

**Checkpoint Locations:** Labyrinth Entrance, Guardian's Antechamber

---

### Phase 3: The Crossroads

```text
Crossroad 1 → Crossroad 2 → Crossroad 3 → Crossroad 4
     ↓            ↓            ↓            ↓
   Choose L/R   Choose L/R   Choose L/R   Choose L/R
                (restart if mixed)         (final decision)
```

**Outcomes:**
- `LLLL`: Ending 2 (Yellow King / Cognitive Hazard)
- `RRRR`: Continue to Phase 4
- Mixed: "This place defies the law of the world" → restart from Crossroad 1

---

### Phase 4: The Last Room

| Step | Location | Action |
|------|----------|--------|
| 1 | The Last Gate | Open the gate |
| 2 | The Chest | **Mimic Battle** |
| 3 | After the Fight | Examine Ancient Scroll |
| 4 | **Choice Point** | "Leave it" or "Bring it" |

**Outcomes:**

| Choice | Location | Result |
|--------|----------|--------|
| Leave it | Outside the Labyrinth | True Ending: FIN~~, report to Hans |
| Bring it | The Yellow Gate → Replica | Ending 3: Susie? battle, King freed |

---

## Battle System Flow

```text
┌──────────────────────────────────────────────────────────────────────────┐
│                              BATTLE LOOP                                 │
└────────────────────────────────────┬─────────────────────────────────────┘
                                     │
                                     ▼
                    ┌──────────────────────────────────┐
                    │       Battle.startBattle()      │
                    │       Logs: "A battle begins!"   │
                    └────────────────┬─────────────────┘
                                     │
                                     ▼
                    ┌──────────────────────────────────┐
                    │  Check: Player has healthy       │
                    │  LEMON?                          │
                    │                                  │
                    │  Yes → Continue                  │
                    │  No  → State = LOST              │
                    └────────────────┬─────────────────┘
                                     │
                                     ▼
                    ┌──────────────────────────────────┐
                    │       Show HP bars               │
                    │       (10-character width)       │
                    └────────────────┬─────────────────┘
                                     │
                                     ▼
              ┌──────────────────────────────────────────────┐
              │                 PLAYER'S TURN                │
              │                                              │
              │             Fight / Bag / SWAP              │
              └──────────────────────┬───────────────────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
                    ▼                ▼                ▼
          ┌────────────────┐ ┌────────────────┐ ┌────────────────┐
          │ Speed          │ │ Use Bag Item   │ │ Swap LeMon     │
          │ Comparison     │ │                │ │                │
          └───────┬────────┘ └───────┬────────┘ └───────┬────────┘
                  │                 │                  │
          ┌───────┴────────┐        │                  ▼
          │                │        │         ┌────────────────────┐
          ▼                ▼        │         │  Swap Costs Turn   │
 ┌────────────────┐ ┌────────────────┐       └─────────┬──────────┘
 │ Player is Fast │ │ Player is Slow │                 │
 └───────┬────────┘ └───────┬────────┘                 │
         │                  │                          │
         ▼                  ▼                          │
 ┌────────────────┐ ┌────────────────┐                 │
 │ useMove(move)  │ │ executeTurn()  │                 │
 └───────┬────────┘ └───────┬────────┘                 │
         │                  │                          │
         ▼                  ▼                          │
 ┌────────────────┐ ┌────────────────┐                 │
 │ onPlayerMove() │ │ onOppMove()    │                 │
 │ Banner fires   │ │ Banner fires   │                 │
 └───────┬────────┘ └───────┬────────┘                 │
         │                  │                          │
         └──────────────────┼──────────────────────────┘
                            │
                            ▼
                 ┌────────────────────────┐
                 │     Player Acts        │
                 │     Enemy Acts         │
                 │     checkWinner()      │
                 └────────────┬───────────┘
                              │
                              ▼
                 ┌────────────────────────┐
                 │      checkWinner()     │
                 │                        │
                 │  - Opponent faint?     │
                 │    → WON               │
                 │  - Player faint?       │
                 │    → LOST or           │
                 │      Switch required   │
                 │  - onFainted banner    │
                 │  - onBattleEnd once    │
                 └────────────────────────┘
```

---

## Key Game States & Transitions

### Player State Management

The `Player` class maintains:

| Field | Description |
|-------|-------------|
| `name` | Player character name (always "Susie") |
| `party` | Up to 2 active LeMons |
| `storage` | Remaining LeMons when party is full |
| `bag` | Items collected (8 healing items max) |
| `location` | Current story location string |
| `lastCheckpoint` | Saved state for respawning |

### LeMon Management

Each `LeMon` has:

| Property | Description |
|----------|-------------|
| `name` | Monster name (Mya, Bat, etc.) |
| `type` | Element type (LIGHT, DARK, etc.) |
| `hp / maxHp` | Current and maximum hit points |
| `speed` | Determines turn order |
| `moves` | Up to 6 moves |
| `attackBoost` | Multiplier (1.0 default, modified by BattleItem) |

---

## Input/Output System

```text
                  ┌──────────────────────────┐
                  │           Main           │
                  │        (Menu Loop)       │
                  └─────────────┬────────────┘
                                │
              ┌─────────────────┼─────────────────┐
              │                 │                 │
              ▼                 ▼                 ▼
   ┌────────────────────┐ ┌────────────────────┐ ┌────────────────────┐
   │ Console.mainMenu() │ │ Console.choose()   │ │ Console.pause()    │
   │                    │ │                    │ │                    │
   │ Numbered menu      │ │ Question + options │ │ Wait for Enter     │
   └──────────┬─────────┘ └──────────┬─────────┘ └──────────┬─────────┘
              │                     │                      │
              └─────────────────────┼──────────────────────┘
                                    │
                                    ▼
                  ┌──────────────────────────┐
                  │         Console          │
                  │     (Polish & Format)    │
                  └─────────────┬────────────┘
                                │
                   ┌────────────┴────────────┐
                   │                         │
                   ▼                         ▼
        ┌────────────────────┐    ┌────────────────────┐
        │    ConsoleView     │    │      SwingView     │
        │    Text output     │    │      GUI output    │
        └────────────────────┘    └────────────────────┘
```

---

## Save System

```text
              ┌────────────────────────────────┐
              │       Checkpoint Created       │
              └───────────────┬────────────────┘
                              │
                              ▼
              ┌────────────────────────────────┐
              │  Checkpoint.saveCheckpoint()   │
              │                                │
              │  - location (String)           │
              │  - party (LeMon[] with HP)     │
              │  - storage (LeMon[] with HP)   │
              │  - bag (Item[])                │
              │  - Deep copies!                │
              └───────────────┬────────────────┘
                              │
                              ▼
              ┌────────────────────────────────┐
              │       When LOST in Battle      │
              │      Return to Checkpoint      │
              └───────────────┬────────────────┘
                              │
                              ▼
              ┌────────────────────────────────┐
              │  Player.returnToCheckpoint()   │
              │                                │
              │  - Restore party, storage, bag │
              │  - Heal all LeMons             │
              │  - Return message              │
              └────────────────────────────────┘
```

---

## Music System

| Phase | Music Track | Trigger |
|-------|-------------|---------|
| Main Menu | `main-menu.wav` | Title screen |
| Phase 1 | `phase-one.wav` | Phase 1 start |
| Phase 2 | `labyrinth-loop.wav` | Phase 2 start |
| Crossroads | `king-in-yellow.wav` | Yellow Gate scene |
| Mimic/Boss | `boss-guardian-mimic.wav` | Guardian/Mimic battle |
| Susie? Battle | `boss-susie.wav` | Phase 4 Susie? battle |
| Victory | `victory.wav` | (if exists) |
| Game Over | `game-over.wav` | (if exists) |

The `Assets.isMusicEnabled()` flag silences all music when disabled.

---

## GUI vs Console Flow Differences

| Feature | Console Mode | GUI Mode |
|---------|--------------|----------|
| Title Screen | Text menu | `main-menu.png` art |
| Story Scenes | Text lines | Background + portraits |
| Text Display | Fixed-width console | Resizable Swing window |
| Battles | Text HP bars | Clickable `BattlePanel` overlay |
| Bag | Numbered list | Visual 8-row panel |
| Music | N/A | WAV playback via `Clip` |
| Transitions | Fade to black | `glitch()` effect |
