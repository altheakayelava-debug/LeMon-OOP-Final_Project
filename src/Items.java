import java.util.ArrayList;

/**
 * The eight healing items of the run, in bag order.
 *
 * One place holds the exact names and heal amounts so the phases, the battle
 * bag panel, and the tests can never disagree. Every entry is an ordinary
 * HealingItem; nothing here changes a rule.
 *
 * The bag art (ui/bag.png) always shows these eight rows. Items that are not
 * in Susie's bag yet are drawn dimmed, and clicking one shows the missing-item
 * notice. Coffee is not part of this catalog: it stays a console-only item.
 */
public final class Items {
    public static final String GEARSON_BANDAGE = "Gearson Bandage";
    public static final String LEMON_CANDY = "Lemon Candy";
    public static final String LEMON_TEA = "Lemon Tea";
    public static final String CAVE_MUSHROOM = "Cave Mushroom";
    public static final String GHOULS_HERB = "Ghoul's Herb";
    public static final String GUARDIANS_CRUMB = "Guardian's Crumb";
    public static final String FRIENDSHIP_COOKIE = "Friendship Cookie";
    public static final String MIMICS_POTION = "Mimic's Treasure Potion";

    public static final int BANDAGE_HEAL = 50;
    public static final int CANDY_HEAL = 120;
    public static final int TEA_HEAL = 150;
    public static final int MUSHROOM_HEAL = 120;
    public static final int HERB_HEAL = 250;
    public static final int CRUMB_HEAL = 500;
    public static final int COOKIE_HEAL = 700;
    public static final int POTION_HEAL = 1000;

    /** Bag order, top to bottom, matching the drawn panel. */
    public static final String[] NAMES = {
            GEARSON_BANDAGE, LEMON_CANDY, LEMON_TEA, CAVE_MUSHROOM,
            GHOULS_HERB, GUARDIANS_CRUMB, FRIENDSHIP_COOKIE, MIMICS_POTION
    };

    public static final int[] HEALS = {
            BANDAGE_HEAL, CANDY_HEAL, TEA_HEAL, MUSHROOM_HEAL,
            HERB_HEAL, CRUMB_HEAL, COOKIE_HEAL, POTION_HEAL
    };

    /** Shown when a bag row is clicked but that item is not owned yet. */
    public static final String MISSING = "You don't have This item yet";

    private Items() {
        // only static helpers
    }

    public static HealingItem gearsonBandage() {
        return new HealingItem(GEARSON_BANDAGE, BANDAGE_HEAL);
    }

    public static HealingItem lemonCandy() {
        return new HealingItem(LEMON_CANDY, CANDY_HEAL);
    }

    public static HealingItem lemonTea() {
        return new HealingItem(LEMON_TEA, TEA_HEAL);
    }

    public static HealingItem caveMushroom() {
        return new HealingItem(CAVE_MUSHROOM, MUSHROOM_HEAL);
    }

    public static HealingItem ghoulsHerb() {
        return new HealingItem(GHOULS_HERB, HERB_HEAL);
    }

    public static HealingItem guardiansCrumb() {
        return new HealingItem(GUARDIANS_CRUMB, CRUMB_HEAL);
    }

    public static HealingItem friendshipCookie() {
        return new HealingItem(FRIENDSHIP_COOKIE, COOKIE_HEAL);
    }

    public static HealingItem mimicsPotion() {
        return new HealingItem(MIMICS_POTION, POTION_HEAL);
    }

    /** Build the catalog item with this exact name, or null when the name is not ours. */
    public static HealingItem create(String name) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(name)) {
                return new HealingItem(NAMES[i], HEALS[i]);
            }
        }
        return null;
    }

    /** The position of this named item in the player's bag, or -1 when she does not own it. */
    public static int bagIndex(Player player, String name) {
        if (player == null) {
            return -1;
        }
        ArrayList<Item> bag = player.getBag();
        for (int i = 0; i < bag.size(); i++) {
            if (bag.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean owns(Player player, String name) {
        return bagIndex(player, name) >= 0;
    }

    /** One label per drawn bag row, in bag order. */
    public static String[] bagLabels() {
        return NAMES.clone();
    }
}
