import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.awt.image.BufferedImage;

/**
 * Loads art without ever crashing the game when a file is missing.
 *
 * Order: classpath resource (good for a future JAR), then assets/ beside the
 * current folder (VS Code), then assets/ beside the compiled classes folder
 * (java -cp out Main from another folder).
 */
public final class Assets {
    public static final String MAIN_MENU = "main-menu.png";
    public static final String MAIN_MENU_MUSIC = "main-menu.wav";
    public static final String TEXT_BOX = "ui/text-box.png";

    private static final Map<String, BufferedImage> images = new HashMap<>();
    private static BufferedImage mainMenu;

    private Assets() {
        // only static helpers
    }

    /** The title-screen art, or null when it is not available. */
    public static BufferedImage mainMenu() {
        if (mainMenu == null) {
            mainMenu = load(MAIN_MENU);
        }
        return mainMenu;
    }

    /** The title-screen music clip, or null when audio is unavailable. */
    public static Clip mainMenuMusic() {
        return loadClip(MAIN_MENU_MUSIC);
    }

    /** Load any image under assets/ using a forward-slash relative path. */
    public static synchronized BufferedImage image(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        if (images.containsKey(path)) {
            return images.get(path);
        }
        BufferedImage result = load(path);
        images.put(path, result);
        return result;
    }

    /** Load any WAV clip under assets/ using a forward-slash relative path. */
    public static Clip music(String path) {
        return path == null || path.isEmpty() ? null : loadClip(path);
    }

    private static Clip loadClip(String name) {
        AudioInputStream stream = openAudio(name);
        if (stream == null) {
            return null;
        }
        AudioInputStream playable = stream;
        AudioFormat format = stream.getFormat();
        if (format.getSampleSizeInBits() != 8
                && format.getSampleSizeInBits() != 16) {
            AudioFormat pcm16 = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    format.getSampleRate(), 16, format.getChannels(),
                    format.getChannels() * 2, format.getSampleRate(), false);
            try {
                playable = AudioSystem.getAudioInputStream(pcm16, stream);
            } catch (Exception ignored) {
                playable = stream;              // let Clip.open decide
            }
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(playable);
            return clip;
        } catch (Exception e) {
            try {
                playable.close();
            } catch (IOException ignored) {
                // audio is optional
            }
            if (playable != stream) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                    // audio is optional
                }
            }
            return null;
        }
    }

    private static AudioInputStream openAudio(String name) {
        URL classpath = Assets.class.getResource("/assets/" + name);
        if (classpath != null) {
            try {
                return AudioSystem.getAudioInputStream(classpath);
            } catch (Exception ignored) {
                // try the local file below
            }
        }

        File local = new File("assets", name);
        if (local.isFile()) {
            try {
                return AudioSystem.getAudioInputStream(local);
            } catch (Exception ignored) {
                // try the copy beside the classes below
            }
        }

        File besideClasses = besideClasses(name);
        if (besideClasses != null && besideClasses.isFile()) {
            try {
                return AudioSystem.getAudioInputStream(besideClasses);
            } catch (Exception ignored) {
                // no usable audio
            }
        }
        return null;
    }

    private static BufferedImage load(String name) {
        BufferedImage fromClasspath = loadClasspath(name);
        if (fromClasspath != null) {
            return fromClasspath;
        }

        File local = new File("assets", name);
        BufferedImage fromLocal = loadFile(local);
        if (fromLocal != null) {
            return fromLocal;
        }

        File besideClasses = besideClasses(name);
        return besideClasses == null ? null : loadFile(besideClasses);
    }

    private static BufferedImage loadClasspath(String name) {
        String path = "/assets/" + name;
        try (InputStream in = Assets.class.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            return ImageIO.read(in);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static BufferedImage loadFile(File file) {
        if (!file.isFile()) {
            return null;
        }
        try {
            return ImageIO.read(file);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static File besideClasses(String name) {
        try {
            URL location = Assets.class.getProtectionDomain().getCodeSource().getLocation();
            File classes = new File(location.toURI());
            File root = classes.getParentFile();
            return root == null ? null : new File(new File(root, "assets"), name);
        } catch (Exception e) {
            return null;
        }
    }
}
