import java.util.ArrayList;

/** The monster: name, type, HP, speed, and up to 6 moves. */
public class LeMon {
    public static final int MAX_MOVES = 6;

    private final String name;
    private final Type type;
    private final int maxHp;
    private int hp;
    private final int speed;
    private double attackBoost = 1.0;     // 1.0 = normal, changed by a BattleItem
    private final ArrayList<Move> moves = new ArrayList<>();

    public LeMon(String name, Type type, int maxHp, int speed) {
        this.name = name;
        this.type = type;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.speed = speed;
    }

    /**
     * The player's Lemon (Mya): Light, 1000 HP, speed 110, all six doc moves.
     * Every new fight gets a fresh instance so damage never carries over.
     */
    public static LeMon mya() {
        LeMon mya = new LeMon("Mya", Type.LIGHT, 1000, 110);
        mya.addMove(new Move("Blitz of light", Type.LIGHT, 200));
        mya.addMove(new Move("Divine judgement", Type.LIGHT, 250));
        mya.addMove(new HealMove("Recover", 500));
        mya.addMove(new Move("Fangs of luminescence", Type.LIGHT, 400));
        mya.addMove(new Move("Stored discharge", Type.PHYSICAL, 350));
        mya.addMove(new Move("Glare", Type.PHYSICAL, 150));
        return mya;
    }

    /** Doc Bat: Dark, 150 HP, speed 75, four moves. */
    public static LeMon bat() {
        LeMon bat = new LeMon("Bat", Type.DARK, 150, 75);
        bat.addMove(new Move("Fly", Type.PHYSICAL, 50));
        bat.addMove(new Move("Bite", Type.DARK, 50));
        bat.addMove(new Move("Tackle", Type.PHYSICAL, 50));
        bat.addMove(new Move("Poison", Type.PHYSICAL, 75));
        return bat;
    }

    /** Doc Worm: Dark, 50 HP, speed 70, two moves. */
    public static LeMon worm() {
        LeMon worm = new LeMon("Worm", Type.DARK, 50, 70);
        worm.addMove(new Move("Bite", Type.PHYSICAL, 50));
        worm.addMove(new Move("Leech", Type.PHYSICAL, 50));
        return worm;
    }

    /** Doc Ghoul: Undead, 200 HP, speed 50, one move. */
    public static LeMon ghoul() {
        LeMon ghoul = new LeMon("Ghoul", Type.UNDEAD, 200, 50);
        ghoul.addMove(new Move("Undead touch", Type.UNDEAD, 100));
        return ghoul;
    }

    /** Doc Guardian: Rock, 1000 HP, speed 40, four moves. */
    public static LeMon guardian() {
        LeMon guardian = new LeMon("Crowned Guardian", Type.ROCK, 1000, 40);
        guardian.addMove(new Move("Rock throw", Type.ROCK, 150));
        guardian.addMove(new Move("Earthquake", Type.GROUND, 200));
        guardian.addMove(new Move("Ground splitter", Type.GROUND, 250));
        guardian.addMove(new Move("Midas touch", Type.PHYSICAL, 590));
        return guardian;
    }

    /** Doc Mimic: Dark, 500 HP, speed 60, four moves. */
    public static LeMon mimic() {
        LeMon mimic = new LeMon("Mimic", Type.DARK, 500, 60);
        mimic.addMove(new Move("Bite", Type.DARK, 50));
        mimic.addMove(new Move("Lick", Type.DARK, 50));
        mimic.addMove(new Move("Treasure throw", Type.PHYSICAL, 350));
        mimic.addMove(new Move("Divine scroll", Type.LIGHT, 300));
        return mimic;
    }

    /** Doc Lemon (Susie?): Dark, 2000 HP, speed 115, three moves. */
    public static LeMon susieQuestion() {
        LeMon susie = new LeMon("Susie?", Type.DARK, 2000, 115);
        susie.addMove(new Move("Blitz of dark", Type.DARK, 600));
        susie.addMove(new Move("Abyss mark", Type.DARK, 250));
        susie.addMove(new Move("Fangs of the underworld", Type.DARK, 1000));
        return susie;
    }

    /** An independent twin: same stats, same HP, same moves, same boost. */
    public LeMon copy() {
        LeMon twin = new LeMon(name, type, maxHp, speed);
        for (Move move : moves) {
            twin.addMove(move);
        }
        twin.takeDamage(maxHp - hp);
        twin.setAttackBoost(attackBoost);
        return twin;
    }

    // ---------- fighting ----
    public String attack(LeMon target, Move move) {
        if (this.isFainted()) {
            return name + " has fainted and can't move!";
        }
        return move.use(this, target);
    }

    public boolean isFasterThan(LeMon other) {
        return this.speed > other.speed;
    }

    // ---------- moves ----------
    public boolean addMove(Move move) {
        if (moves.size() >= MAX_MOVES) {
            return false;
        }
        moves.add(move);
        return true;
    }

    public Move getMove(int index) throws InvalidMoveException {
        if (index < 0 || index >= moves.size()) {
            throw new InvalidMoveException("That move does not exist: " + (index + 1));
        }
        return moves.get(index);
    }

    public ArrayList<Move> getMoves() {
        return new ArrayList<>(moves);
    }

    // ---------- HP ----------
    public void takeDamage(int amount) {
        hp = hp - amount;
        if (hp < 0) {
            hp = 0;
        }
    }

    public int heal(int amount) {
        int before = hp;
        hp = hp + amount;
        if (hp > maxHp) {
            hp = maxHp;
        }
        return hp - before;
    }

    public boolean isFainted() {
        return hp == 0;
    }

    // ---------- battle boost ----------
    public void setAttackBoost(double boost) { attackBoost = boost; }
    public void resetBoost()                 { attackBoost = 1.0; }
    public double getAttackBoost()           { return attackBoost; }

    // ---------- getters ----------
    public String getName() { return name; }
    public Type getType()   { return type; }
    public int getHp()      { return hp; }
    public int getMaxHp()   { return maxHp; }
    public int getSpeed()   { return speed; }
}
