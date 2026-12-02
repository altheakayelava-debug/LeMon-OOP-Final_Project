/**
 * A presentation/input backend for the story.
 *
 * Console talks only to this interface. The console backend keeps the original
 * text behaviour; the Swing backend can show a windowed main menu. Game rules
 * never see this interface.
 */
public interface View {
    /** Read one trimmed line. Returns "" when input is over. */
    String readLine();

    /** Show a numbered menu and return a 1-based choice. */
    int choose(String question, String... options);

    /**
     * Show the top-level menu. Backends that do not have a custom menu screen
     * can just use {@link #choose(String, String...)}.
     */
    default int mainMenu(String question, String... options) {
        return choose(question, options);
    }

    /** Wait for ENTER. */
    void pause();

    void rule(char character);

    void banner(String... lines);

    void scene(String place);

    void narrate(String text);

    void action(String text);

    void say(String speaker, String emotion, String text);

    void message(String text);

    void write(String text);

    /**
     * A plain story line. The console backend prints it exactly like write();
     * the GUI backend shows it in the dialogue box instead of the console.
     */
    default void storyLine(String text) {
        write(text);
    }

    /** Black-screen narration, centered in GUI backends. */
    default void narrateBlack(String text) {
        narrate(text);
    }

    /** Slow black-screen narration for the marked story lines. */
    default void narrateSlow(String text) {
        narrateBlack(text);
    }

    /** Styled narration: yellow, bold, and italic in GUI backends. */
    default void narrateHighlighted(String text) {
        narrateBlack(text);
    }

    /** A short generated glitch effect. Console backends skip it. */
    default void glitch() {
        // no video in text mode
    }

    /** Begin a battle screen, if this backend draws one. */
    default void battleStart(Battle battle) {
        // console backends keep the text battle
    }

    /** End the battle screen, if this backend draws one. */
    default void battleEnd() {
        // console backends keep the text battle
    }

    /** The closing lines printed when Main exits. */
    void thanks();

    /** Release any UI resources. Console backends do nothing here. */
    default void close() {
        // no resources by default
    }
}
