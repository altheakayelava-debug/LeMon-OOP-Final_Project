import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Swing presentation for story scenes.
 *
 * The game rules and story strings stay untouched; this class only draws them.
 * Console mode never creates this panel.
 */
final class StoryPanel {
    private static final String PHASE_ONE_MUSIC = "music/phase-one.wav";
    private static final String PHASE_TWO_MUSIC = "music/labyrinth-loop.wav";
    private static final String KING_MUSIC = "music/king-in-yellow.wav";
    private static final String MIMIC_MUSIC = "music/boss-guardian-mimic.wav";
    private static final String SUSIE_MUSIC = "music/boss-susie.wav";
    private static final Color TEXT_INK = new Color(45, 30, 20);
    private static final Color HIGHLIGHT_INK = new Color(255, 255, 0);
    private static final int TYPE_DELAY_MS = 16;
    private static final int TYPE_CHARS_PER_TICK = 1;
    private static final int SLOW_DELAY_MS = 48;
    private static final int SLOW_CHARS_PER_TICK = 1;
    private static final int BODY_SIZE = 18;
    private static final int BLACK_WRAP_WIDTH = 600;
    private static final int BLACK_LINE_GAP = 8;
    private static final int BLACK_MAX_LINES = 8;
    private static final String GLITCH_TITLE = "@#$#@$@#$@##@$";
    private static final int SPEAKER_MIN = 14;
    private static final int SPEAKER_MAX = 16;
    private static final int BUTTON_MIN = 12;
    private static final int BUTTON_MAX = 16;

    private final AtomicInteger choiceResult = new AtomicInteger(-1);

    private JFrame frame;
    private JLayeredPane layered;
    private BackgroundPanel backgroundPanel;
    private PortraitPanel portraitPanel;
    private ChoiceScrimPanel choiceScrim;
    private TextBoxPanel textBox;
    private PlainTextPanel plainTextLabel;
    private JPanel choicePanel;
    private GlitchPanel glitchPanel;
    private BattlePanel battlePanel;

    private GraphicsDevice fullScreenDevice;
    private boolean maximizedFallback;
    private Rectangle savedWindowedBounds;
    private Dimension savedContentSize;
    private Dimension designSize;
    private double uiScale = 1.0;
    private double artScale = 1.0;

    private BufferedImage currentBackground;
    private BufferedImage currentPortrait;
    private Clip phaseMusic;
    private String phaseMusicPath;

    private CountDownLatch advanceLatch;
    private CountDownLatch choiceLatch;
    private CountDownLatch glitchLatch;
    private Timer typeTimer;
    private String[] textPages = new String[0];
    private int textPage;
    private Font textFont = new Font(Font.SANS_SERIF, Font.PLAIN, BODY_SIZE);
    private FontMetrics plainMetrics;
    private FontMetrics italicMetrics;
    private FontMetrics boldMetrics;
    private String currentText = "";
    private int currentStyle = Font.PLAIN;
    private String[] currentOptions = new String[0];
    private boolean choiceMode;
    private boolean pageAnimated;
    private boolean typing;
    private boolean blackScreen;
    private boolean centeredText;
    private boolean plainBlackMode;
    private int typeDelayMs = TYPE_DELAY_MS;
    private int typeCharsPerTick = TYPE_CHARS_PER_TICK;
    private Color typeColor = TEXT_INK;
    private Runnable exitAction;

    /** Change the scene art without blocking the story thread. */
    void scene(String place) {
        if ("The Second Floor - The Yellow Gate".equals(place)
                || "The Last Room - The Yellow Gate".equals(place)) {
            startPhaseMusic(KING_MUSIC);
        } else if ("The Last Room - The Chest".equals(place)) {
            startPhaseMusic(MIMIC_MUSIC);
        } else if ("The Last Room - The Replica".equals(place)) {
            startPhaseMusic(SUSIE_MUSIC);
        } else if ("The Last Room - After the Fight".equals(place)) {
            startPhaseMusic(PHASE_TWO_MUSIC);
        } else if ("Gearson Company - Report".equals(place)) {
            startPhaseMusic(PHASE_ONE_MUSIC);
        }
        BufferedImage image = backgroundFor(place);
        setBlackScreen(false);
        runOnEdt(() -> {
            currentBackground = image;
            if (backgroundPanel != null) {
                backgroundPanel.setImage(image);
            }
        });
    }

    /** Show a bold banner on a black screen. Phase banners start phase music. */
    void banner(String... lines) {
        String text = String.join("\n", lines);
        String lower = text.toLowerCase();
        if (lower.contains("phase 1:")) {
            startPhaseMusic(PHASE_ONE_MUSIC);
        } else if (lower.contains("phase 2 - the first floor")) {
            startPhaseMusic(PHASE_TWO_MUSIC);
        } else if (lower.contains("phase 3 - the second floor")) {
            startPhaseMusic(PHASE_TWO_MUSIC);
        } else if (lower.contains("phase 4 - the last room")) {
            startPhaseMusic(PHASE_TWO_MUSIC);
        }
        showText("", null, text, false, Font.BOLD, true);
    }

    /** Show italic monologue text in the dialogue box. */
    void narrate(String text) {
        showText("", null, text, true, Font.ITALIC, false);
    }

    /** Show a plain stage direction in the dialogue box. */
    void action(String text) {
        showText("", null, text, true, Font.PLAIN, false);
    }

    /** Show dialogue with the matching portrait. */
    void say(String speaker, String emotion, String text) {
        showText(speaker, portraitFor(speaker, emotion), text, true,
                Font.PLAIN, false, TYPE_DELAY_MS, TYPE_CHARS_PER_TICK,
                TEXT_INK, false);
    }

    /** Black-screen narration shown in the middle of the window. */
    void narrateBlack(String text) {
        showText("", null, text, true, Font.ITALIC, true,
                TYPE_DELAY_MS, TYPE_CHARS_PER_TICK, Color.WHITE, true);
    }

    /** Slower black-screen narration for the marked story lines. */
    void narrateSlow(String text) {
        showText("", null, text, true, Font.ITALIC, true,
                SLOW_DELAY_MS, SLOW_CHARS_PER_TICK, Color.WHITE, true);
    }

    /** Yellow bold italic narration on a black screen. */
    void narrateHighlighted(String text) {
        showText("", null, text, true, Font.BOLD | Font.ITALIC, true,
                TYPE_DELAY_MS, TYPE_CHARS_PER_TICK, HIGHLIGHT_INK, true);
    }

    /** A short generated glitch effect used in place of the doc's video note. */
    void glitch() {
        ensureFrame();
        playGlitchSound();
        CountDownLatch latch = new CountDownLatch(1);
        glitchLatch = latch;
        runOnEdt(() -> {
            stopTyping();
            GlitchPanel panel = new GlitchPanel(latch);
            glitchPanel = panel;
            layered.add(panel, JLayeredPane.POPUP_LAYER);
            panel.setBounds(0, 0, layered.getWidth(), layered.getHeight());
            panel.start();
        });
        await(latch);
    }

    /** Play the approved glitch sound once; silence is safe when it is missing. */
    private void playGlitchSound() {
        try {
            Clip clip = Assets.music("sfx/glitch.wav");
            if (clip == null) {
                return;
            }
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    try {
                        clip.close();
                    } catch (RuntimeException ignored) {
                        // audio is optional
                    }
                }
            });
            clip.start();
        } catch (RuntimeException ignored) {
            // audio is optional
        }
    }

    // ---------- the clickable battle screen ----------

    /** Show the Swing battle screen for one fight. */
    void battleStart(Battle battle) {
        ensureFrame();
        runOnEdt(() -> {
            stopTyping();
            endChoiceMode();
            // Battles use their own portraits and art panels. Hide the story
            // dialogue/portrait presentation until the next story line asks
            // for it again.
            if (textBox != null) {
                textBox.setVisible(false);
            }
            if (plainTextLabel != null) {
                plainTextLabel.clear();
            }
            if (portraitPanel != null) {
                portraitPanel.setVisible(false);
            }
            BattlePanel panel = new BattlePanel(battle);
            battlePanel = panel;
            layered.add(panel, JLayeredPane.POPUP_LAYER);
            panel.setBounds(0, 0, layered.getWidth(), layered.getHeight());
            panel.revalidate();
            panel.repaint();
            panel.requestFocusInWindow();
        });
    }

    void battleLog(String text) {
        BattlePanel panel = battlePanel;
        if (panel == null) {
            return;
        }
        runOnEdt(() -> panel.appendLog(text));
    }

    int battleChoose(String question, String... options) {
        BattlePanel panel = battlePanel;
        if (panel == null) {
            return choose(question, options);
        }
        return panel.choose(question, options);
    }

    void battleEnd() {
        runOnEdt(() -> {
            BattlePanel panel = battlePanel;
            battlePanel = null;
            if (panel != null) {
                panel.close();
                if (layered != null) {
                    layered.remove(panel);
                    layered.repaint();
                }
            }
        });
    }

    /** A small blocking pause screen; keeps the current black-screen mode. */
    void pause() {
        showText("", null, "Press ENTER to continue...", false,
                Font.PLAIN, blackScreen);
    }

    /** Show numbered dialogue choices as Swing buttons. */
    int choose(String question, String... options) {
        ensureFrame();
        CountDownLatch latch = new CountDownLatch(1);

        runOnEdt(() -> {
            stopTyping();
            advanceLatch = null;
            choiceResult.set(-1);
            choiceLatch = latch;
            setBlackScreen(false);
            plainBlackMode = false;
            textBox.setArtVisible(true);
            if (plainTextLabel != null) {
                plainTextLabel.clear();
            }
            textBox.speaker.setText("");
            currentText = question == null ? "" : question;
            currentStyle = Font.PLAIN;
            centeredText = false;
            textBox.area.setForeground(TEXT_INK);
            textBox.area.setCaretColor(TEXT_INK);
            currentOptions = options == null ? new String[0] : options.clone();
            choiceMode = true;
            buildChoiceButtons(currentOptions);
            choicePanel.setVisible(true);
            // Phase 1 passes an empty question; hide the unused dialogue art
            // so only the two individual choice boxes remain on screen.
            textBox.setVisible(!currentText.trim().isEmpty());
            layoutComponents();
            textBox.revalidate();
            Fit fit = fitText(currentText, currentStyle);
            textFont = fit.font;
            textPages = fit.pages;
            textPage = 0;
            textBox.area.setFont(textFont);
            textBox.area.setText(currentText);
            textBox.area.setCaretPosition(0);
            choiceScrim.capture(backgroundPanel, portraitPanel);
            choiceScrim.setVisible(true);
            choicePanel.revalidate();
            choicePanel.repaint();
        });

        await(latch);
        return Math.max(1, choiceResult.get());
    }

    /** Esc/window-close in a story window asks the owner to exit the game. */
    void setExitAction(Runnable action) {
        exitAction = action;
    }

    /** Release the window and music. Safe to call more than once. */
    void close() {
        runOnEdt(() -> {
            stopPhaseMusic();
            releaseWaiters();
            releaseFullScreen();
            JFrame old = frame;
            frame = null;
            layered = null;
            backgroundPanel = null;
            portraitPanel = null;
            choiceScrim = null;
            textBox = null;
            plainTextLabel = null;
            choicePanel = null;
            glitchPanel = null;
            battlePanel = null;
            if (old != null) {
                old.dispose();
            }
        });
    }

    private void requestExit() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::requestExit);
            return;
        }
        stopPhaseMusic();
        releaseWaiters();
        releaseFullScreen();
        Runnable action = exitAction;
        if (action != null) {
            action.run();
        } else {
            System.exit(0);
        }
    }

    // ---------- display helpers ----------

    private void showText(String speaker, BufferedImage portrait, String text,
                          boolean animated, int style, boolean black) {
        showText(speaker, portrait, text, animated, style, black,
                TYPE_DELAY_MS, TYPE_CHARS_PER_TICK, TEXT_INK, false);
    }

    private void showText(String speaker, BufferedImage portrait, String text,
                          boolean animated, int style, boolean black,
                          int delayMs, int charsPerTick, Color color,
                          boolean center) {
        ensureFrame();
        CountDownLatch latch = new CountDownLatch(1);
        String value = text == null ? "" : text;

        runOnEdt(() -> {
            stopTyping();
            advanceLatch = latch;
            choiceLatch = null;
            endChoiceMode();
            setBlackScreen(black);
            // Centered narration bridges use the artless white-text path. The
            // art box itself exists only while there is text to place in it.
            plainBlackMode = black && center;
            textBox.setArtVisible(!plainBlackMode);
            textBox.setVisible(!plainBlackMode && !value.trim().isEmpty());
            plainTextLabel.clear();
            textBox.speaker.setText(speaker == null ? "" : speaker);
            textBox.area.setText("");
            portraitPanel.setImage(portrait);
            currentText = value;
            currentStyle = style;
            typeDelayMs = delayMs;
            typeCharsPerTick = charsPerTick;
            typeColor = color == null ? TEXT_INK : color;
            centeredText = center;
            Color areaInk = plainBlackMode
                    ? new Color(0, 0, 0, 0) : typeColor;
            textBox.area.setForeground(areaInk);
            textBox.area.setCaretColor(areaInk);
            layoutComponents();
            Fit fit = plainBlackMode
                    ? fitBlackText(currentText, currentStyle)
                    : fitText(currentText, currentStyle);
            textFont = fit.font;
            textPages = fit.pages;
            textPage = 0;
            pageAnimated = animated;
            showCurrentPage();
        });

        await(latch);
    }

    private void showCurrentPage() {
        String page = textPages.length == 0 ? "" : textPages[textPage];
        textBox.area.setFont(textFont);
        textBox.area.setText("");
        syncPlainText(page, 0);
        if (pageAnimated && !page.isEmpty()) {
            typing = true;
            final int[] index = {0};
            typeTimer = new Timer(typeDelayMs, e -> {
                int end = Math.min(page.length(), index[0] + typeCharsPerTick);
                // Append only the new characters. Replacing the whole prefix
                // on every tick forced a full rewrap and repaint.
                textBox.area.append(page.substring(index[0], end));
                index[0] = end;
                plainTextLabel.setVisibleChars(end);
                if (end >= page.length()) {
                    stopTyping();
                    applyPageText();
                }
            });
            typeTimer.start();
        } else {
            applyPageText();
        }
    }

    private void applyPageText() {
        String page = textPages.length == 0 ? "" : textPages[textPage];
        boolean more = textPage < textPages.length - 1;
        String full = more ? page + "\n▼" : page;
        textBox.area.setText(full);
        textBox.area.setCaretPosition(0);
        syncPlainText(full, full.length());
    }

    private void syncPlainText(String pageText, int visibleChars) {
        if (plainTextLabel == null) {
            return;
        }
        if (!plainBlackMode) {
            plainTextLabel.clear();
            return;
        }
        plainTextLabel.setContent(pageText, typeColor, currentStyle,
                visibleChars);
    }

    private void setBlackScreen(boolean black) {
        blackScreen = black;
        runOnEdt(() -> {
            if (backgroundPanel != null) {
                backgroundPanel.setBlack(black);
            }
            if (portraitPanel != null) {
                portraitPanel.setVisible(!black);
            }
        });
    }

    /** Leave the centered choice focus mode and restore the normal box spot. */
    private void endChoiceMode() {
        if (!choiceMode) {
            if (choicePanel != null) {
                choicePanel.setVisible(false);
            }
            if (textBox != null) {
                plainBlackMode = false;
                textBox.setArtVisible(true);
                textBox.area.setForeground(TEXT_INK);
                textBox.area.setCaretColor(TEXT_INK);
                textBox.setVisible(true);
            }
            if (plainTextLabel != null) {
                plainTextLabel.clear();
            }
            if (choiceScrim != null) {
                choiceScrim.setVisible(false);
                choiceScrim.clear();
            }
            return;
        }
        choiceMode = false;
        if (choicePanel != null) {
            choicePanel.setVisible(false);
        }
        if (textBox != null) {
            plainBlackMode = false;
            textBox.setArtVisible(true);
            textBox.area.setForeground(TEXT_INK);
            textBox.area.setCaretColor(TEXT_INK);
            textBox.setVisible(true);
        }
        if (plainTextLabel != null) {
            plainTextLabel.clear();
        }
        if (choiceScrim != null) {
            choiceScrim.setVisible(false);
            choiceScrim.clear();
        }
        layoutComponents();
        if (textBox != null) {
            textBox.revalidate();
            textBox.repaint();
        }
    }

    private Fit fitText(String text, int style) {
        textBox.doLayout();
        int width = textBox.area.getWidth()
                - textBox.area.getInsets().left - textBox.area.getInsets().right;
        int height = textBox.area.getHeight()
                - textBox.area.getInsets().top - textBox.area.getInsets().bottom;
        if (width <= 20 || height <= 20) {
            width = Math.max(300, textBox.getWidth() - 100);
            height = Math.max(80, textBox.getHeight() - 70);
        }

        // Dialogue stays at a fixed 18px in every window mode. Font metrics
        // are refreshed by layoutComponents(), not rebuilt for every line.
        Font font = new Font(Font.SANS_SERIF, style, BODY_SIZE);
        FontMetrics metrics = metricsFor(style, font);
        List<String> lines = wrapText(text, metrics, width);
        int maxLines = Math.max(1, height / metrics.getHeight());
        if (lines.size() <= maxLines) {
            return new Fit(font, new String[]{text});
        }
        return paginate(font, metrics, width, height, lines);
    }

    /**
     * Black-screen text uses a fixed logical wrap width so windowed mode and
     * F11 keep the same line breaks; only the centered position changes.
     */
    private Fit fitBlackText(String text, int style) {
        Font font = new Font(Font.SANS_SERIF, style, BODY_SIZE);
        FontMetrics metrics = plainTextLabel == null
                ? metricsFor(style, font)
                : plainTextLabel.getFontMetrics(font);
        int panelWidth = plainTextLabel == null
                ? BLACK_WRAP_WIDTH + 48 : plainTextLabel.getWidth();
        int wrapWidth = Math.max(240,
                Math.min(BLACK_WRAP_WIDTH, panelWidth - 48));
        List<String> lines = wrapText(text, metrics, wrapWidth);

        int maxLines = BLACK_MAX_LINES;
        if (plainTextLabel != null && plainTextLabel.getHeight() > 0) {
            int lineHeight = metrics.getHeight() + BLACK_LINE_GAP;
            int byHeight = (plainTextLabel.getHeight() - 48) / lineHeight;
            maxLines = Math.max(1, Math.min(BLACK_MAX_LINES, byHeight));
        }
        if (lines.size() <= maxLines) {
            return new Fit(font, new String[]{String.join("\n", lines)});
        }
        return paginateLines(font, lines, maxLines);
    }

    private static Fit paginateLines(Font font, List<String> lines,
                                     int maxLines) {
        int perPage = Math.max(1, maxLines - 1);
        List<String> pages = new ArrayList<>();
        for (int i = 0; i < lines.size(); i += perPage) {
            int end = Math.min(lines.size(), i + perPage);
            pages.add(String.join("\n", lines.subList(i, end)));
        }
        if (pages.isEmpty()) {
            pages.add("");
        }
        return new Fit(font, pages.toArray(new String[0]));
    }

    private FontMetrics metricsFor(int style, Font font) {
        if (style == Font.ITALIC && italicMetrics != null) {
            return italicMetrics;
        }
        if (style == Font.BOLD && boldMetrics != null) {
            return boldMetrics;
        }
        if (plainMetrics != null) {
            return plainMetrics;
        }
        return textBox.area.getFontMetrics(font);
    }

    private void refreshTextMetrics() {
        if (textBox == null || textBox.area == null) {
            return;
        }
        plainMetrics = textBox.area.getFontMetrics(
                new Font(Font.SANS_SERIF, Font.PLAIN, BODY_SIZE));
        italicMetrics = textBox.area.getFontMetrics(
                new Font(Font.SANS_SERIF, Font.ITALIC, BODY_SIZE));
        boldMetrics = textBox.area.getFontMetrics(
                new Font(Font.SANS_SERIF, Font.BOLD, BODY_SIZE));
    }

    private static int cappedFont(int base, double scale, int min, int max) {
        int size = (int) Math.round(base * Math.min(1.0, scale));
        return Math.max(min, Math.min(max, size));
    }

    private int choiceButtonSize() {
        return cappedFont(BUTTON_MAX, artScale, BUTTON_MIN, BUTTON_MAX);
    }

    private static Fit paginate(Font font, FontMetrics metrics, int width,
                                int height, List<String> lines) {
        int maxLines = Math.max(1, height / metrics.getHeight() - 1);
        List<String> pages = new ArrayList<>();
        for (int i = 0; i < lines.size(); i += maxLines) {
            int end = Math.min(lines.size(), i + maxLines);
            pages.add(String.join("\n", lines.subList(i, end)));
        }
        if (pages.isEmpty()) {
            pages.add("");
        }
        return new Fit(font, pages.toArray(new String[0]));
    }

    private static List<String> wrapText(String text, FontMetrics metrics,
                                         int width) {
        List<String> lines = new ArrayList<>();
        String[] paragraphs = text.split("\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.trim().split("\\s+")) {
                String candidate = line.length() == 0
                        ? word : line + " " + word;
                if (line.length() == 0
                        || metrics.stringWidth(candidate) <= width) {
                    line.setLength(0);
                    line.append(candidate);
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        return lines;
    }

    private void advanceOrSkip() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::advanceOrSkip);
            return;
        }
        if (typing) {
            stopTyping();
            applyPageText();
            return;
        }
        if (textPage < textPages.length - 1) {
            textPage++;
            showCurrentPage();
            return;
        }
        CountDownLatch latch = advanceLatch;
        if (latch != null) {
            advanceLatch = null;
            latch.countDown();
        }
    }

    private void selectChoice(int choice) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> selectChoice(choice));
            return;
        }
        if (choiceLatch == null || choicePanel == null || !choicePanel.isVisible()) {
            advanceOrSkip();
            return;
        }
        choiceResult.set(choice);
        CountDownLatch latch = choiceLatch;
        choiceLatch = null;
        endChoiceMode();
        if (latch != null) {
            latch.countDown();
        }
    }

    private void buildChoiceButtons(String[] options) {
        choicePanel.removeAll();
        int buttonSize = choiceButtonSize();
        int count = Math.max(1, options == null ? 0 : options.length);
        int gap = scalePx(16);
        int columns = count > 2 ? 2 : count;
        choicePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        choicePanel.setLayout(new java.awt.GridBagLayout());
        Font buttonFont = new Font(Font.SANS_SERIF, Font.PLAIN, buttonSize);
        BufferedImage art = Assets.image(Assets.TEXT_BOX);
        for (int i = 0; i < count; i++) {
            final int pick = i + 1;
            String label = options != null && i < options.length
                    ? pick + ".  " + options[i] : pick + ".  Continue";
            ChoiceArtPanel artPanel = new ChoiceArtPanel(art);
            artPanel.setButton(choiceButton(label, buttonFont, pick));
            artPanel.setScale(uiScale);

            java.awt.GridBagConstraints constraints =
                    new java.awt.GridBagConstraints();
            boolean centeredLast = count == 3 && i == 2;
            constraints.gridx = centeredLast ? 0 : i % columns;
            constraints.gridy = i / columns;
            constraints.gridwidth = centeredLast ? columns : 1;
            constraints.insets = new java.awt.Insets(
                    i >= columns ? gap : 0, i % columns > 0 ? gap : 0, 0, 0);
            constraints.anchor = java.awt.GridBagConstraints.CENTER;
            choicePanel.add(artPanel, constraints);
        }
    }

    private JButton choiceButton(String label, Font font, int pick) {
        JButton button = new JButton(label);
        button.setFont(font);
        button.setForeground(TEXT_INK);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusable(false);
        button.addActionListener(e -> selectChoice(pick));
        return button;
    }

    private void stopTyping() {
        Timer timer = typeTimer;
        typeTimer = null;
        typing = false;
        if (timer != null) {
            timer.stop();
        }
    }

    private void releaseWaiters() {
        stopTyping();
        endChoiceMode();
        BattlePanel battle = battlePanel;
        battlePanel = null;
        if (battle != null) {
            battle.close();
            if (layered != null) {
                layered.remove(battle);
            }
        }
        CountDownLatch advance = advanceLatch;
        advanceLatch = null;
        if (advance != null) {
            advance.countDown();
        }
        CountDownLatch choice = choiceLatch;
        choiceLatch = null;
        if (choice != null) {
            choice.countDown();
        }
        CountDownLatch glitch = glitchLatch;
        glitchLatch = null;
        if (glitch != null) {
            glitch.countDown();
        }
    }

    private void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void runOnEdt(Runnable task) {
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

    // ---------- window setup ----------

    private void ensureFrame() {
        if (frame != null) {
            return;
        }

        frame = new JFrame("LeMon: Labyrinth Explorers Monsters");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                requestExit();
            }
        });

        layered = new JLayeredPane();
        frame.setContentPane(layered);

        backgroundPanel = new BackgroundPanel();
        backgroundPanel.setImage(currentBackground);
        portraitPanel = new PortraitPanel();
        choiceScrim = new ChoiceScrimPanel();
        textBox = new TextBoxPanel(Assets.image(Assets.TEXT_BOX));
        plainTextLabel = new PlainTextPanel();
        plainTextLabel.setVisible(false);

        MouseAdapter advanceMouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                advanceOrSkip();
            }
        };
        backgroundPanel.addMouseListener(advanceMouse);
        portraitPanel.addMouseListener(advanceMouse);
        textBox.addMouseListener(advanceMouse);
        plainTextLabel.addMouseListener(advanceMouse);

        choicePanel = new JPanel();
        choicePanel.setOpaque(false);
        choicePanel.setVisible(false);

        layered.add(backgroundPanel, JLayeredPane.DEFAULT_LAYER);
        layered.add(portraitPanel, JLayeredPane.PALETTE_LAYER);
        layered.add(choiceScrim, JLayeredPane.MODAL_LAYER);
        layered.add(textBox, JLayeredPane.POPUP_LAYER);
        layered.add(plainTextLabel, JLayeredPane.POPUP_LAYER);
        layered.add(choicePanel, JLayeredPane.POPUP_LAYER);
        runOnEdt(() -> {
            backgroundPanel.setBlack(blackScreen);
            portraitPanel.setVisible(!blackScreen);
        });

        layered.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutComponents();
            }
        });

        bindKey(KeyEvent.VK_ESCAPE, "storyExit", this::requestExit);
        bindKey(KeyEvent.VK_F11, "storyFullScreen", this::toggleFullScreen);
        bindKey(KeyEvent.VK_ENTER, "storyEnter", this::advanceOrSkip);
        bindKey(KeyEvent.VK_SPACE, "storySpace", this::advanceOrSkip);
        for (int i = 1; i <= 9; i++) {
            final int pick = i;
            bindKey(KeyEvent.VK_0 + i, "storyChoice" + i, () -> selectChoice(pick));
        }

        frame.setSize(960, 600);
        frame.setLocationRelativeTo(null);
        runOnEdt(this::layoutComponents);
        frame.setVisible(true);
        SwingUtilities.invokeLater(this::layoutComponents);
    }

    private void bindKey(int keyCode, String name, Runnable action) {
        JComponent root = frame.getRootPane();
        KeyStroke stroke = KeyStroke.getKeyStroke(keyCode, 0);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, name);
        root.getActionMap().put(name, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
    }

    private void toggleFullScreen() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::toggleFullScreen);
            return;
        }
        if (frame == null) {
            return;
        }
        GraphicsDevice device = frame.getGraphicsConfiguration().getDevice();
        boolean active = device.getFullScreenWindow() == frame
                || frame.getExtendedState() == JFrame.MAXIMIZED_BOTH;

        if (active) {
            boolean wasFullScreen = device.getFullScreenWindow() == frame;
            if (wasFullScreen) {
                device.setFullScreenWindow(null);
            } else {
                frame.setExtendedState(JFrame.NORMAL);
                maximizedFallback = false;
            }
            fullScreenDevice = null;
            Rectangle restore = savedWindowedBounds;
            Dimension content = savedContentSize;
            EventQueue.invokeLater(() -> {
                restoreWindowedSize(frame, restore, content);
                EventQueue.invokeLater(() ->
                        restoreWindowedSize(frame, restore, content));
            });
            return;
        }

        savedWindowedBounds = frame.getBounds();
        savedContentSize = frame.getContentPane().getSize();
        fullScreenDevice = device;
        if (device.isFullScreenSupported()) {
            device.setFullScreenWindow(frame);
        } else {
            maximizedFallback = true;
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    private void releaseFullScreen() {
        if (frame == null) {
            return;
        }
        if (fullScreenDevice != null
                && fullScreenDevice.getFullScreenWindow() == frame) {
            fullScreenDevice.setFullScreenWindow(null);
        }
        if (maximizedFallback) {
            frame.setExtendedState(JFrame.NORMAL);
            maximizedFallback = false;
        }
        fullScreenDevice = null;
    }

    private static void restoreWindowedSize(JFrame frame, Rectangle restore,
                                            Dimension content) {
        if (content != null) {
            Insets insets = frame.getInsets();
            frame.setSize(content.width + insets.left + insets.right,
                    content.height + insets.top + insets.bottom);
        }
        if (restore != null) {
            // Pin the exact outer bounds after the content-size pass; story
            // frames are sized with setSize rather than pack(), so relying on
            // content size alone left a few pixels of drift.
            frame.setBounds(restore.x, restore.y, restore.width, restore.height);
        }
        frame.revalidate();
        frame.repaint();
    }

    private void layoutComponents() {
        if (layered == null) {
            return;
        }
        int width = layered.getWidth();
        int height = layered.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        if (designSize == null) {
            designSize = new Dimension(width, height);
        }
        double nextScale = Math.min((double) width / designSize.width,
                (double) height / designSize.height);
        if (!Double.isFinite(nextScale) || nextScale <= 0) {
            nextScale = 1.0;
        }
        boolean scaleChanged = Math.abs(nextScale - uiScale) > 0.001;
        uiScale = nextScale;
        artScale = Math.min(1.0, uiScale);

        backgroundPanel.setBounds(0, 0, width, height);
        choiceScrim.setBounds(0, 0, width, height);
        if (glitchPanel != null) {
            glitchPanel.setBounds(0, 0, width, height);
        }
        if (battlePanel != null) {
            battlePanel.setBounds(0, 0, width, height);
        }

        int baseBoxWidth = Math.min(designSize.width - 24,
                Math.max(360, (int) (designSize.width * 0.79)));
        int baseBoxHeight = Math.max(120,
                Math.min(180, (int) (designSize.height * 0.24)));
        int boxWidth = Math.min(Math.max(1, width - 24),
                Math.max(200, scalePx(baseBoxWidth)));
        int normalBoxHeight = Math.max(100, scalePx(baseBoxHeight));
        int boxX = (width - boxWidth) / 2;
        int normalBoxY = Math.max(0, height - normalBoxHeight - scalePx(14));
        int boxY = centeredText
                ? Math.max(0, (height - normalBoxHeight) / 2)
                : normalBoxY;

        textBox.setBounds(boxX, boxY, boxWidth, normalBoxHeight);
        textBox.setScale(uiScale, artScale);
        if (plainTextLabel != null) {
            int textMargin = scalePx(24);
            plainTextLabel.setBounds(textMargin, 0,
                    Math.max(1, width - textMargin * 2), height);
            plainTextLabel.setVisible(plainBlackMode && !choiceMode);
        }
        refreshTextMetrics();
        if (choiceMode) {
            layoutChoicePanels(width, height);
        }

        int basePortraitHeight = Math.min(360,
                Math.max(180, baseBoxHeight + 120));
        int portraitHeight = Math.max(100, scalePx(basePortraitHeight));
        int portraitWidth = Math.max(60, scalePx(
                Math.max(120, (int) (basePortraitHeight * 0.72))));
        int portraitY = Math.max(scalePx(40),
                normalBoxY - portraitHeight + scalePx(30));
        portraitPanel.setBounds(boxX, portraitY,
                portraitWidth, portraitHeight);

        if (scaleChanged) {
            if (choiceMode) {
                buildChoiceButtons(currentOptions);
            }
            refitCurrentText();
            if (choiceMode) {
                choiceScrim.capture(backgroundPanel, portraitPanel);
            }
        }
    }

    private void layoutChoicePanels(int width, int height) {
        if (choicePanel == null) {
            return;
        }
        Dimension pref = choicePanel.getPreferredSize();
        int panelWidth = Math.min(Math.max(1, width - scalePx(24)),
                Math.max(scalePx(240), pref.width));
        int panelHeight = Math.min(Math.max(1, height - scalePx(40)),
                Math.max(scalePx(76), pref.height));
        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;
        choicePanel.setBounds(x, y, panelWidth, panelHeight);
        for (Component c : choicePanel.getComponents()) {
            if (c instanceof ChoiceArtPanel) {
                ((ChoiceArtPanel) c).setScale(uiScale);
            }
        }
        choicePanel.doLayout();
    }

    private int scalePx(int base) {
        return Math.max(1, (int) Math.round(base * uiScale));
    }

    private void refitCurrentText() {
        if (textBox == null || currentText == null) {
            return;
        }
        stopTyping();
        Fit fit = plainBlackMode
                ? fitBlackText(currentText, currentStyle)
                : fitText(currentText, currentStyle);
        textFont = fit.font;
        textPages = fit.pages;
        textPage = Math.min(textPage, Math.max(0, textPages.length - 1));
        textBox.area.setFont(textFont);
        applyPageText();
    }

    // ---------- assets ----------

    private static BufferedImage backgroundFor(String place) {
        if (place == null) {
            return null;
        }
        switch (place) {
            case "Gearson - The City":
            case "Gearson Company - Front Gate":
                return Assets.image("backgrounds/medieval-gate.png");
            case "Gearson Company - The Stairs":
                return Assets.image("backgrounds/stairs-phase-one.png");
            case "Below the Gate - The Stairwell":
                return Assets.image("backgrounds/stairs-phase-three.jpg");
            case "Gearson Company - Top Floor":
            case "Gearson Company - Hans's Office":
                return Assets.image("backgrounds/ceo-office.png");
            case "Outside the Labyrinth":
                return Assets.image("backgrounds/entrance.jpg");
            case "Labyrinth Entrance - First Corridor":
                return Assets.image("backgrounds/cave-pathway-04.png");
            case "The Labyrinth - The Fork":
                return Assets.image("backgrounds/crown-locked-gate.jpg");
            case "The Left Path - Bloodied Hall":
                return Assets.image("backgrounds/cave-pathway-02.png");
            case "The Left Path - Echoing Passage":
                return Assets.image("backgrounds/cave-pathway-03.png");
            case "The Left Path - Worm Nest":
                return Assets.image("backgrounds/cave-pathway-05.png");
            case "The Left Path - Ghoul Tunnel":
                return Assets.image("backgrounds/cave-pathway-06.png");
            case "The Left Path - Guardian's Antechamber":
            case "The Guardian's Chamber":
                return Assets.image("backgrounds/boss-room.jpg");
            case "The Second Floor - The Crossroads":
            case "The Second Floor - Crossroad 1":
                return Assets.image("backgrounds/crosswalk-1.jpg");
            case "The Second Floor - Crossroad 2":
                return Assets.image("backgrounds/crosswalk-02.png");
            case "The Second Floor - Crossroad 3":
                return Assets.image("backgrounds/crosswalk-03.png");
            case "The Second Floor - Crossroad 4":
                return Assets.image("backgrounds/crosswalk-04.png");
            case "The Second Floor - The Yellow Gate":
            case "The Last Room - The Yellow Gate":
                return Assets.image("backgrounds/yellow-gate.jpg");
            case "The Second Floor - The Last Gate":
                return Assets.image("backgrounds/phase-four-gate.jpg");
            case "The Last Room - The Chest":
                return Assets.image("backgrounds/chest-room.png");
            case "The Last Room - After the Fight":
                return Assets.image("backgrounds/chest-room-empty.png");
            case "The Last Room - The Replica":
                return Assets.image("backgrounds/yellow-gate-phase-four.jpg");
            case "Gearson Company - Report":
                return Assets.image("backgrounds/ceo-office.png");
            default:
                return null;
        }
    }

    private static BufferedImage portraitFor(String speaker, String emotion) {
        if (speaker == null) {
            return null;
        }
        String who = speaker.trim().toUpperCase();
        if ("SUSIE".equals(who)) {
            return Assets.image("portraits/susie/" + susieEmotion(emotion) + ".png");
        }
        if ("SUSIE?".equals(who)) {
            BufferedImage portrait = Assets.image("portraits/susie-question/fake-susie.png");
            return portrait == null
                    ? Assets.image("portraits/susie-question/neutral.png")
                    : portrait;
        }
        if ("???".equals(who)) {
            return Assets.image("portraits/susie-question/neutral.png");
        }
        if ("MYA".equals(who)) {
            return emotionPortrait("portraits/mya/", emotion);
        }
        if ("HANS".equals(who)) {
            return emotionPortrait("portraits/hans/", emotion);
        }
        if ("GUARD".equals(who)) {
            return Assets.image("portraits/knight/neutral.png");
        }
        if ("MAID".equals(who)) {
            return Assets.image("portraits/maid/neutral.png");
        }
        if ("CRAZY MAN".equals(who)) {
            return Assets.image("portraits/crazy-man/neutral.png");
        }
        return null;
    }

    /** Load a speaker portrait by emotion, falling back to that speaker's neutral. */
    private static BufferedImage emotionPortrait(String folder, String emotion) {
        String value = emotion == null ? "neutral" : emotion.trim().toLowerCase();
        if (value.isEmpty()) {
            value = "neutral";
        }
        BufferedImage portrait = Assets.image(folder + value + ".png");
        if (portrait == null) {
            portrait = Assets.image(folder + "neutral.png");
        }
        return portrait;
    }

    private static String susieEmotion(String emotion) {
        String value = emotion == null ? "neutral" : emotion.trim().toLowerCase();
        if (value.isEmpty()) {
            return "neutral";
        }
        if ("poker".equals(value)) {
            return "neutral";
        }
        if ("shocked".equals(value)) {
            return "surprised";
        }
        if ("smiling".equals(value)) {
            return "happy";
        }
        if ("nervous".equals(value) || "angry and nervous".equals(value)
                || "tired".equals(value)) {
            return "worried";
        }
        if ("super scared".equals(value)) {
            BufferedImage portrait = Assets.image("portraits/susie/super-scared.png");
            return portrait == null ? "scared" : "super-scared";
        }
        return value;
    }

    private void startPhaseMusic(String path) {
        if (path == null) {
            return;
        }
        if (path.equals(phaseMusicPath) && phaseMusic != null && phaseMusic.isRunning()) {
            return;
        }
        stopPhaseMusic();
        try {
            phaseMusicPath = path;
            phaseMusic = Assets.music(path);
            if (phaseMusic == null) {
                phaseMusicPath = null;
                return;
            }
            phaseMusic.loop(Clip.LOOP_CONTINUOUSLY);
            phaseMusic.start();
        } catch (RuntimeException e) {
            stopPhaseMusic();
        }
    }

    private void stopPhaseMusic() {
        Clip clip = phaseMusic;
        phaseMusic = null;
        phaseMusicPath = null;
        if (clip == null) {
            return;
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.close();
        } catch (RuntimeException ignored) {
            // music is optional
        }
    }

    // ---------- small painting panels ----------

    private static final class BackgroundPanel extends JPanel {
        private BufferedImage image;
        private boolean black;

        BackgroundPanel() {
            setOpaque(true);
        }

        void setImage(BufferedImage next) {
            image = next;
            repaint();
        }

        void setBlack(boolean value) {
            black = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(black ? Color.BLACK : new Color(12, 14, 20));
            g.fillRect(0, 0, getWidth(), getHeight());
            if (!black) {
                drawContained(g, image, getWidth(), getHeight());
            }
        }
    }

    private static final class PortraitPanel extends JPanel {
        private BufferedImage image;

        PortraitPanel() {
            setOpaque(false);
        }

        void setImage(BufferedImage next) {
            image = next;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawContained(g, image, getWidth(), getHeight());
        }
    }

    private static final class ChoiceScrimPanel extends JPanel {
        private static final int DIM_ALPHA = 28;
        private static final float FROST_ALPHA = 0.12f;
        private BufferedImage blurred;

        ChoiceScrimPanel() {
            setOpaque(false);
            setVisible(false);
        }

        /** Capture a faint soft ghost of the still-visible scene. */
        void capture(JComponent background, JComponent portrait) {
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                blurred = null;
                return;
            }
            BufferedImage snapshot = new BufferedImage(width, height,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D shot = snapshot.createGraphics();
            try {
                paintLayer(shot, background);
                paintLayer(shot, portrait);
            } finally {
                shot.dispose();
            }

            int smallWidth = Math.max(1, width / 6);
            int smallHeight = Math.max(1, height / 6);
            BufferedImage small = new BufferedImage(smallWidth, smallHeight,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D down = small.createGraphics();
            try {
                down.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                down.drawImage(snapshot, 0, 0, smallWidth, smallHeight, null);
            } finally {
                down.dispose();
            }

            blurred = new BufferedImage(width, height,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D up = blurred.createGraphics();
            try {
                up.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                up.drawImage(small, 0, 0, width, height, null);
            } finally {
                up.dispose();
            }
            repaint();
        }

        void clear() {
            blurred = null;
            repaint();
        }

        private static void paintLayer(Graphics2D g, JComponent layer) {
            if (layer == null || !layer.isVisible()) {
                return;
            }
            Graphics2D copy = (Graphics2D) g.create();
            try {
                copy.translate(layer.getX(), layer.getY());
                layer.paint(copy);
            } finally {
                copy.dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                if (blurred != null) {
                    g2.setComposite(AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER, FROST_ALPHA));
                    g2.drawImage(blurred, 0, 0, this);
                    g2.setComposite(AlphaComposite.SrcOver);
                }
                g2.setColor(new Color(0, 0, 0, DIM_ALPHA));
                g2.fillRect(0, 0, getWidth(), getHeight());
            } finally {
                g2.dispose();
            }
        }
    }

    /** A short generated glitch title, used instead of a real video asset. */
    private final class GlitchPanel extends JPanel {
        private final CountDownLatch done;
        private final Timer timer;
        private int frame;

        GlitchPanel(CountDownLatch done) {
            this.done = done;
            setOpaque(true);
            setBackground(Color.BLACK);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    finish();
                }
            });
            timer = new Timer(55, e -> {
                frame++;
                if (frame >= 28) {
                    finish();
                } else {
                    repaint();
                }
            });
        }

        void start() {
            timer.start();
        }

        private void finish() {
            if (timer.isRunning()) {
                timer.stop();
            }
            setVisible(false);
            if (layered != null) {
                layered.remove(this);
                layered.repaint();
            }
            if (glitchPanel == this) {
                glitchPanel = null;
                glitchLatch = null;
            }
            done.countDown();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int w = getWidth();
                int h = getHeight();
                String title = GLITCH_TITLE;
                int size = Math.max(20, Math.min(w / 10, 72));
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
                FontMetrics fm = g2.getFontMetrics();
                int baseX = (w - fm.stringWidth(title)) / 2;
                int baseY = h / 2;
                Color[] colors = {
                        new Color(255, 255, 0), new Color(255, 60, 60),
                        new Color(120, 220, 255), Color.WHITE
                };
                for (int i = 0; i < colors.length; i++) {
                    int dx = (int) (Math.random() * 18) - 9;
                    int dy = (int) (Math.random() * 12) - 6;
                    g2.setColor(colors[i]);
                    g2.drawString(title, baseX + dx, baseY + dy);
                }
                for (int i = 0; i < 14; i++) {
                    int y = (int) (Math.random() * h);
                    int barW = (int) (Math.random() * w * 0.7);
                    int x = (int) (Math.random() * (w - barW));
                    int barH = 1 + (int) (Math.random() * 4);
                    g2.setColor(i % 2 == 0 ? new Color(255, 255, 255, 90)
                            : new Color(255, 0, 0, 90));
                    g2.fillRect(x, y, barW, barH);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    /** Lightweight centered text used when the art box is hidden. */
    private static final class PlainTextPanel extends JComponent {
        private String fullText = "";
        private String visibleText = "";
        private int visibleChars;
        private Color ink = Color.WHITE;
        private int fontStyle = Font.ITALIC;

        PlainTextPanel() {
            setOpaque(false);
            setFocusable(false);
            setFont(new Font(Font.SANS_SERIF, fontStyle, BODY_SIZE));
        }

        void setContent(String text, Color color, int style, int visible) {
            fullText = text == null ? "" : text;
            ink = color == null ? Color.WHITE : color;
            fontStyle = style;
            setFont(new Font(Font.SANS_SERIF, fontStyle, BODY_SIZE));
            setVisibleChars(visible);
        }

        void setVisibleChars(int visible) {
            int count = Math.max(0, Math.min(visible, fullText.length()));
            if (count == visibleChars && visibleText != null) {
                return;
            }
            visibleChars = count;
            visibleText = fullText.substring(0, count);
            repaint();
        }

        void clear() {
            fullText = "";
            visibleText = "";
            visibleChars = 0;
            ink = Color.WHITE;
            fontStyle = Font.ITALIC;
            setFont(new Font(Font.SANS_SERIF, fontStyle, BODY_SIZE));
            repaint();
        }

        String getText() {
            return visibleText;
        }

        String getFullText() {
            return fullText;
        }

        Color getInk() {
            return ink;
        }

        int getFontStyle() {
            return fontStyle;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (visibleText.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(ink);
                g2.setFont(getFont());
                FontMetrics metrics = g2.getFontMetrics();
                String[] lines = visibleText.split("\n", -1);
                int lineHeight = metrics.getHeight() + BLACK_LINE_GAP;
                int totalHeight = lines.length * lineHeight;
                int y = (getHeight() - totalHeight) / 2 + metrics.getAscent();
                for (String line : lines) {
                    int x = (getWidth() - metrics.stringWidth(line)) / 2;
                    g2.drawString(line, x, y);
                    y += lineHeight;
                }
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class TextBoxPanel extends JPanel {
        private final BufferedImage croppedArt;
        private BufferedImage scaledArt;
        private int scaledWidth = -1;
        private int scaledHeight = -1;
        private double scale = 1.0;
        private double fontScale = 1.0;
        private final java.awt.GridBagLayout grid =
                new java.awt.GridBagLayout();
        private final java.awt.GridBagConstraints speakerConstraints =
                new java.awt.GridBagConstraints();
        private final java.awt.GridBagConstraints areaConstraints =
                new java.awt.GridBagConstraints();
        private boolean artVisible = true;
        final JLabel speaker;
        final JTextArea area;

        TextBoxPanel(BufferedImage image) {
            Rectangle artBounds = opaqueBounds(image);
            croppedArt = image == null || artBounds == null ? image
                    : image.getSubimage(artBounds.x, artBounds.y,
                            artBounds.width, artBounds.height);
            setOpaque(false);
            setLayout(grid);
            setBorder(BorderFactory.createEmptyBorder(18, 42, 18, 42));

            speaker = new JLabel();
            speaker.setOpaque(false);
            speaker.setForeground(new Color(105, 45, 25));
            speaker.setFont(new Font(Font.SANS_SERIF, Font.BOLD,
                    SPEAKER_MAX));

            area = new JTextArea();
            area.setOpaque(false);
            area.setEditable(false);
            area.setFocusable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setMargin(new Insets(2, 2, 2, 2));
            area.setForeground(TEXT_INK);
            area.setCaretColor(TEXT_INK);
            area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, BODY_SIZE));

            add(speaker);
            add(area);
            applyConstraints();
        }

        void setScale(double value, double fontValue) {
            if (Math.abs(scale - value) < 0.001
                    && Math.abs(fontScale - fontValue) < 0.001) {
                return;
            }
            scale = value;
            fontScale = fontValue;
            setBorder(BorderFactory.createEmptyBorder(px(18), px(42),
                    px(18), px(42)));
            speaker.setFont(new Font(Font.SANS_SERIF, Font.BOLD,
                    cappedFont(SPEAKER_MAX, fontScale,
                            SPEAKER_MIN, SPEAKER_MAX)));
            area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, BODY_SIZE));
            applyConstraints();
            revalidate();
            repaint();
        }

        void setArtVisible(boolean value) {
            if (artVisible == value) {
                return;
            }
            artVisible = value;
            repaint();
        }

        private void applyConstraints() {
            int gap = px(6);
            speakerConstraints.gridx = 0;
            speakerConstraints.gridy = 0;
            speakerConstraints.weightx = 1.0;
            speakerConstraints.weighty = 0.0;
            speakerConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
            speakerConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
            speakerConstraints.insets = new Insets(0, 0, gap, 0);
            grid.setConstraints(speaker, speakerConstraints);

            areaConstraints.gridx = 0;
            areaConstraints.gridy = 1;
            areaConstraints.weightx = 1.0;
            areaConstraints.weighty = 1.0;
            areaConstraints.fill = java.awt.GridBagConstraints.BOTH;
            areaConstraints.anchor = java.awt.GridBagConstraints.CENTER;
            areaConstraints.insets = new Insets(0, 0, 0, 0);
            grid.setConstraints(area, areaConstraints);
        }

        private int px(int base) {
            return Math.max(1, (int) Math.round(base * scale));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!artVisible) {
                super.paintComponent(g);
                return;
            }
            // Draw only the visible box art, stretched to this panel, so the
            // text cannot land in the image's transparent top/bottom margins.
            // The scaled copy is rebuilt only when the panel size changes.
            int width = getWidth();
            int height = getHeight();
            if (croppedArt == null || width <= 0 || height <= 0) {
                return;
            }
            if (scaledArt == null || scaledWidth != width
                    || scaledHeight != height) {
                scaledArt = new BufferedImage(width, height,
                        BufferedImage.TYPE_INT_ARGB);
                Graphics2D scale = scaledArt.createGraphics();
                try {
                    scale.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    scale.drawImage(croppedArt, 0, 0, width, height, this);
                } finally {
                    scale.dispose();
                }
                scaledWidth = width;
                scaledHeight = height;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.drawImage(scaledArt, 0, 0, this);
            } finally {
                g2.dispose();
            }
            // Swing paints the transparent speaker and text after this method,
            // directly over the art's own light interior.
            super.paintComponent(g);
        }
    }

    /** One art-text box holding exactly one borderless choice button. */
    private static final class ChoiceArtPanel extends JPanel {
        private final BufferedImage croppedArt;
        private BufferedImage scaledArt;
        private int scaledWidth = -1;
        private int scaledHeight = -1;
        private double scale = 1.0;

        ChoiceArtPanel(BufferedImage image) {
            Rectangle artBounds = opaqueBounds(image);
            croppedArt = image == null || artBounds == null ? image
                    : image.getSubimage(artBounds.x, artBounds.y,
                            artBounds.width, artBounds.height);
            setOpaque(false);
            setLayout(new java.awt.GridBagLayout());
            setScale(1.0);
        }

        void setButton(JButton button) {
            removeAll();
            java.awt.GridBagConstraints constraints =
                    new java.awt.GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1.0;
            constraints.weighty = 1.0;
            constraints.fill = java.awt.GridBagConstraints.NONE;
            constraints.anchor = java.awt.GridBagConstraints.CENTER;
            add(button, constraints);
        }

        void setScale(double value) {
            if (Math.abs(scale - value) < 0.001 && getBorder() != null) {
                return;
            }
            scale = value;
            setBorder(BorderFactory.createEmptyBorder(px(8), px(20),
                    px(8), px(20)));
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension button = getComponentCount() == 0
                    ? new Dimension(0, 0) : getComponent(0).getPreferredSize();
            Insets insets = getInsets();
            return new Dimension(
                    Math.max(px(190), button.width + insets.left
                            + insets.right + px(10)),
                    Math.max(px(76), button.height + insets.top
                            + insets.bottom + px(6)));
        }

        private int px(int base) {
            return Math.max(1, (int) Math.round(base * scale));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int width = getWidth();
            int height = getHeight();
            if (croppedArt == null || width <= 0 || height <= 0) {
                return;
            }
            if (scaledArt == null || scaledWidth != width
                    || scaledHeight != height) {
                scaledArt = new BufferedImage(width, height,
                        BufferedImage.TYPE_INT_ARGB);
                Graphics2D scaled = scaledArt.createGraphics();
                try {
                    scaled.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    scaled.drawImage(croppedArt, 0, 0, width, height, this);
                } finally {
                    scaled.dispose();
                }
                scaledWidth = width;
                scaledHeight = height;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.drawImage(scaledArt, 0, 0, this);
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static Rectangle opaqueBounds(BufferedImage image) {
        if (image == null) {
            return null;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        // Measured once from assets/ui/text-box.png; avoids a full-image scan
        // on the first story frame. Other images still use the scan below.
        if (width == 2078 && height == 757) {
            return new Rectangle(54, 150, 1971, 434);
        }
        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((image.getRGB(x, y) >>> 24) > 10) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }
        if (maxX < 0) {
            return new Rectangle(0, 0, width, height);
        }
        return new Rectangle(minX, minY, maxX - minX + 1,
                maxY - minY + 1);
    }

    private static final class Fit {
        final Font font;
        final String[] pages;

        Fit(Font font, String[] pages) {
            this.font = font;
            this.pages = pages;
        }
    }

    private static void drawContained(Graphics g, BufferedImage image,
                                      int width, int height) {
        if (image == null || width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.min((double) width / image.getWidth(),
                (double) height / image.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(image.getHeight() * scale));
        g.drawImage(image, (width - drawWidth) / 2, (height - drawHeight) / 2,
                drawWidth, drawHeight, null);
    }
}
