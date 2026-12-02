/**
 * The "element" of a LeMon or a Move.
 *
 * The active doc chart uses DARK, UNDEAD, ROCK, GROUND, LIGHT, and PHYSICAL.
 * HARDWARE, SOFTWARE, PAPER, and NORMAL are kept only as legacy labels; they
 * are neutral against every type and are not used by the current battles.
 */
public enum Type {
    // Active doc types.
    DARK, UNDEAD, ROCK, GROUND, LIGHT, PHYSICAL,

    // Kept for source compatibility only; no active battle uses these.
    HARDWARE, SOFTWARE, PAPER, NORMAL;

    /**
     * How strong an attack of THIS type is against a defender of another type.
     *
     * Doc rules:
     * - Rock resists everything by 35% (0.65 multiplier) and is weak to nothing.
     * - Light beats Dark and Undead; Light resists Light.
     * - Dark beats Light; Dark resists Dark.
     * - Everything not named by a rule is neutral.
     */
    public double multiplierAgainst(Type defender) {
        if (defender == null) {
            return 1.0;
        }

        if (defender == ROCK) {
            return 0.65;
        }
        if (this == LIGHT && (defender == DARK || defender == UNDEAD)) {
            return 2.0;
        }
        if (this == DARK && defender == LIGHT) {
            return 2.0;
        }
        if ((this == LIGHT && defender == LIGHT)
                || (this == DARK && defender == DARK)) {
            return 0.65;
        }
        return 1.0;
    }
}
