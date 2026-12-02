import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Objects;

/**
 * The original text backend: prints to System.out and reads from System.in.
 * All wrapping and menu logic lived in Console before the view layer was added.
 */
public class ConsoleView implements View {
    /** How many characters fit on one line before we wrap. */
    private static final int WIDTH = 78;
    private static final int TEXT_WIDTH = 68;      // the 6 spaces of indentation are not counted
    private static final String INDENT = "      ";

    private final BufferedReader in =
            new BufferedReader(new InputStreamReader(System.in));
    private boolean inputEnded = false;

    // Consecutive dash lines from one speaker stay visually grouped here,
    // even though the story source now splits them into separate calls for
    // the GUI textboxes.
    private boolean lastWasSay;
    private String lastSpeaker;
    private String lastEmotion;

    @Override
    public String readLine() {
        if (inputEnded) {
            return "";
        }
        try {
            String line = in.readLine();
            if (line == null) {
                inputEnded = true;
                return "";
            }
            return line.trim();
        } catch (IOException e) {
            inputEnded = true;
            return "";
        }
    }

    @Override
    public int choose(String question, String... options) {
        resetSpeaker();
        while (true) {
            System.out.println();
            System.out.println("  " + question);
            System.out.println();
            for (int i = 0; i < options.length; i++) {
                System.out.println("    [" + (i + 1) + "] " + options[i]);
            }
            System.out.println();
            System.out.print("  > ");
            String answer = readLine();
            if (inputEnded) {
                return 1;                       // no keyboard left: take the first option
            }
            try {
                int pick = Integer.parseInt(answer);
                if (pick >= 1 && pick <= options.length) {
                    return pick;
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("  Please type a number from 1 to " + options.length + ".");
        }
    }

    @Override
    public void pause() {
        resetSpeaker();
        System.out.println();
        System.out.print("  (press ENTER to continue)");
        readLine();
        System.out.println();
    }

    @Override
    public void rule(char character) {
        resetSpeaker();
        System.out.print("  ");
        for (int i = 0; i < WIDTH - 2; i++) {
            System.out.print(character);
        }
        System.out.println();
    }

    @Override
    public void banner(String... lines) {
        resetSpeaker();
        System.out.println();
        rule('=');
        for (String line : lines) {
            if (line.isEmpty()) {
                System.out.println();
            } else {
                System.out.println("   " + line);
            }
        }
        rule('=');
        System.out.println();
    }

    @Override
    public void scene(String place) {
        resetSpeaker();
        System.out.println();
        rule('-');
        System.out.println("  " + place);
        rule('-');
    }

    @Override
    public void narrate(String text) {
        resetSpeaker();
        System.out.println();
        printParagraphs(text);
    }

    @Override
    public void action(String text) {
        resetSpeaker();
        System.out.println();
        ArrayList<String> rows = wrap(text == null ? "" : text, TEXT_WIDTH - 2);
        for (int i = 0; i < rows.size(); i++) {
            System.out.println(INDENT + (i == 0 ? "" : "  ") + rows.get(i));
        }
    }

    @Override
    public void say(String speaker, String emotion, String text) {
        boolean same = lastWasSay
                && Objects.equals(speaker, lastSpeaker)
                && Objects.equals(emotion, lastEmotion);
        if (!same) {
            System.out.println();
            System.out.println("  " + speaker
                    + (emotion == null || emotion.isEmpty() ? "" : " (" + emotion + ")"));
        }
        printParagraphs(text);
        lastWasSay = true;
        lastSpeaker = speaker;
        lastEmotion = emotion;
    }

    @Override
    public void message(String text) {
        resetSpeaker();
        for (String row : wrap(text, TEXT_WIDTH)) {
            System.out.println(INDENT + row);
        }
    }

    @Override
    public void write(String text) {
        resetSpeaker();
        System.out.println("  " + text);
    }

    @Override
    public void thanks() {
        resetSpeaker();
        System.out.println();
        System.out.println("  Thanks for playing!");
        System.out.println();
    }

    /** End a same-speaker run so the next line gets a fresh header. */
    private void resetSpeaker() {
        lastWasSay = false;
        lastSpeaker = null;
        lastEmotion = null;
    }

    private void printParagraphs(String text) {
        String[] paragraphs = text.split("\n");
        for (String paragraph : paragraphs) {
            if (paragraph.trim().isEmpty()) {
                System.out.println();
                continue;
            }
            for (String row : wrap(paragraph, TEXT_WIDTH)) {
                System.out.println(INDENT + row);
            }
        }
    }

    /** Break a paragraph into rows that fit, without cutting words. */
    private ArrayList<String> wrap(String text, int width) {
        ArrayList<String> rows = new ArrayList<>();
        String[] words = text.split(" ");
        String row = "";
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (row.isEmpty()) {
                row = word;
            } else if (row.length() + 1 + word.length() <= width) {
                row += " " + word;
            } else {
                rows.add(row);
                row = word;
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }
        return rows;
    }
}
