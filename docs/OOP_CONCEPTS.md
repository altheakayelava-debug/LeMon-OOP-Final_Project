# OOP Concepts in LeMon - With Code Snippets

This document demonstrates the **four pillars of Object-Oriented Programming** as implemented in the LeMon codebase, with real code excerpts.

---

## 1. ABSTRACTION

> **Definition**: Hiding complex implementation details and exposing only essential features through interfaces or abstract classes.

### 1.1 The `View` Interface — Backend Abstraction

The entire presentation layer is abstracted behind `View`. Game logic (`Console`, `PhaseOne`–`PhaseFour`, `BattlePanel`) never knows whether it's talking to a text console or a Swing GUI.

```java
// View.java — the contract
public interface View {
    String readLine();
    int choose(String question, String... options);
    default int mainMenu(String question, String... options) {
        return choose(question, options);  // default impl
    }
    void pause();
    void rule(char character);
    void banner(String... lines);
    void scene(String place);
    void narrate(String text);
    void action(String text);
    void say(String speaker, String emotion, String text);
    void narrateSlow(String text);
    void narrateHighlighted(String text);
    void narrateBlack(String text);
    void glitch();
    void battleStart();
    void battleEnd();
    void drawBattle(LeMon player, LeMon opponent);
    void drawBag(ArrayList<Item> bag);
    int chooseMove(Move[] moves);
    boolean confirm(String message);
    void close();
}
```

**Two implementations, zero coupling in game code:**

```java
// ConsoleView.java — text backend
public class ConsoleView implements View {
    private final BufferedReader in = 
        new BufferedReader(new InputStreamReader(System.in));
    
    @Override public String readLine() {
        try { return in.readLine() == null ? "" : in.readLine().trim(); }
        catch (IOException e) { return ""; }
    }
    
    @Override public void narrate(String text) {
        System.out.println(wrap(text));  // 78-char wrap
    }
    
    @Override public void say(String speaker, String emotion, String text) {
        System.out.println(speaker + " (" + emotion + "): " + text);
    }
    // ... all methods print to System.out
}
```

```java
// SwingView.java — GUI backend (excerpt)
public class SwingView implements View {
    private final JFrame frame;
    private final StoryPanel storyPanel;
    
    @Override public void narrate(String text) {
        storyPanel.showText(null, null, text, false, false, false);
    }
    
    @Override public void say(String speaker, String emotion, String text) {
        BufferedImage portrait = Assets.art("portraits/" + speaker.toLowerCase() + "-" + emotion + ".png");
        storyPanel.showText(speaker, portrait, text, false, false, false);
    }
    
    @Override public void scene(String place) {
        storyPanel.setBackground(Assets.art(backgroundFor(place)));
    }
    // ... methods delegate to StoryPanel / BattlePanel
}
```

**Usage — zero knowledge of backend:**

```java
// Console.java — facade, doesn't know which View
public class Console {
    private static View view;  // set once at startup
    
    public static void narrate(String text) {
        view.narrate(polishForDisplay(text));
    }
    
    public static int choose(String question, String... options) {
        return view.choose(question, options);
    }
    
    // Phase code just calls:
    Console.narrate("The guard blocks your path.");
    int choice = Console.choose("What do you do?", "Talk", "Fight", "Run");
}
```

**Why this is abstraction:** The phases contain **zero** `if (gui) ... else ...` branches. They call `Console.narrate()` and the `View` implementation handles the rest.

---

### 1.2 Abstract `Item` Class — Contract for All Items

```java
// Item.java — abstract base
public abstract class Item {
    private final String name;
    private final String description;
    
    protected Item(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public String getName() { return name; }
    public String getDescription() { return description; }
    
    // Default: usable on any non-fainted LeMon
    public boolean canUseOn(LeMon target) {
        return !target.isFainted();
    }
    
    // Subclasses MUST implement
    public abstract String use(LeMon target);
}
```

**Callers don't care about concrete type:**

```java
// Player.java — uses abstraction only
public String useItem(Item item, LeMon target) {
    if (!item.canUseOn(target)) {
        throw new InvalidMoveException("Can't use " + item.getName() + " on " + target.getName() + "!");
    }
    String result = item.use(target);  // polymorphic call
    bag.remove(item);
    return result;
}
```

---

## 2. ENCAPSULATION

> **Definition**: Bundling data with methods that operate on it, and restricting direct access to internal state.

### 2.1 `LeMon` — Private Fields, Controlled Mutations

```java
// LeMon.java
public class LeMon {
    private final String name;
    private final Type type;
    private final int maxHp;
    private int hp;                    // mutable, but guarded
    private final int speed;
    private final Move[] moves = new Move[MAX_MOVES];
    private int moveCount;
    private double attackBoost = 1.0;  // battle-only multiplier
    
    public LeMon(String name, Type type, int maxHp, int speed, Move... moves) {
        this.name = name;
        this.type = type;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.speed = speed;
        for (Move m : moves) {
            if (moveCount < MAX_MOVES) this.moves[moveCount++] = m;
        }
    }
    
    // READ-ONLY accessors (no setters for identity fields)
    public String getName() { return name; }
    public Type getType() { return type; }
    public int getMaxHp() { return maxHp; }
    public int getSpeed() { return speed; }
    public Move[] getMoves() { return moves; }
    public int getMoveCount() { return moveCount; }
    
    // CONTROLLED mutation — validation inside
    public int getHp() { return hp; }
    
    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);  // never negative
    }
    
    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);  // never exceeds max
    }
    
    public void setAttackBoost(double multiplier) {
        this.attackBoost = Math.max(0.1, multiplier);  // floor at 0.1x
    }
    
    public double getAttackBoost() { return attackBoost; }
    
    public boolean isFainted() { return hp == 0; }
    
    // Deep copy for checkpoints — encapsulates copy logic
    public LeMon copy() {
        LeMon copy = new LeMon(name, type, maxHp, speed);
        copy.hp = this.hp;
        copy.attackBoost = this.attackBoost;
        for (int i = 0; i < moveCount; i++) {
            copy.moves[i] = moves[i];  // Moves are immutable, safe to share
        }
        return copy;
    }
}
```

**Key encapsulation points:**
- `name`, `type`, `maxHp`, `speed`, `moves` — **final**, set once in constructor
- `hp` — private, modified only via `takeDamage()`/`heal()` with bounds checking
- `attackBoost` — private, setter enforces minimum
- No public setters for identity fields

---

### 2.2 `Player` — Party/Storage Invariants Enforced

```java
// Player.java
public class Player {
    private static final int PARTY_LIMIT = 2;
    
    private final String name;
    private final ArrayList<LeMon> party = new ArrayList<>();
    private final ArrayList<LeMon> storage = new ArrayList<>();
    private final ArrayList<Item> bag = new ArrayList<>();
    private String location;
    private Checkpoint lastCheckpoint;
    
    public Player() {
        this.name = "Susie";
        this.location = "Gearson Company - Front Gate";
    }
    
    // Controlled addition — enforces PARTY_LIMIT
    public void addLeMon(LeMon lemon) {
        if (party.size() < PARTY_LIMIT) {
            party.add(lemon);
        } else {
            storage.add(lemon);  // auto-overflow to storage
        }
    }
    
    // Safe removal — returns boolean
    public boolean removeLeMon(LeMon lemon) {
        return party.remove(lemon) || storage.remove(lemon);
    }
    
    // Read-only views (defensive copies would be safer for production)
    public ArrayList<LeMon> getParty() { return party; }
    public ArrayList<LeMon> getStorage() { return storage; }
    public ArrayList<Item> getBag() { return bag; }
    
    // Checkpoint logic encapsulated
    public void reachCheckpoint(Checkpoint cp) {
        this.lastCheckpoint = cp;
    }
    
    public String returnToCheckpoint() {
        if (lastCheckpoint == null) return "No checkpoint to return to.";
        lastCheckpoint.load(this);  // Checkpoint mutates Player
        healAll();
        resetAllBoosts();
        return "You woke up at " + lastCheckpoint.getLocation() + ".";
    }
    
    private void healAll() {
        for (LeMon l : party) l.heal(l.getMaxHp());
        for (LeMon l : storage) l.heal(l.getMaxHp());
    }
    
    private void resetAllBoosts() {
        for (LeMon l : party) l.setAttackBoost(1.0);
        for (LeMon l : storage) l.setAttackBoost(1.0);
    }
}
```

---

### 2.3 `Checkpoint` — Deep Copy Isolation

```java
// Checkpoint.java
public class Checkpoint {
    private final String location;
    private final ArrayList<LeMon> party = new ArrayList<>();
    private final ArrayList<LeMon> storage = new ArrayList<>();
    private final ArrayList<Item> bag = new ArrayList<>();
    
    public Checkpoint(String location, ArrayList<LeMon> party, 
                      ArrayList<LeMon> storage, ArrayList<Item> bag) {
        this.location = location;
        // DEEP COPIES — later changes can't touch the save
        for (LeMon lemon : party) {
            this.party.add(lemon.copy());  // LeMon.copy() creates new instance
        }
        for (LeMon lemon : storage) {
            this.storage.add(lemon.copy());
        }
        this.bag.addAll(bag);  // Items are immutable, safe to share
    }
    
    // Returns FRESH copies every time — loading twice works
    public ArrayList<LeMon> getParty() {
        ArrayList<LeMon> fresh = new ArrayList<>();
        for (LeMon l : party) fresh.add(l.copy());
        return fresh;
    }
    
    public ArrayList<LeMon> getStorage() {
        ArrayList<LeMon> fresh = new ArrayList<>();
        for (LeMon l : storage) fresh.add(l.copy());
        return fresh;
    }
    
    public ArrayList<Item> getBag() {
        return new ArrayList<>(bag);  // new list, same Items (immutable)
    }
    
    public void load(Player player) {
        player.getParty().clear();
        player.getParty().addAll(getParty());
        player.getStorage().clear();
        player.getStorage().addAll(getStorage());
        player.getBag().clear();
        player.getBag().addAll(getBag());
        player.setLocation(location);
    }
}
```

**Why this is encapsulation:** The `Checkpoint` owns its data completely. External code cannot mutate the saved state because:
1. Constructor makes deep copies of `LeMon` (which themselves copy mutable `hp`/`attackBoost`)
2. Getters return **fresh copies** each call
3. `Item` objects are shared but immutable (no setters)

---

### 2.4 `Battle` — State Machine Encapsulation

```java
// Battle.java
public class Battle {
    public enum State { ONGOING, WON, LOST }
    
    private final Player player;
    private final LeMon opponent;
    private State state = State.ONGOING;
    private boolean mustSwitch = false;
    
    // Banner callbacks — encapsulated, set once
    private Consumer<String> onPlayerMove;
    private Consumer<String> onOpponentMove;
    private Consumer<String> onPlayerItem;
    private Consumer<String> onFainted;
    private Consumer<String> onBattleEnd;
    
    private String lastPlayerMoveName;
    private String lastOpponentMoveName;
    private Item reward;
    
    public Battle(Player player, LeMon opponent) {
        this.player = player;
        this.opponent = opponent;
    }
    
    // Controlled state transitions
    public State getState() { return state; }
    
    private void setState(State newState) {
        this.state = newState;
    }
    
    // Single funnel for win/loss detection
    private void checkWinner() {
        if (opponent.isFainted()) {
            setState(State.WON);
            if (onFainted != null) onFainted.accept(opponent.getName() + " fainted!");
            if (onBattleEnd != null) onBattleEnd.accept("WON");
        } else if (player.getParty().get(0).isFainted()) {
            if (player.getParty().size() > 1 && !player.getParty().get(1).isFainted()) {
                mustSwitch = true;
                if (onFainted != null) onFainted.accept(player.getParty().get(0).getName() + " fainted!");
            } else {
                setState(State.LOST);
                if (onFainted != null) onFainted.accept(player.getParty().get(0).getName() + " fainted!");
                if (onBattleEnd != null) onBattleEnd.accept("LOST");
            }
        }
    }
    
    // External code CANNOT set state directly — must go through battle logic
    public void useMove(Move move, LeMon user, LeMon target) {
        if (state != State.ONGOING) return;
        // ... damage calc ...
        checkWinner();  // only place state changes to WON/LOST
    }
}
```

---

## 3. POLYMORPHISM

> **Definition**: Same interface, different behavior. Subclasses override methods; callers use base type.

### 3.1 `Move` → `HealMove` — Override `use()`

```java
// Move.java — base implementation (damage)
public class Move {
    protected final String name;
    protected final Type type;
    protected final int power;
    protected int pp;
    protected final int maxPp;
    
    public Move(String name, Type type, int power, int pp) {
        this.name = name; this.type = type; this.power = power;
        this.pp = pp; this.maxPp = pp;
    }
    
    // Default: deal damage
    public String use(LeMon user, LeMon target) {
        if (pp <= 0) return user.getName() + " has no PP left for " + name + "!";
        pp--;
        
        double mult = Type.multiplier(type, target.getType());
        int damage = (int) Math.max(1, power * mult * user.getAttackBoost());
        target.takeDamage(damage);
        
        String effectiveness = mult > 1 ? " It's super effective!" :
                               mult < 1 ? " It's not very effective..." : "";
        return user.getName() + " used " + name + "!" + effectiveness +
               " (" + damage + " damage)";
    }
}

// HealMove.java — OVERRIDES use() completely
public class HealMove extends Move {
    public HealMove(String name, Type type, int power, int pp) {
        super(name, type, power, pp);  // power = heal amount
    }
    
    @Override
    public String use(LeMon user, LeMon target) {
        if (pp <= 0) return user.getName() + " has no PP left for " + name + "!";
        pp--;
        
        int healAmount = power;  // 'power' field repurposed as heal amount
        user.heal(healAmount);   // heals THE USER, not target
        
        return user.getName() + " used " + name + "! (" + healAmount + " HP restored)";
    }
}
```

**Polymorphic usage — Battle doesn't know which subclass:**

```java
// Battle.java — calls use() on Move reference
public void useMove(Move move, LeMon user, LeMon target) {
    String log = move.use(user, target);  // dynamic dispatch
    // log could be damage OR heal message
    // ...
}
```

**Factory creates different subtypes:**

```java
// LeMon.java — factories return different Move subtypes
public static LeMon mya() {
    return new LeMon("Mya", Type.LIGHT, 120, 80,
        new Move("Tackle", Type.NORMAL, 20, 30),
        new Move("Light Pulse", Type.LIGHT, 40, 20),
        new HealMove("Recover", Type.LIGHT, 40, 10)  // HealMove!
    );
}

public static LeMon guardian() {
    return new LeMon("Guardian", Type.ROCK, 2000, 20,
        new Move("Rock Throw", Type.ROCK, 50, 15),
        new Move("Stalactite", Type.ROCK, 80, 5),
        new HealMove("Harden", Type.ROCK, 0, 10)  // heal = defense boost conceptually
    );
}
```

---

### 3.2 `Item` Hierarchy — Four Subclasses, One `use()` Call

```java
// HealingItem.java
public class HealingItem extends Item {
    private final int healAmount;
    
    public HealingItem(String name, int healAmount) {
        super(name, "Restores " + healAmount + " HP");
        this.healAmount = healAmount;
    }
    
    @Override
    public boolean canUseOn(LeMon target) {
        return !target.isFainted() && target.getHp() < target.getMaxHp();  // only if injured
    }
    
    @Override
    public String use(LeMon target) {
        target.heal(healAmount);
        return target.getName() + " recovered " + healAmount + " HP!";
    }
}

// BattleItem.java — temporary attack boost
public class BattleItem extends Item {
    private final double multiplier;
    
    public BattleItem(String name, double multiplier) {
        super(name, "Attack x" + multiplier + " for this battle");
        this.multiplier = multiplier;
    }
    
    @Override
    public String use(LeMon target) {
        target.setAttackBoost(multiplier);
        return target.getName() + "'s attack rose!";
    }
}

// KeyItem.java — progression, never usable in battle
public class KeyItem extends Item {
    private final String doorId;
    
    public KeyItem(String name, String doorId) {
        super(name, "Opens " + doorId);
        this.doorId = doorId;
    }
    
    @Override
    public boolean canUseOn(LeMon target) { return false; }  // never in battle
    
    @Override
    public String use(LeMon target) { return "This can't be used on a LeMon."; }
}

// ReviveItem.java — only works on FAINTED
public class ReviveItem extends Item {
    private final double fraction;
    
    public ReviveItem(String name, double fraction) {
        super(name, "Revives with " + (int)(fraction*100) + "% HP");
        this.fraction = fraction;
    }
    
    @Override
    public boolean canUseOn(LeMon target) {
        return target.isFainted();  // ONLY fainted targets
    }
    
    @Override
    public String use(LeMon target) {
        int hp = (int) Math.max(1, target.getMaxHp() * fraction);
        target.heal(hp);  // heal from 0
        return target.getName() + " was revived with " + hp + " HP!";
    }
}
```

**Player uses them all uniformly:**

```java
// Player.java — single method, all Item subtypes
public String useItem(Item item, LeMon target) {
    if (!item.canUseOn(target)) {
        throw new InvalidMoveException("Can't use " + item.getName() + " on " + target.getName() + "!");
    }
    String result = item.use(target);  // polymorphic — HealingItem/BattleItem/ReviveItem
    bag.remove(item);
    return result;
}
```

**Test proves polymorphism:**

```java
// Tests.java
assertTrue("healingItemOnlyOnInjured", () -> {
    LeMon mya = LeMon.mya(); mya.takeDamage(30);
    Item bandage = new HealingItem("Test", 20);
    return bandage.canUseOn(mya);  // true — injured
});

assertTrue("reviveItemOnlyOnFainted", () -> {
    LeMon mya = LeMon.mya(); mya.takeDamage(mya.getMaxHp());
    Item revive = new ReviveItem("Test", 0.5);
    return revive.canUseOn(mya);  // true — fainted
});

assertTrue("keyItemNeverUsableOnLeMon", () -> {
    Item key = new KeyItem("Key", "Door");
    return !key.canUseOn(LeMon.mya());  // false always
});
```

---

### 3.3 `View` — Two Implementations, Same Calls

```java
// PhaseTwo.java — calls View methods, doesn't know backend
public static boolean play() {
    Console.narrate("A wild Bat appears!");
    Console.battleStart();  // View.battleStart()
    
    Battle battle = new Battle(player, LeMon.bat());
    // ... battle setup ...
    
    while (battle.getState() == Battle.State.ONGOING) {
        int choice = Console.choose("What will you do?", "Fight", "Bag", "LeMon", "Run");
        // ...
        Console.drawBattle(player.getParty().get(0), battle.getOpponent());  // View.drawBattle()
    }
    
    Console.battleEnd();  // View.battleEnd()
    return battle.getState() == Battle.State.WON;
}
```

**ConsoleView implementation:**

```java
// ConsoleView.java
@Override public void battleStart() { System.out.println("=== BATTLE ==="); }

@Override public void drawBattle(LeMon player, LeMon opponent) {
    System.out.println(player.getName() + "  HP: " + hpBar(player) + "  " + player.getHp() + "/" + player.getMaxHp());
    System.out.println(opponent.getName() + "  HP: " + hpBar(opponent) + "  " + opponent.getHp() + "/" + opponent.getMaxHp());
}

@Override public void battleEnd() { System.out.println("=== BATTLE END ==="); }
```

**SwingView implementation:**

```java
// SwingView.java
@Override public void battleStart() {
    storyPanel.showBattle(true);
    battlePanel = new BattlePanel(currentBattle);
    layeredPane.add(battlePanel, JLayeredPane.POPUP_LAYER);
    battlePanel.requestFocus();
}

@Override public void drawBattle(LeMon player, LeMon opponent) {
    if (battlePanel != null) battlePanel.repaint();  // BattlePanel reads Battle directly
}

@Override public void battleEnd() {
    if (battlePanel != null) {
        layeredPane.remove(battlePanel);
        battlePanel = null;
    }
    storyPanel.showBattle(false);
}
```

---

## 4. INHERITANCE

> **Definition**: A class derives fields and methods from a parent class, extending or specializing behavior.

### 4.1 `Move` → `HealMove` — Classic Extension

```java
// Move.java (parent)
public class Move {
    protected final String name;
    protected final Type type;
    protected final int power;
    protected int pp;
    protected final int maxPp;
    
    public Move(String name, Type type, int power, int pp) { ... }
    
    public String getName() { return name; }
    public Type getType() { return type; }
    public int getPower() { return power; }
    public int getPp() { return pp; }
    public int getMaxPp() { return maxPp; }
    
    public String use(LeMon user, LeMon target) {  // damage logic
        // ...
    }
}

// HealMove.java (child)
public class HealMove extends Move {
    public HealMove(String name, Type type, int power, int pp) {
        super(name, type, power, pp);  // calls parent constructor
    }
    
    @Override
    public String use(LeMon user, LeMon target) {  // OVERRIDES completely
        // Different semantics: power = heal amount, heals user
        // ...
    }
}
```

**Inherited members (no reimplementation needed):**
- `name`, `type`, `power`, `pp`, `maxPp` fields
- `getName()`, `getType()`, `getPower()`, `getPp()`, `getMaxPp()`
- Constructor chain via `super(...)`

**Overridden member:**
- `use(LeMon, LeMon)` — completely different behavior

---

### 4.2 `Item` → Four Subclasses — Template Method Pattern

```java
// Item.java (abstract parent)
public abstract class Item {
    private final String name;
    private final String description;
    
    protected Item(String name, String description) { ... }
    
    public final String getName() { return name; }       // final — not overridable
    public final String getDescription() { return description; }  // final
    
    // Default implementation (Template Method — can be overridden)
    public boolean canUseOn(LeMon target) {
        return !target.isFainted();
    }
    
    // ABSTRACT — MUST be implemented by subclass
    public abstract String use(LeMon target);
}
```

**Each subclass inherits + specializes:**

| Subclass | Inherits | Overrides |
|----------|----------|-----------|
| `HealingItem` | `name`, `description`, `getName()`, `getDescription()` | `canUseOn()` (adds HP<max check), `use()` (heals) |
| `BattleItem` | same | `use()` (sets attackBoost) |
| `KeyItem` | same | `canUseOn()` (returns false), `use()` (error msg) |
| `ReviveItem` | same | `canUseOn()` (requires fainted), `use()` (revives) |

**No code duplication** — common fields/methods in parent.

---

### 4.3 `LeMon` Factory Methods — "Inheritance" via Composition

While not class inheritance, the factory pattern in `LeMon` achieves similar reuse — creating specialized instances with different move sets:

```java
// LeMon.java
public class LeMon {
    // ... fields ...
    
    // Private constructor — only factories create instances
    private LeMon(String name, Type type, int maxHp, int speed, Move... moves) { ... }
    
    // FACTORY METHODS — each returns a specialized LeMon
    public static LeMon mya() {
        return new LeMon("Mya", Type.LIGHT, 120, 80,
            new Move("Tackle", Type.NORMAL, 20, 30),
            new Move("Light Pulse", Type.LIGHT, 40, 20),
            new HealMove("Recover", Type.LIGHT, 40, 10)
        );
    }
    
    public static LeMon bat() {
        return new LeMon("Bat", Type.DARK, 50, 60,
            new Move("Bite", Type.DARK, 25, 25),
            new Move("Supersonic", Type.NORMAL, 0, 20)  // status move conceptually
        );
    }
    
    public static LeMon guardian() {
        LeMon g = new LeMon("Guardian", Type.ROCK, 2000, 20,
            new Move("Rock Throw", Type.ROCK, 50, 15),
            new Move("Stalactite", Type.ROCK, 80, 5),
            new HealMove("Harden", Type.ROCK, 0, 10)
        );
        g.takeDamage(1000);  // starts at 1000/2000 HP
        return g;
    }
    
    public static LeMon susieQuestion() {
        return new LeMon("Susie?", Type.UNDEAD, 999, 100,
            new Move("Khoor Ph", Type.UNDEAD, 999, 1)  // unwinnable
        );
    }
}
```

---

### 4.4 `ConsoleView` / `SwingView` — Interface Inheritance (Implementation Inheritance)

Both **implement** `View` interface — this is interface inheritance (subtyping):

```java
// View.java
public interface View {
    void narrate(String text);
    void say(String speaker, String emotion, String text);
    void scene(String place);
    // ... 15 more methods
}

// ConsoleView.java — implements interface
public class ConsoleView implements View {
    @Override public void narrate(String text) { ... }
    @Override public void say(String speaker, String emotion, String text) { ... }
    @Override public void scene(String place) { ... }
    // ... all methods
}

// SwingView.java — implements SAME interface
public class SwingView implements View {
    @Override public void narrate(String text) { ... }
    @Override public void say(String speaker, String emotion, String text) { ... }
    @Override public void scene(String place) { ... }
    // ... all methods
}
```

**Liskov Substitution Principle in action:**

```java
// Console.java — works with ANY View implementation
public class Console {
    private static View view;  // could be ConsoleView OR SwingView
    
    public static void setView(View v) { view = v; }
    
    public static void narrate(String text) {
        view.narrate(polishForDisplay(text));  // polymorphic call
    }
}
```

---

## Summary Table

| OOP Pillar | Key Example | Code Location |
|------------|-------------|---------------|
| **Abstraction** | `View` interface hides Console/Swing | `View.java`, `Console.java` |
| | `Item` abstract class hides item types | `Item.java`, `Player.useItem()` |
| **Encapsulation** | `LeMon` private fields + validated setters | `LeMon.java` |
| | `Player` party limit enforced in `addLeMon()` | `Player.java` |
| | `Checkpoint` deep copies protect saved state | `Checkpoint.java` |
| | `Battle` state only changes via `checkWinner()` | `Battle.java` |
| **Polymorphism** | `Move.use()` → `HealMove.use()` override | `Move.java`, `HealMove.java` |
| | `Item.use()` → 4 different implementations | `Item.java`, `HealingItem.java`, etc. |
| | `View` methods → `ConsoleView` / `SwingView` | `View.java`, `ConsoleView.java`, `SwingView.java` |
| **Inheritance** | `HealMove extends Move` | `Move.java`, `HealMove.java` |
| | `HealingItem/BattleItem/KeyItem/ReviveItem extends Item` | `Item.java` + subclasses |
| | `ConsoleView/SwingView implements View` | `View.java`, `ConsoleView.java`, `SwingView.java` |

---

## Why This Matters for LeMon

| Benefit | How It's Achieved |
|---------|-------------------|
| **Swap UI without touching story code** | `View` abstraction (Strategy) |
| **Add new item types without changing `Player`** | `Item` polymorphism |
| **Add new moves without changing `Battle`** | `Move` polymorphism |
| **Protect save files from corruption** | `Checkpoint` encapsulation + deep copy |
| **Guarantee valid LeMon state** | `LeMon` encapsulation (no negative HP, etc.) |
| **Reuse move logic, specialize healing** | `HealMove` inheritance |
| **Define item contract once, implement four ways** | `Item` abstract + subclasses |
