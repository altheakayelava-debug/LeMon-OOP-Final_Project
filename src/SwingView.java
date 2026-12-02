import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.sound.sampled.Clip;

/**
 * Swing backend. The title menu and story presentation are windowed;
 * battle prompts still use the console backend.
 */
public class SwingView implements View {
    private final View console = new ConsoleView();
    private JFrame activeFrame;
    private GraphicsDevice fullScreenDevice;
    private Rectangle windowedBounds;
    private Dimension windowedContentSize;
    private boolean maximizedFallback;
    private Clip menuMusic;
    private StoryPanel story;
    private boolean battleActive;
    private boolean splashShown;

    private static final int MENU_PANEL_WIDTH = 520;
    private static final int MENU_PANEL_HEIGHT = 220;
    private static final int MENU_MARGIN = 12;

    /**
     * Clickable areas on the supplied title art, in source-image pixels.
     * Start -> Phase 1, Continue/Load -> both phases, Options -> tests, Quit -> Exit.
     */
    private static final ImageHotspot[] IMAGE_HOTSPOTS = {
        new ImageHotspot("Start", 222, 473, 105, 43, 1),
        new ImageHotspot("Continue", 197, 583, 155, 43, 3),
        new ImageHotspot("Load", 229, 689, 91, 43, 3),
        new ImageHotspot("Options", 204, 793, 142, 53, 4),
        new ImageHotspot("Quit", 230, 905, 90, 45, 5)
    };

    /** The drawn fullscreen/expand box in the art's top-right corner. */
    private static final ImageHotspot WINDOW_HOTSPOT =
            new ImageHotspot("Fullscreen", 1557, 26, 74, 75, 0);

    private SwingView() {
        // created through create() so headless systems fall back safely
    }

    /** Returns null when a window cannot be opened; Main then stays in console mode. */
    public static SwingView create() {
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return null;
            }
            return new SwingView();
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------- the menu is the only GUI part right now ----------
    @Override
    public int mainMenu(String question, String... options) {
        closeStory();
        AtomicInteger result = new AtomicInteger(-1);
        CountDownLatch latch = new CountDownLatch(1);

        SwingUtilities.invokeLater(() -> {
            try {
                openMenu(question, options, result, latch);
            } catch (RuntimeException e) {
                finish(null, 1, result, latch);
            }
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            close();
        }

        int pick = result.get();
        return pick > 0 ? pick : 1;
    }

    private void openMenu(String question, String[] options,
                          AtomicInteger result, CountDownLatch latch) {
        if (!splashShown) {
            splashShown = true;
            showArtDialog(Assets.image("ui/opening-logo.png"), 2500, true);
        }
        JFrame frame = new JFrame("LeMon: Labyrinth Explorers Monsters");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setResizable(false);

        BufferedImage art = Assets.mainMenu();
        Dimension size = menuSize(art);

        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(size);

        BackgroundPanel background = new BackgroundPanel(art);
        background.setBounds(0, 0, size.width, size.height);
        layered.add(background, JLayeredPane.DEFAULT_LAYER);

        JPanel hotspots = new JPanel(null) {
            @Override
            public boolean contains(int x, int y) {
                for (Component child : getComponents()) {
                    if (!child.isVisible()) {
                        continue;
                    }
                    Rectangle bounds = child.getBounds();
                    if (x >= bounds.x && x < bounds.x + bounds.width
                            && y >= bounds.y && y < bounds.y + bounds.height) {
                        return true;
                    }
                }
                return false;
            }
        };
        hotspots.setOpaque(false);
        hotspots.setBounds(0, 0, size.width, size.height);

        JPanel menu = new JPanel(new BorderLayout(0, 8));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JLabel prompt = new JLabel(question, SwingConstants.CENTER);
        prompt.setForeground(Color.WHITE);
        menu.add(prompt, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 2, 8, 6));
        buttons.setOpaque(false);

        JButton firstButton = null;
        for (int i = 0; i < options.length; i++) {
            // Exit is handled by the image's Quit button, Esc, and window close.
            if ("Exit".equalsIgnoreCase(options[i].trim())) {
                continue;
            }
            final int pick = i + 1;
            JButton button = new JButton(pick + ".  " + options[i]);
            button.addActionListener(e -> finish(frame, pick, result, latch));
            buttons.add(button);
            if (firstButton == null) {
                firstButton = button;
            }
        }
        menu.add(buttons, BorderLayout.CENTER);
        hotspots.add(menu);
        layoutMenu(hotspots, menu, art, size.width, size.height);

        addImageHotspots(layered, hotspots, art, size, frame, result, latch);

        layered.add(hotspots, JLayeredPane.MODAL_LAYER);

        layered.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = layered.getWidth();
                int height = layered.getHeight();
                background.setBounds(0, 0, width, height);
                layoutMenu(hotspots, menu, art, width, height);
                layoutHotspots(hotspots, art, width, height);
            }
        });

        frame.setContentPane(layered);
        if (firstButton != null) {
            frame.getRootPane().setDefaultButton(firstButton);
        }
        bindMenuKeys(frame, options, result, latch);

        frame.pack();
        frame.setLocationRelativeTo(null);
        activeFrame = frame;
        frame.setVisible(true);
        startMenuMusic();
    }

    private void bindMenuKeys(JFrame frame, String[] options,
                              AtomicInteger result, CountDownLatch latch) {
        JComponent root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeMenu");
        root.getActionMap().put("closeMenu", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                finish(frame, exitIndex(options), result, latch);
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "toggleFullScreen");
        root.getActionMap().put("toggleFullScreen", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                toggleFullScreen(frame);
            }
        });
    }

    /** F11 or the drawn box toggles full screen, or maximized when unsupported. */
    private void toggleFullScreen(JFrame frame) {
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

            // Native decorations are restored asynchronously after leaving
            // full screen. Set the old bounds on the next EDT pass, otherwise
            // the content pane keeps the undecorated size and the menu layout
            // lands a few pixels off.
            final Rectangle restore = windowedBounds;
            final Dimension content = windowedContentSize;
            EventQueue.invokeLater(() -> {
                // Decorations come back asynchronously. Rebuild the outer size
                // from the original content size and the *current* insets, so
                // the art and hotspots land exactly where they started. A
                // second pass handles the native full-screen exit callback
                // that runs after the first EDT event.
                restoreWindowedSize(frame, restore, content);
                EventQueue.invokeLater(() ->
                        restoreWindowedSize(frame, restore, content));
            });
            return;
        }

        windowedBounds = frame.getBounds();
        windowedContentSize = frame.getContentPane().getSize();
        fullScreenDevice = device;
        if (device.isFullScreenSupported()) {
            device.setFullScreenWindow(frame);
        } else {
            maximizedFallback = true;
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    private static void restoreWindowedSize(JFrame frame, Rectangle restore,
                                            Dimension content) {
        if (content != null) {
            Insets insets = frame.getInsets();
            frame.setSize(content.width + insets.left + insets.right,
                    content.height + insets.top + insets.bottom);
        }
        if (restore != null) {
            frame.setLocation(restore.x, restore.y);
        }
        frame.revalidate();
        frame.repaint();
    }

    /** Loop the title music while the menu is open; silence is safe. */
    private void startMenuMusic() {
        stopMenuMusic();
        try {
            menuMusic = Assets.mainMenuMusic();
            if (menuMusic != null) {
                menuMusic.loop(Clip.LOOP_CONTINUOUSLY);
                menuMusic.start();
            }
        } catch (RuntimeException e) {
            stopMenuMusic();
        }
    }

    private void stopMenuMusic() {
        Clip clip = menuMusic;
        menuMusic = null;
        if (clip == null) {
            return;
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.close();
        } catch (RuntimeException ignored) {
            // audio is optional
        }
    }

    private void addImageHotspots(JLayeredPane layered, JPanel layer,
                                  BufferedImage art, Dimension size,
                                  JFrame frame, AtomicInteger result,
                                  CountDownLatch latch) {
        if (art == null) {
            return;
        }
        for (ImageHotspot spot : IMAGE_HOTSPOTS) {
            ImageHotspotButton button = new ImageHotspotButton(spot);
            button.setOpaque(false);
            button.setContentAreaFilled(false);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setToolTipText("Art button: " + spot.name);
            if ("Options".equalsIgnoreCase(spot.name)) {
                button.addActionListener(e ->
                        showArtDialog(Assets.image("ui/options.png"), 0, false));
            } else if ("Load".equalsIgnoreCase(spot.name)) {
                button.addActionListener(e ->
                        showArtDialog(Assets.image("ui/continue-load.png"), 0, false));
            } else {
                button.addActionListener(e -> finish(frame, spot.pick, result, latch));
            }
            layer.add(button);
        }

        ImageHotspotButton windowButton = new ImageHotspotButton(WINDOW_HOTSPOT);
        windowButton.setOpaque(false);
        windowButton.setContentAreaFilled(false);
        windowButton.setBorderPainted(false);
        windowButton.setFocusPainted(false);
        windowButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        windowButton.setToolTipText("Art button: Fullscreen (F11)");
        windowButton.addActionListener(e -> toggleFullScreen(frame));
        layer.add(windowButton);

        layoutHotspots(layer, art, size.width, size.height);
    }

    /**
     * Show a centered art screen (opening logo, Options, Load) in a modal
     * dialog. A positive autoCloseMs closes it on its own; zero waits for a
     * click or Esc/Enter/Space. Missing art is safe and returns immediately.
     */
    private void showArtDialog(BufferedImage art, int autoCloseMs, boolean onTop) {
        if (art == null) {
            return;
        }
        JDialog dialog = new JDialog(activeFrame, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        if (onTop) {
            dialog.setAlwaysOnTop(true);
        }

        ArtPanel panel = new ArtPanel(art);
        dialog.setContentPane(panel);

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int maxWidth = Math.max(320, Math.min(900, screen.width - 80));
        int maxHeight = Math.max(240, Math.min(700, screen.height - 80));
        double scale = Math.min((double) maxWidth / art.getWidth(),
                (double) maxHeight / art.getHeight());
        int width = Math.max(1, (int) Math.round(art.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(art.getHeight() * scale));
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(activeFrame);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dialog.dispose();
            }
        });

        JComponent root = dialog.getRootPane();
        AbstractAction close = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        };
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "artClose");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "artClose");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "artClose");
        root.getActionMap().put("artClose", close);

        if (autoCloseMs > 0) {
            Timer timer = new Timer(autoCloseMs, e -> dialog.dispose());
            timer.setRepeats(false);
            timer.start();
        }

        dialog.setVisible(true);
    }

    /** Paints one art image centered on a black background. */
    private static final class ArtPanel extends JPanel {
        private final BufferedImage art;

        ArtPanel(BufferedImage art) {
            this.art = art;
            setBackground(Color.BLACK);
            setOpaque(true);
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (art == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                double scale = Math.min((double) getWidth() / art.getWidth(),
                        (double) getHeight() / art.getHeight());
                int width = Math.max(1, (int) Math.round(art.getWidth() * scale));
                int height = Math.max(1, (int) Math.round(art.getHeight() * scale));
                g2.drawImage(art, (getWidth() - width) / 2,
                        (getHeight() - height) / 2, width, height, null);
                g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
                g2.setColor(new Color(230, 230, 230, 185));
                g2.drawString("Click or press Esc to continue", 12, getHeight() - 12);
            } finally {
                g2.dispose();
            }
        }
    }

    /** Recalculate art-button positions for the current window or full-screen size. */
    private void layoutHotspots(JPanel layer, BufferedImage art, int width, int height) {
        layer.setBounds(0, 0, width, height);
        if (art == null || width <= 0 || height <= 0) {
            return;
        }
        Rectangle drawn = imageRect(art, width, height);
        for (java.awt.Component component : layer.getComponents()) {
            if (!(component instanceof ImageHotspotButton)) {
                continue;
            }
            ImageHotspotButton button = (ImageHotspotButton) component;
            ImageHotspot spot = button.spot;
            int x = drawn.x + (int) Math.round(spot.x * drawn.width / (double) art.getWidth());
            int y = drawn.y + (int) Math.round(spot.y * drawn.height / (double) art.getHeight());
            int w = Math.max(12, (int) Math.round(spot.width * drawn.width / (double) art.getWidth()));
            int h = Math.max(12, (int) Math.round(spot.height * drawn.height / (double) art.getHeight()));
            button.setBounds(x, y, w, h);
        }
    }

    /** Pin our numbered menu to the image's bottom-right at a fixed compact size. */
    private static void layoutMenu(JPanel layer, JPanel menu, BufferedImage art,
                                   int width, int height) {
        layer.setBounds(0, 0, width, height);
        if (width <= 0 || height <= 0) {
            return;
        }
        Rectangle drawn = art == null
                ? new Rectangle(0, 0, width, height)
                : imageRect(art, width, height);
        int panelWidth = Math.min(MENU_PANEL_WIDTH,
                Math.max(240, drawn.width - MENU_MARGIN * 2));
        int panelHeight = Math.min(MENU_PANEL_HEIGHT,
                Math.max(160, drawn.height - MENU_MARGIN * 2));
        int x = drawn.x + drawn.width - panelWidth - MENU_MARGIN;
        int y = drawn.y + drawn.height - panelHeight - MENU_MARGIN;
        x = Math.max(MENU_MARGIN, Math.min(x, width - panelWidth - MENU_MARGIN));
        y = Math.max(MENU_MARGIN, Math.min(y, height - panelHeight - MENU_MARGIN));
        menu.setBounds(x, y, panelWidth, panelHeight);
    }

    /** A comfortable size that matches the image's shape and fits the screen. */
    private static Dimension menuSize(BufferedImage art) {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int maxWidth = Math.max(480, Math.min(760, screen.width - 80));
        int maxHeight = Math.max(360, Math.min(540, screen.height - 80));
        if (art == null) {
            return new Dimension(Math.min(800, maxWidth), Math.min(560, maxHeight));
        }

        double aspect = (double) art.getWidth() / art.getHeight();
        int width = maxWidth;
        int height = (int) Math.round(width / aspect);
        if (height > maxHeight) {
            height = maxHeight;
            width = (int) Math.round(height * aspect);
        }
        return new Dimension(width, height);
    }

    /** The exact rectangle where the scaled image is drawn inside the panel. */
    private static Rectangle imageRect(BufferedImage art, int width, int height) {
        double scale = Math.min((double) width / art.getWidth(),
                (double) height / art.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(art.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(art.getHeight() * scale));
        return new Rectangle((width - drawWidth) / 2, (height - drawHeight) / 2,
                drawWidth, drawHeight);
    }

    /** Closing the window behaves like the Exit option when there is one. */
    private static int exitIndex(String[] options) {
        for (int i = 0; i < options.length; i++) {
            if ("Exit".equalsIgnoreCase(options[i].trim())) {
                return i + 1;
            }
        }
        return 1;
    }

    private void finish(JFrame frame, int choice,
                        AtomicInteger result, CountDownLatch latch) {
        int pick = choice > 0 ? choice : 1;
        if (result.compareAndSet(-1, pick)) {
            releaseFullScreen(frame);
            stopMenuMusic();
            latch.countDown();
            if (frame != null) {
                frame.dispose();
            }
            if (activeFrame == frame) {
                activeFrame = null;
            }
        }
    }

    private void releaseFullScreen(JFrame frame) {
        if (frame == null) {
            return;
        }
        if (fullScreenDevice != null && fullScreenDevice.getFullScreenWindow() == frame) {
            fullScreenDevice.setFullScreenWindow(null);
        }
        if (maximizedFallback) {
            frame.setExtendedState(JFrame.NORMAL);
            maximizedFallback = false;
        }
        fullScreenDevice = null;
    }

    @Override
    public void close() {
        closeStory();
        JFrame frame = activeFrame;
        if (frame != null) {
            releaseFullScreen(frame);
            stopMenuMusic();
            activeFrame = null;
            EventQueue.invokeLater(frame::dispose);
        }
    }

    private StoryPanel story() {
        if (story == null) {
            story = new StoryPanel();
            story.setExitAction(this::exitProgram);
        }
        return story;
    }

    private void exitProgram() {
        closeStory();
        JFrame frame = activeFrame;
        activeFrame = null;
        stopMenuMusic();
        if (frame != null) {
            releaseFullScreen(frame);
            frame.dispose();
        }
        System.exit(0);
    }

    private void closeStory() {
        StoryPanel panel = story;
        story = null;
        if (panel != null) {
            panel.close();
        }
    }

    // ---------- story presentation is windowed; rules stay untouched ----------
    @Override
    public String readLine() {
        return console.readLine();
    }

    @Override
    public int choose(String question, String... options) {
        if (battleActive && story != null) {
            return story.battleChoose(question, options);
        }
        return story().choose(question, options);
    }

    @Override
    public void pause() {
        story().pause();
    }

    @Override
    public void rule(char character) {
        // The Swing battle screen draws its own separators.
        if (battleActive) {
            return;
        }
        console.rule(character);
    }

    @Override
    public void banner(String... lines) {
        // The title screen is the main-menu banner in GUI mode. Never open a
        // story window (or print a console banner) before the main menu.
        if (isMainMenuBanner(lines)) {
            return;
        }
        story().banner(lines);
    }

    private static boolean isMainMenuBanner(String[] lines) {
        if (lines == null) {
            return false;
        }
        for (String line : lines) {
            if (line != null && "Main Menu".equalsIgnoreCase(line.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void scene(String place) {
        story().scene(place);
    }

    @Override
    public void narrate(String text) {
        story().narrate(text);
    }

    @Override
    public void action(String text) {
        story().action(text);
    }

    @Override
    public void say(String speaker, String emotion, String text) {
        story().say(speaker, emotion, text);
    }

    @Override
    public void message(String text) {
        if (battleActive && story != null) {
            story.battleLog(text);
            return;
        }
        console.message(text);
    }

    @Override
    public void write(String text) {
        if (battleActive && story != null) {
            story.battleLog(text);
            return;
        }
        console.write(text);
    }

    @Override
    public void storyLine(String text) {
        story().narrate(text);
    }

    @Override
    public void narrateBlack(String text) {
        story().narrateBlack(text);
    }

    @Override
    public void narrateSlow(String text) {
        story().narrateSlow(text);
    }

    @Override
    public void narrateHighlighted(String text) {
        story().narrateHighlighted(text);
    }

    @Override
    public void glitch() {
        story().glitch();
    }

    @Override
    public void battleStart(Battle battle) {
        battleActive = true;
        story().battleStart(battle);
    }

    @Override
    public void battleEnd() {
        battleActive = false;
        if (story != null) {
            story.battleEnd();
        }
    }

    @Override
    public void thanks() {
        console.thanks();
    }

    /** Draws the image at the computed scaled size, centred and never cropped. */
    private static class BackgroundPanel extends JPanel {
        private final BufferedImage image;

        BackgroundPanel(BufferedImage image) {
            this.image = image;
            setBackground(new Color(16, 16, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) {
                return;
            }
            Rectangle drawn = imageRect(image, getWidth(), getHeight());
            g.drawImage(image,
                    drawn.x,
                    drawn.y,
                    drawn.width,
                    drawn.height,
                    this);
        }

        @Override
        public Dimension getPreferredSize() {
            return menuSize(image);
        }
    }

    private static class ImageHotspot {
        final String name;
        final int x;
        final int y;
        final int width;
        final int height;
        final int pick;

        ImageHotspot(String name, int x, int y, int width, int height, int pick) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.pick = pick;
        }
    }

    private static class ImageHotspotButton extends JButton {
        final ImageHotspot spot;

        ImageHotspotButton(ImageHotspot spot) {
            this.spot = spot;
        }
    }
}
