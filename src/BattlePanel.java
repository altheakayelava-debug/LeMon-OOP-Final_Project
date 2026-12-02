import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * The clickable Swing battle screen.
 *
 * It is drawn as an overlay inside the story window, so the current scene stays
 * visible behind a light scrim. It only presents the existing Battle object:
 * the rules, stats, items, and checkpoints are never changed here.
 *
 * Art: ui/battle-options.png is the command panel, ui/battle-moves.png is the
 * move strip, and ui/bag.png is the bag overlay. A wild-appears intro uses the
 * face art from assets/battle/. Missing art is safe; the hotspots still work.
 */
final class BattlePanel extends JPanel {
    private static final int MODE_COMMAND = 0;
    private static final int MODE_MOVES = 1;
    private static final int MODE_BAG = 2;
    private static final int MODE_NOTICE = 3;

    private static final Color INK = Color.WHITE;
    private static final Color ACCENT = new Color(255, 215, 120);

    // Rectangles are in the original art pixels, captured from the drawn art.
    private static final Rectangle OPT_FIGHT = rect(1070, 40, 148, 56);
    private static final Rectangle OPT_BAG = rect(1072, 132, 108, 49);

    private static final Rectangle[] MOVE_HOTSPOTS = {
            rect(42, 29, 203, 46), rect(287, 36, 154, 41),
            rect(527, 32, 153, 45), rect(47, 96, 180, 52),
            rect(275, 102, 234, 44), rect(527, 102, 170, 45)
    };
    private static final Rectangle MOVE_BACK = rect(811, 27, 106, 42);

    // The bag art has a light list panel on the right. Row geometry follows the
    // approved backpack mockup (1159x651 art): the eight names sit at x=529 and
    // baselines 97, 159, 222, 283, 344, 406, 469, 530.
    private static final int BAG_ROW_X = 500;
    private static final int BAG_ROW_W = 500;
    private static final int BAG_ROW_TOP = 75;
    private static final int BAG_ROW_STEP = 62;
    private static final int BAG_ROW_H = 52;
    private static final int BAG_TEXT_X = 529;
    private static final int BAG_TEXT_TOP = 97;
    private static final Rectangle BAG_BACK = rect(40, 580, 1080, 30);
    private static final Rectangle NOTICE_OK = rect(500, 335, 170, 60);

    private static final Map<String, Rectangle> HOTSPOTS = hotspots();

    private final Battle battle;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final CountDownLatch introLatch = new CountDownLatch(1);

    private final BufferedImage playerArt;
    private final BufferedImage bagArt;
    private final BufferedImage enemyFace;
    private final BufferedImage enemySide;
    private final String enemyName;

    private boolean intro = true;
    private int mode = MODE_COMMAND;
    private String question = "";
    private Rectangle tray;
    private CountDownLatch choiceLatch;
    private volatile int choiceResult = -1;

    BattlePanel(Battle battle) {
        this.battle = battle;
        this.playerArt = Assets.image("battle/mya-facing-right.png");
        this.bagArt = Assets.image("ui/bag.png");
        LeMon wild = battle == null ? null : battle.getOpponentLeMon();
        this.enemyName = wild == null ? "" : wild.getName();
        this.enemyFace = Assets.image(facePath(enemyName));
        this.enemySide = Assets.image(sidePath(enemyName));

        setOpaque(false);
        setLayout(null);
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                advanceIntro();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER
                        || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    advanceIntro();
                }
            }
        });
    }

    // ---------- game-thread bridge ----------

    /**
     * Battle log lines stay in the console backend. The GUI shows only the
     * short wild-appears intro and the art panels.
     */
    void appendLog(String text) {
        // Intentionally empty: no dark log box in the battle UI.
    }

    /** Show the art hotspots and block until one is picked. */
    int choose(String question, String... options) {
        if (intro) {
            await(introLatch);
        }
        CountDownLatch latch = new CountDownLatch(1);
        runOnEdt(() -> {
            this.question = question == null ? "" : question;
            this.mode = modeFor(this.question);
            choiceResult = -1;
            choiceLatch = latch;
            rebuildButtons(options);
            doLayout();
            revalidate();
            repaint();
        });
        await(latch);
        return Math.max(1, choiceResult);
    }

    /** Leave the intro and release any waiting choice when closing. */
    void close() {
        advanceIntro();
        CountDownLatch latch = choiceLatch;
        choiceLatch = null;
        choiceResult = -1;
        if (latch != null) {
            latch.countDown();
        }
        for (JButton button : buttons) {
            button.setEnabled(false);
        }
    }

    private void advanceIntro() {
        if (!intro) {
            return;
        }
        intro = false;
        introLatch.countDown();
        repaint();
    }

    // ---------- hotspots ----------

    private void rebuildButtons(String[] options) {
        for (JButton button : buttons) {
            remove(button);
        }
        buttons.clear();
        if (options == null) {
            return;
        }
        for (int i = 0; i < options.length; i++) {
            final int pick = i + 1;
            String name = hotspotName(mode, i,
                    options[i] == null ? "" : options[i]);
            BattleButton button = new BattleButton(name,
                    options[i] == null ? "" : options[i]);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    choiceResult = pick;
                    CountDownLatch latch = choiceLatch;
                    choiceLatch = null;
                    if (latch != null) {
                        latch.countDown();
                    }
                    for (JButton other : buttons) {
                        other.setEnabled(false);
                    }
                    repaint();
                }
            });
            buttons.add(button);
            add(button);
        }
    }

    private static String hotspotName(int mode, int index, String option) {
        if (mode == MODE_NOTICE) {
            return "OK";
        }
        if (mode == MODE_MOVES) {
            return index < MOVE_HOTSPOTS.length
                    ? "Move " + (index + 1) : "Back";
        }
        if (mode == MODE_BAG) {
            return index < Items.NAMES.length ? "Item " + (index + 1) : "Back";
        }
        String text = option == null ? "" : option.toLowerCase();
        if (text.contains("fight")) {
            return "Fight";
        }
        if (text.contains("bag")) {
            return "Bag";
        }
        if (text.contains("switch") || text.contains("steps up")) {
            return "Switch";
        }
        if (text.contains("back")) {
            return "Back";
        }
        return "Fallback " + index;
    }

    private static Map<String, Rectangle> hotspots() {
        Map<String, Rectangle> map = new HashMap<>();
        map.put("Fight", OPT_FIGHT);
        map.put("Bag", OPT_BAG);
        map.put("Switch", OPT_BAG);
        map.put("Back", MOVE_BACK);
        for (int i = 0; i < MOVE_HOTSPOTS.length; i++) {
            map.put("Move " + (i + 1), MOVE_HOTSPOTS[i]);
        }
        for (int i = 0; i < Items.NAMES.length; i++) {
            map.put("Item " + (i + 1),
                    rect(BAG_ROW_X, BAG_ROW_TOP + i * BAG_ROW_STEP, BAG_ROW_W, BAG_ROW_H));
        }
        map.put("OK", NOTICE_OK);
        return map;
    }

    private static int modeFor(String question) {
        if (question != null) {
            if (Items.MISSING.equals(question)) {
                return MODE_NOTICE;
            }
            String q = question.toLowerCase();
            if (q.contains("move")) {
                return MODE_MOVES;
            }
            if (q.contains("item") || q.contains("bag")) {
                return MODE_BAG;
            }
        }
        return MODE_COMMAND;
    }

    private BufferedImage artForMode() {
        if (mode == MODE_MOVES) {
            return Assets.image("ui/battle-moves.png");
        }
        if (mode == MODE_BAG || mode == MODE_NOTICE) {
            return Assets.image("ui/bag.png");
        }
        return Assets.image("ui/battle-options.png");
    }

    private static String facePath(String enemyName) {
        String name = enemyName == null ? "" : enemyName.toLowerCase();
        if (name.equals("bat")) {
            return "battle/bat-face.png";
        }
        if (name.equals("worm")) {
            return "battle/worm-face.png";
        }
        if (name.equals("mimic")) {
            return "battle/mimic-front.png";
        }
        if (name.equals("susie?")) {
            return "portraits/susie-question/fake-susie.png";
        }
        return sidePath(enemyName);
    }

    private static String sidePath(String enemyName) {
        String name = enemyName == null ? "" : enemyName.toLowerCase();
        if (name.equals("bat")) {
            return "battle/bat-side.png";
        }
        if (name.equals("worm")) {
            return "battle/worm-side.png";
        }
        if (name.equals("ghoul")) {
            return "battle/ghoul-side.png";
        }
        if (name.contains("guardian")) {
            return "battle/guardian-side.png";
        }
        if (name.equals("mimic")) {
            return "battle/mimic-side-left.png";
        }
        if (name.equals("susie?")) {
            return "portraits/susie-question/fake-susie.png";
        }
        return null;
    }

    // ---------- layout ----------

    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        BufferedImage art = artForMode();
        tray = trayRect(art, w, h);
        layoutButtons(art);
    }

    private Rectangle trayRect(BufferedImage art, int w, int h) {
        double maxW = w * 0.92;
        double maxH = h * (mode == MODE_BAG || mode == MODE_NOTICE ? 0.62 : 0.30);
        if (art == null) {
            int aw = Math.max(200, (int) maxW);
            int ah = Math.max(80, (int) maxH);
            int x = (w - aw) / 2;
            int y = mode == MODE_BAG || mode == MODE_NOTICE
                    ? (h - ah) / 2 : h - ah - 16;
            return new Rectangle(x, y, aw, ah);
        }
        double scale = Math.min(maxW / art.getWidth(), maxH / art.getHeight());
        int aw = Math.max(1, (int) Math.round(art.getWidth() * scale));
        int ah = Math.max(1, (int) Math.round(art.getHeight() * scale));
        int x = (w - aw) / 2;
        int y = mode == MODE_BAG || mode == MODE_NOTICE
                ? (h - ah) / 2 : h - ah - Math.max(12, h / 50);
        return new Rectangle(x, y, aw, ah);
    }

    private void layoutButtons(BufferedImage art) {
        if (tray == null || buttons.isEmpty()) {
            return;
        }
        for (int i = 0; i < buttons.size(); i++) {
            JButton button = buttons.get(i);
            String name = button.getName();
            Rectangle source = sourceRect(name, i, buttons.size(), art);
            Rectangle screen = mapToScreen(source, art);
            button.setBounds(screen);
        }
    }

    private Rectangle sourceRect(String name, int index, int count,
                                 BufferedImage art) {
        if (mode == MODE_BAG && "Back".equals(name)) {
            return BAG_BACK;
        }
        Rectangle exact = HOTSPOTS.get(name == null ? "" : name);
        if (exact != null) {
            return exact;
        }
        if (art == null) {
            return rect(0, 0, 1, 1);
        }
        if (mode == MODE_BAG) {
            int usable = Math.max(1, count);
            int row = Math.min(index, usable - 1);
            int rowH = Math.max(1, art.getHeight() / usable);
            return rect(0, row * rowH, art.getWidth(), rowH);
        }
        int cols = Math.max(1, Math.min(count, 3));
        int rows = Math.max(1, (count + cols - 1) / cols);
        int cellW = Math.max(1, art.getWidth() / cols);
        int cellH = Math.max(1, art.getHeight() / rows);
        return rect((index % cols) * cellW, (index / cols) * cellH, cellW, cellH);
    }

    private Rectangle mapToScreen(Rectangle source, BufferedImage art) {
        if (tray == null) {
            return new Rectangle(0, 0, 1, 1);
        }
        if (art == null) {
            return new Rectangle(tray.x, tray.y, tray.width, tray.height);
        }
        double sx = (double) tray.width / art.getWidth();
        double sy = (double) tray.height / art.getHeight();
        int x = tray.x + (int) Math.round(source.x * sx);
        int y = tray.y + (int) Math.round(source.y * sy);
        int w = Math.max(1, (int) Math.round(source.width * sx));
        int h = Math.max(1, (int) Math.round(source.height * sy));
        return new Rectangle(x, y, w, h);
    }

    private static Rectangle rect(int x, int y, int w, int h) {
        return new Rectangle(x, y, w, h);
    }

    // ---------- painting ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0, 0, 0, 120));
            g2.fillRect(0, 0, w, h);

            if (intro) {
                drawIntro(g2, w, h);
                return;
            }

            int margin = Math.max(16, w / 50);
            int hudW = Math.max(180, (int) (w * 0.42));
            int hudH = Math.max(64, (int) (h * 0.14));
            drawHud(g2, battle == null ? null : battle.getPlayerLeMon(),
                    "YOU", margin, margin, hudW, hudH,
                    new Color(90, 200, 255));
            drawHud(g2, battle == null ? null : battle.getOpponentLeMon(),
                    "WILD", w - hudW - margin, margin, hudW, hudH,
                    new Color(255, 110, 110));

            int portraitY = margin + hudH + Math.max(8, h / 80);
            int portraitH = Math.max(60, (int) (h * 0.28));
            drawPortrait(g2, playerArt, margin, portraitY, hudW, portraitH);
            drawPortrait(g2, enemySide, w - hudW - margin,
                    portraitY, hudW, portraitH);

            BufferedImage art = artForMode();
            if (tray != null && art != null) {
                g2.drawImage(art, tray.x, tray.y, tray.width, tray.height, null);
            }
            if (mode == MODE_BAG || mode == MODE_NOTICE) {
                drawBagRows(g2);
            }
            if (mode == MODE_NOTICE) {
                drawNotice(g2);
            }

            if (battle != null) {
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                g2.setColor(ACCENT);
                String turn = "Turn " + battle.getTurn();
                g2.drawString(turn, (w - g2.getFontMetrics().stringWidth(turn)) / 2,
                        margin + 20);

                if (battle.isOver()) {
                    String result = battle.getState() == Battle.State.WON
                            ? "WIN" : "LOST";
                    g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
                    drawCentered(g2, result, w, margin + hudH + 28,
                            battle.getState() == Battle.State.WON
                                    ? new Color(140, 255, 160)
                                    : new Color(255, 120, 120));
                }
            }
        } finally {
            g2.dispose();
        }
    }

    // ---------- bag art ----------

    /**
     * Draw the eight item names on the bag panel exactly where the approved
     * mockup places them. Rows Susie does not own yet are dimmed, but still
     * clickable (the click shows the missing-item notice).
     */
    private void drawBagRows(Graphics2D g2) {
        if (tray == null || bagArt == null) {
            return;
        }
        double sx = (double) tray.width / bagArt.getWidth();
        double sy = (double) tray.height / bagArt.getHeight();

        int titleSize = Math.max(10, (int) Math.round(32 * sy));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, titleSize));
        g2.setColor(new Color(54, 44, 34));
        g2.drawString("Susie's Bagpack",
                tray.x + (int) Math.round(101 * sx),
                tray.y + (int) Math.round(516 * sy));

        int nameSize = Math.max(9, (int) Math.round(26 * sy));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, nameSize));
        Player owner = battle == null ? null : battle.getPlayer();
        for (int i = 0; i < Items.NAMES.length; i++) {
            boolean owned = Items.owns(owner, Items.NAMES[i]);
            g2.setColor(owned ? new Color(46, 36, 28) : new Color(152, 145, 135));
            g2.drawString(Items.NAMES[i],
                    tray.x + (int) Math.round(BAG_TEXT_X * sx),
                    tray.y + (int) Math.round((BAG_TEXT_TOP + i * BAG_ROW_STEP) * sy));
        }
    }

    /** The "You don't have This item yet" card, with its OK button. */
    private void drawNotice(Graphics2D g2) {
        BufferedImage art = artForMode();
        if (tray == null || art == null) {
            return;
        }
        double sx = (double) tray.width / art.getWidth();
        double sy = (double) tray.height / art.getHeight();

        Rectangle box = mapToScreen(rect(320, 258, 520, 122), art);
        g2.setColor(new Color(250, 246, 236, 248));
        g2.fillRoundRect(box.x, box.y, box.width, box.height, 18, 18);
        g2.setColor(new Color(70, 60, 50));
        g2.drawRoundRect(box.x, box.y, box.width, box.height, 18, 18);

        int size = Math.max(11, (int) Math.round(24 * sy));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        g2.setColor(new Color(46, 36, 28));
        int textWidth = g2.getFontMetrics().stringWidth(question);
        int baseline = tray.y + (int) Math.round(312 * sy);
        g2.drawString(question, tray.x + (tray.width - textWidth) / 2, baseline);

        Rectangle ok = mapToScreen(NOTICE_OK, art);
        g2.setColor(new Color(64, 54, 46));
        g2.fillRoundRect(ok.x, ok.y, ok.width, ok.height, 14, 14);
        g2.setColor(Color.WHITE);
        int okSize = Math.max(10, (int) Math.round(22 * sy));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, okSize));
        int okWidth = g2.getFontMetrics().stringWidth("OK");
        g2.drawString("OK", ok.x + (ok.width - okWidth) / 2,
                ok.y + (ok.height + g2.getFontMetrics().getAscent()) / 2 - 2);
    }

    private void drawIntro(Graphics2D g2, int w, int h) {
        BufferedImage face = enemyFace != null ? enemyFace : enemySide;
        if (face != null) {
            int maxW = (int) (w * 0.72);
            int maxH = (int) (h * 0.62);
            double scale = Math.min((double) maxW / face.getWidth(),
                    (double) maxH / face.getHeight());
            int fw = Math.max(1, (int) Math.round(face.getWidth() * scale));
            int fh = Math.max(1, (int) Math.round(face.getHeight() * scale));
            int x = (w - fw) / 2;
            int y = Math.max(12, (h - fh) / 2 - h / 20);
            g2.drawImage(face, x, y, fw, fh, null);

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD,
                    Math.max(20, Math.min(32, h / 20))));
            drawCentered(g2, "A wild " + enemyName + " appears!",
                    w, y + fh + Math.max(28, h / 18), INK);
        } else {
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD,
                    Math.max(20, Math.min(32, h / 20))));
            drawCentered(g2, "A wild " + enemyName + " appears!",
                    w, h / 2, INK);
        }
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        drawCentered(g2, "Click or press Enter to continue", w, h - 24,
                new Color(220, 220, 220));
    }

    private static void drawPortrait(Graphics2D g2, BufferedImage art,
                                      int x, int y, int boxW, int boxH) {
        if (art == null || boxW <= 0 || boxH <= 0) {
            return;
        }
        double scale = Math.min((double) boxW / art.getWidth(),
                (double) boxH / art.getHeight());
        int w = Math.max(1, (int) Math.round(art.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(art.getHeight() * scale));
        g2.drawImage(art, x + (boxW - w) / 2, y + (boxH - h) / 2, w, h, null);
    }

    private static void drawHud(Graphics2D g2, LeMon lemon, String label,
                                 int x, int y, int w, int h, Color accent) {
        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRoundRect(x, y, w, h, 18, 18);

        int titleSize = Math.max(12, Math.min(17, h / 5));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, titleSize));
        g2.setColor(INK);
        String name = lemon == null ? "(none)" : lemon.getName();
        String type = lemon == null ? "" : " (" + lemon.getType() + ")";
        g2.drawString(label + "  " + name + type, x + 12, y + titleSize + 8);

        int barH = Math.max(12, h / 5);
        int barX = x + 12;
        int barY = y + h - barH - 10;
        int barW = Math.max(1, w - 24);
        g2.setColor(new Color(40, 40, 48, 230));
        g2.fillRoundRect(barX, barY, barW, barH, 10, 10);
        double fraction = lemon == null || lemon.getMaxHp() <= 0
                ? 0 : (double) lemon.getHp() / lemon.getMaxHp();
        g2.setColor(accent);
        g2.fillRoundRect(barX, barY, Math.max(0, (int) Math.round(barW * fraction)),
                barH, 10, 10);

        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN,
                Math.max(10, Math.min(13, barH - 2))));
        g2.setColor(INK);
        String hp = lemon == null ? "0 / 0" : lemon.getHp() + " / " + lemon.getMaxHp();
        int textWidth = g2.getFontMetrics().stringWidth(hp);
        g2.drawString(hp, barX + barW - textWidth - 6, barY + barH - 3);
    }

    private static void drawCentered(Graphics2D g2, String text, int width,
                                      int baseline, Color color) {
        int textWidth = g2.getFontMetrics().stringWidth(text);
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(text, (width - textWidth) / 2 + 1, baseline + 1);
        g2.setColor(color);
        g2.drawString(text, (width - textWidth) / 2, baseline);
    }

    // ---------- threading ----------

    private static void runOnEdt(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(task);
        } catch (Exception e) {
            task.run();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------- invisible art hotspot ----------

    private static final class BattleButton extends JButton {
        BattleButton(String name, String accessibleText) {
            super(accessibleText);
            setName(name);
            getAccessibleContext().setAccessibleName(name);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setForeground(new Color(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }
}
