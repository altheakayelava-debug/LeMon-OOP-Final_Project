> Run all build and launch commands from the repository root, not from docs/. Java source files are in src/; runtime media is in assets/.

# Modding LeMon

This guide shows how to change the game without touching its rules. It assumes you
have read `../README.md` and can compile with `javac -encoding UTF-8 -d out src/*.java`.

## The one rule

Story code (`PhaseOne`, `PhaseTwo`, `PhaseThree`, `PhaseFour`, `Main`) only
**talks to `Console`** and asks `Battle` / `Player` / `LeMon` to do the work.
Rules never live in a story class,
and printing never lives in a rules class. Keep it that way and any scene can move
to a window later without changes.

The story source is `C:\Users\Administrator\Downloads\Polished.docx`. In story
code, one leading `-` line means one GUI textbox; the dash is markup and is
stripped before display. Console mode groups consecutive same-speaker lines so
the split source still reads like the older text output. Author-only redacted
text is never copied into the source.

## Project map

| File | What it owns |
| --- | --- |
| `src/Main.java` | The menu and which phase runs. |
| `src/Console.java` | Reading input, wrapping text, menus, pauses, banners. |
| `src/SwingView.java` | The optional title, menu, and battle overlay; console stays default. |
| `src/StoryPanel.java` | The optional Swing story window: art, portraits, choices, music. |
| `src/BattlePanel.java` | The clickable Swing battle overlay: intro, HP bars, portraits, and art hotspots. |
| `src/PhaseOne.java` | The Phase 1 story and its two endings. |
| `src/PhaseTwo.java` | The first floor: Mya, battles, guardian, crown, crazy man. |
| `src/PhaseThree.java` | The second floor: the crossroads and two endings. |
| `src/PhaseFour.java` | The last room: mandatory mimic battle, scroll, two endings. |
| `src/Player.java` | Susie's party, storage, bag, location, and checkpoints. |
| `src/LeMon.java` | A monster: name, type, HP, speed, and up to 4 moves. |
| `src/Move.java` | One attack: name, type, power. |
| `src/HealMove.java` | A move that heals its user instead of attacking. |
| `src/Type.java` | The type chart. |
| `src/Item.java` | The item base class. |
| `src/HealingItem.java` | Restores HP. |
| `src/ReviveItem.java` | Brings a fainted LeMon back. |
| `src/BattleItem.java` | Raises attack for one battle. |
| `src/KeyItem.java` | Opens a locked door; cannot be used on a LeMon. |
| `src/Battle.java` | One fight: turn order, rewards, switching, losing. |
| `src/Checkpoint.java` | A saved copy of the player's state. |
| `src/Tests.java` | The checks shown by the `Run the tests` menu option. |

## Add a LeMon

A LeMon needs a name, a type, max HP, and speed. Then give it moves:

```java
LeMon bat = LeMon.bat();  // Dark, 150 HP, speed 75, four doc moves
```

Rules:

- `PARTY_LIMIT` is **2**. `player.addLeMon(...)` returns `false` when the party is
  full and the LeMon goes to storage instead.
- `MAX_MOVES` is **6**. `addMove(...)` returns `false` after that.
- Speed only decides who attacks first. Ties go to the player.
- A LeMon at 0 HP has fainted and cannot act.

The built-in doc roster factories are `LeMon.mya()`, `LeMon.bat()`,
`LeMon.worm()`, `LeMon.ghoul()`, `LeMon.guardian()`, `LeMon.mimic()`, and
`LeMon.susieQuestion()`. Each returns a fresh LeMon with the exact doc stats and
moves.

## Add a move

A normal move deals damage:

```java
mya.addMove(new Move("Blitz of light", Type.LIGHT, 200));
```

Damage is `power × type multiplier × attack boost`, rounded down, with a minimum
of 1. The active doc chart is:

| Attacker | Strong against (×2) | Resisted (×0.65) |
| --- | --- | --- |
| `LIGHT` | `DARK`, `UNDEAD` | `LIGHT` |
| `DARK` | `LIGHT` | `DARK` |
| Any type | nothing | `ROCK` (Rock resists everything) |

`GROUND`, `PHYSICAL`, `UNDEAD`, and all other unmatched pairs are neutral (×1).
`HARDWARE`, `SOFTWARE`, `PAPER`, and `NORMAL` remain only as legacy labels and
are neutral; no active battle uses them.

To add a new type, add it to the `Type` enum and to
`Type.multiplierAgainst(...)`.

A healing move is a child of `Move`:

```java
mya.addMove(new HealMove("Recover", 500));
```

## Add an item

Items are data first, so a new healing item is one line:

```java
susie.addItem(new HealingItem("Coffee", 20));
susie.addItem(new ReviveItem("Phoenix Pin", 0.5));
susie.addItem(new BattleItem("Overclock", 1.5));
susie.addItem(new KeyItem("Crown", "Fits the stone gate", "crown"));
```

For a completely new behaviour, extend `Item` and override `canUseOn` and `use`:

```java
public class Antidote extends Item {
    public Antidote() {
        super("Antidote", "Cures poison");
    }

    @Override
    public boolean canUseOn(LeMon target) {
        return !target.isFainted();
    }

    @Override
    public String use(LeMon target) {
        return target.getName() + " feels better!";
    }
}
```

Names must be different from every other file/class in the folder.

## The eight run items

`Items.java` is the catalog for the run items, in bag order:

| Constant | Item | Heal |
| --- | --- | --- |
| `GEARSON_BANDAGE` | Gearson Bandage | 50 |
| `LEMON_CANDY` | Lemon Candy | 120 |
| `LEMON_TEA` | Lemon Tea | 150 |
| `CAVE_MUSHROOM` | Cave Mushroom | 120 |
| `GHOULS_HERB` | Ghoul's Herb | 250 |
| `GUARDIANS_CRUMB` | Guardian's Crumb | 500 |
| `FRIENDSHIP_COOKIE` | Friendship Cookie | 700 |
| `MIMICS_POTION` | Mimic's Treasure Potion | 1000 |

Each has a factory (`Items.lemonCandy()` and so on) that returns a plain
`HealingItem`, so the rules never change. The story awards them at fixed points:
the maid in Phase 1 (accept choice only), Phase 2's start, Bat win, Bloodied Hall
pickup, Ghoul win, and guardian win, then Phase 4's gate opening and mimic win.
`Items.bagIndex(player, name)` finds the real bag slot, `Items.owns(...)` checks
it, and `Items.bagLabels()` returns the catalog labels in order. `Items.create`
rebuilds one from a name, and `Items.MISSING` is the exact missing-item text.

In GUI mode the bag needs fixed rows even when nothing is owned yet, so the
phases ask `Console.isGui()` and draw all eight catalog rows instead of the real
bag list. Clicking an unowned row shows `Items.MISSING` with one `OK`; clicking
an owned row uses `Items.bagIndex(...)` and takes the same turn as console play.
Coffee stays in console mode but is not one of the drawn rows.

## Add or edit a scene

Scenes are just calls to `Console`:

```java
Console.scene("The Left Path - Bloodied Hall");
Console.narrate("The blood trail is thin and old.");
Console.action("Susie checks behind a fallen stone.");
Console.say("SUSIE", "scared", "A BLOOD TRAIL?!");
Console.say("MYA", "Myaa...");
Console.say("SUSIE", "I should keep moving.");
Console.pause();
```

Helpers:

- `Console.p("one", "two")` joins paragraphs with a blank line.
- `Console.choose(question, option1, option2, ...)` returns **1-based** numbers.
- `Console.message(text)` prints game information (battle log, item found,
  checkpoint).
- `Console.write(text)` prints one raw line, used by the battle header.
- `Console.narrateBlack(text)` centers plain white narration on a black GUI
  screen without the dialogue-box art. Long lines wrap at a fixed readable
  width with extra line spacing, so F11 keeps the same line breaks.
- `Console.narrateSlow(text)` uses the slower marked black-screen timing: 1
  character every 48 ms.
- `Console.narrateHighlighted(text)` shows the artless yellow bold italic final
  line.
- Normal GUI text reveals 1 character every 16 ms. The art box appears whenever
  there is text, including narration, stage directions, pauses, banners, and
  choice questions, and hides when the text is empty or the line is artless.
  It is never dimmed.
- `Console.glitch()` shows the generated `@#$#@$@#$@##@$` video-note effect in
  GUI mode; it is a no-op on console.
- Emotion is optional; pass `null` or use the two-argument `say`.

To add a room to Phase 2, add a method to `PhaseTwo` and call it from `play()`:

```java
private static void sideRoom(Player susie) {
    Console.scene("The Left Path - Side Room");
    Console.say("SUSIE", "happy", "Another room. Let's look around.");
    if (Console.choose("What does Susie do?", "Search", "Leave") == 1) {
        susie.addItem(new HealingItem("Coffee", 20));
        Console.message("Susie found a Coffee.");
    }
}
```

## Add a battle

`Battle` returns `String` messages and never prints. The Phase 2 file already has
a small battle screen you can copy (`runBattle`, `showBattle`, `chooseMove`,
`useBagInBattle`, `choosePartyMember`). Wrap the whole fight with
`Console.battleStart(battle)` and `Console.battleEnd()` so `--gui` shows the
clickable `BattlePanel`; console mode keeps printing the same lines. In GUI mode
the panel shows the wild-appears intro, HP bars, Mya and enemy portraits, and
transparent hotspots over `ui/battle-options.png`, `ui/battle-moves.png`, and
`ui/bag.png`; it does not show a battle-log text box. Keep printing the battle
messages through `Console.message` as usual because that log remains console
output. A minimal fight is:

```java
LeMon bat = LeMon.bat();

Battle battle = new Battle(susie, bat, new HealingItem("Coffee", 20));
Console.battleStart(battle);
try {
    for (String line : battle.startBattle()) {
        Console.message(line);
    }

    while (!battle.isOver()) {
        if (battle.needsSwitch()) {
            // ask the player for a healthy party member, then:
            // battle.switchLeMon(index)
            continue;
        }
        int choice = Console.choose("What will Susie do?", "Fight", "Bag");
        ArrayList<String> log;
        if (choice == 1) {
            log = battle.useMove(0);      // pick the move properly in real code
        } else {
            log = battle.useItem(0);      // pick the item properly in real code
        }
        for (String line : log) {
            Console.message(line);
        }
    }
} finally {
    Console.battleEnd();
}
```

Important details:

- The Phase 2 helpers add `Back to Fight / Bag` to the move and item menus.
  Choosing it returns `-1` / `null`, so no turn is used and the main menu appears
  again.
- `startBattle()` can immediately end the fight if nobody can battle.
- The third `Battle` argument is the reward. It is added to the bag only on a win.
- `useMove` / `useItem` return messages even when the choice is invalid; an invalid
  choice costs no turn.
- When a LeMon faints and another is healthy, `needsSwitch()` becomes true. A forced
  switch is free; a normal switch costs a turn.
- Losing calls `player.returnToCheckpoint()` inside `checkWinner()`.
- Guard `battle.getPlayerLeMon()` before showing its HP if you call it outside the
  loop.
- GUI battle art lives in `assets/battle/`. Mya uses `mya-facing-right.png`;
  Bat uses `bat-face.png` for the intro and `bat-side.png` in the HUD; Worm uses
  `worm-face.png` and `worm-side.png`; Ghoul uses `ghoul-side.png`; the Crowned
  Guardian uses `guardian-side.png`; Mimic uses `mimic-front.png` and
  `mimic-side-left.png`; `Susie?` uses `portraits/susie-question/fake-susie.png`.
  The move/bag/command hotspots are in `BattlePanel.java` and are in original art
  pixels. The bag screen draws `Items.NAMES` in eight fixed `Item 1`-`Item 8`
  rows over `ui/bag.png`, dims unowned rows, and adds the `OK` hotspot for
  `Items.MISSING`; if real bag clicks feel off, adjust those row constants.

## Checkpoints and losing

```java
susie.move("Guardian's Antechamber");
Console.message(susie.reachCheckpoint("Guardian's Antechamber")); // heals + saves
```

- `reachCheckpoint(place)` heals all LeMon, moves Susie, and saves.
- `saveCheckpoint()` saves the current state without healing or moving.
- `returnToCheckpoint()` restores location, party, storage, and bag. Checkpoints
  store copies, so later changes do not leak into the save.
- Only the newest checkpoint is kept. A checkpoint replaces the older one.
- Items are stored by reference, which is fine because items never change.

## Tune Phase 2 and Phase 4 balance

Current active numbers come from `moves.docx`:

| Side | Name | Type | HP | Speed | Moves |
| --- | --- | --- | --- | --- | --- |
| Player | Mya / Lemon | `LIGHT` | 1000 | 110 | Blitz of light 200, Divine judgement 250, Recover +500, Fangs of luminescence 400, Stored discharge 350, Glare 150 |
| Tutorial | Bat | `DARK` | 150 | 75 | Fly 50, Bite 50, Tackle 50, Poison 75 |
| Optional | Worm | `DARK` | 50 | 70 | Bite 50, Leech 50 |
| Boss | Ghoul | `UNDEAD` | 200 | 50 | Undead touch 100 |
| Boss | Crowned Guardian | `ROCK` | 1000 | 40 | Rock throw 150, Earthquake 200, Ground splitter 250, Midas touch 590 |
| Mimic | Mimic | `DARK` | 500 | 60 | Bite 50, Lick 50, Treasure throw 350, Divine scroll 300 |
| Susie? | Lemon (Susie?) | `DARK` | 2000 | 115 | Blitz of dark 600, Abyss mark 250, Fangs of the underworld 1000 |

`LeMon.MAX_MOVES` is 6. Light beats Dark/Undead, Dark beats Light, the same
Light/Dark type resists (×0.65), Rock resists everything (×0.65), and all other
pairs are neutral. Phase 2 uses Bat for the mandatory tutorial fight, Worm in
the optional Worm Nest search, and Ghoul before the Crowned Guardian. Phase 4
gives Mya two Coffees and a checkpoint at `The Last Room` on a standalone run;
a full run keeps its existing bag. The mimic reward, checkpoint retry, and both
endings are unchanged. The `Susie?` fight is deliberately overwhelming and its
result is ignored.

Tips:

- Raising boss HP changes how many turns the player must survive.
- Raising boss damage makes healing and Coffee more important.
- If a fight becomes impossible, lower HP first, then damage.
- The Phase 2 boss is meant to be losable: losing restores the
  `Guardian's Antechamber` checkpoint and prints Susie's nervous line.
- Test a fight at least three times; `Battle` picks enemy moves randomly.

## Add a phase

1. Create a `PhaseX.java` with `public static void play()`.
2. Add a menu option in `Main.java`.
3. End the previous phase with a banner and let `Main` chain the phases.
4. Reuse `Player`, `LeMon`, `Battle`, items, and checkpoints; do not rewrite them.

`PhaseOne.play()` returns `true` when Susie accepts Hans's offer, which is how
`Main` knows whether to continue into Phase 2. `PhaseTwo` and `PhaseFour` return
`void`. `PhaseThree.play()` returns `boolean`: `true` for `RRRR`, so option `[8]`
continues into Phase 4, and `false` for `LLLL` (the King in Yellow ending), so
`Main` returns to the title menu without the mimic fight. Mixed paths replay the
four choices inside `PhaseThree`.

### The existing phases

- Phase 3 is dialogue only. It runs `crossroads()` until four `GO LEFT` choices
  reach `Ending 2 - The  THE YELLOW KING` / `Fin ~` / `Try again?` or four
  `GO RIGHT` choices continue into Phase 4. A mixed route shows the
  `Polished.docx` non-Euclidean lines plus Mya's `Mya mya!` and Susie's reply,
  then goes straight back to the four choices; `crossroadsIntro()` runs only
  once per playthrough. `crossroads()` returns `"LLLL"`, `"RRRR"`, or `null`;
  `play()` turns that into the `boolean` used by `Main`.
- The `LLLL` branch runs `yellowKing()` before its banner: the six-dot pause,
  the slow all-caps narrator block, Susie's request to be deleted, and
  `GOODBYE.`. In GUI mode the document's video note is a short generated
  `@#$#@$@#$@##@$` glitch; console mode skips it. Keep those lines byte-for-byte.
  The "delete this save file" line is narrative only; this console game has no
  saved files on disk.
- Phase 4 starts with a checkpoint at `The Last Room`, then fights a mandatory
  mimic in a retry loop. Winning adds an `Ancient Scroll` key item to the bag;
  `Leave it` gives `True Ending` / `FIN~~` and `Bring it` gives
  `Ending 3: Susie?` / `Fin~~` / `Try again`. Keep those labels and the scroll
  text exactly as written.
- The `Leave it` branch also runs `trueEndingEpilogue()` before the banner: the
  walk out of the gate, the four-hours-versus-a-month realization, the report to
  Hans, `Let’s finish this little silly adventure of us, eh?`, and `FIN~~`.
  Those last two lines are kept exactly as written.
- The `Bring it` branch runs `darkEnding(susie)`: a mandatory touch of the yellow
  gate, the false Susie, a `Battle` against doc `Susie?` (2000 HP, speed 115,
  `Blitz of dark` 600 / `Abyss mark` 250 / `Fangs of the underworld` 1000),
  and the magic strike. The battle result is ignored on
  purpose; both paths reach the same ending. Every ROT13 line and `Fin~~` must
  stay byte-for-byte unchanged.
- Phase 4 has its own copy of the battle-screen helpers from `PhaseTwo` because
  those helpers are `private`. If you change the battle screen, update both.

## Tests

`Tests.runAll()` is called by menu option `[4]`. It prints one `PASS` line per
check and ends with:

```
Result: 312 passed, 0 failed
```

When you add a rule, add a check in `Tests.java` next to the related tests. Keep
tests independent: create the objects they need inside the test method.

## Gotchas

- `Console.choose` returns option 1 when input ends (for example, when piped), so
  automated runs must supply every prompt in order.
- Items do not stack and have no quantity. Three Coffees are three bag entries.
- The bag lists every item, including key items, but `KeyItem.canUseOn` is always
  false.
- `LeMon.copy()` copies stats, HP, moves, and boost. Use it when you need an
  independent twin.
- Phase 2's battle helpers are `private`. To use them in another phase, either
  copy them or ask before refactoring them into a shared class.
- The ROT13 lines in Phase 2 decode to "DO NOT GO LEFT" and "I'LL BE WAITING FOR
  YOU BEHIND THE GATES." Keep the cipher text unchanged.

## Build and run

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

To build into a folder (keeps the source folder clean):

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```
