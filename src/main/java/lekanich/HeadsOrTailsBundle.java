package lekanich;

import com.intellij.AbstractBundle;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.PropertyKey;

public class HeadsOrTailsBundle extends AbstractBundle {
    /**
     * The {@link java.util.ResourceBundle} path.
     */
    @NonNls
    private static final String BUNDLE_NAME = "messages.HeadsOrTailsBundle";
    private static final String INTRO_KEY_PREFIX = "heads.or.tails.intro.m";

    /**
     * The {@link java.util.ResourceBundle} instance.
     */
    private static final HeadsOrTailsBundle BUNDLE = new HeadsOrTailsBundle();

    private HeadsOrTailsBundle() {
        super(BUNDLE_NAME);
    }

    public static String message(@PropertyKey(resourceBundle = BUNDLE_NAME) final String key, final Object... params) {
        return BUNDLE.getMessage(key, params);
    }

    /**
     * Counts the intro lines: keys {@code heads.or.tails.intro.m0}, {@code m1}, ... until a key is missing.
     */
    public static int getFunnyIntrosSize() {
        int size = 0;
        while (BUNDLE.containsKey(INTRO_KEY_PREFIX + size)) {
            size++;
        }
        return size;
    }

    public static String getFunnyIntrosByIndex(final int index) {
        return BUNDLE.getMessage(INTRO_KEY_PREFIX + index);
    }
}
