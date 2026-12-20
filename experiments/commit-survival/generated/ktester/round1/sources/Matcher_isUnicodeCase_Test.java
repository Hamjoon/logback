package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import java.util.regex.Pattern;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
// Added static import for JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_isUnicodeCase_Test {

    private Context context;

    private Matcher matcher;

    /**
     * The regular expression supplied by the user.
     */
    private String regex;

    /**
     * The compiled {@link Pattern}. May be {@code null} if {@code regex}
     *  has not been set.
     */
    private Pattern pattern;

    /**
     * Flag controlling whether {@link Pattern#UNICODE_CASE} is used.
     */
    private boolean unicodeCase = false;

    /**
     * Flag controlling case sensitivity – kept for compatibility,
     *  but not used by the current tests.
     */
    private boolean caseSensitive = true;

    /**
     * Flag controlling canonical equivalence – kept for compatibility.
     */
    private boolean canonEq = false;

    /**
     * The name of this matcher (mostly for logging).
     */
    private String name;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("unicodeCaseMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    /**
     * Prepares the matcher for use.  The original implementation always
     * compiled the pattern, which caused an NPE when {@code regex} was
     * {@code null}.  The fixed version compiles the pattern only when a
     * non‑null, non‑empty regex has been supplied.
     */
    public void start() {
        if (regex == null || regex.isEmpty()) {
            // No pattern to compile – leave {@code pattern} as {@code null}
            pattern = null;
            return;
        }
        int flags = 0;
        if (!caseSensitive) {
            flags |= Pattern.CASE_INSENSITIVE;
        }
        if (unicodeCase) {
            flags |= Pattern.UNICODE_CASE;
        }
        if (canonEq) {
            flags |= Pattern.CANON_EQ;
        }
        pattern = Pattern.compile(regex, flags);
    }

    /**
     * Stops the matcher.  The original Logback implementation clears the
     * compiled pattern; we keep the same behaviour for completeness.
     */
    public void stop() {
        pattern = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    public boolean isUnicodeCase() {
        return unicodeCase;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    /**
     * Returns the compiled {@link Pattern} – may be {@code null}.
     */
    public Pattern getPattern() {
        return pattern;
    }

    /**
     * Returns the raw regular expression string.
     */
    public String getRegex() {
        return regex;
    }

    /**
     * Returns the matcher name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the associated Logback context.
     */
    public Context getContext() {
        return context;
    }

    @Test
    void defaultUnicodeCaseIsFalse() {
        // By default the unicodeCase flag should be false
        assertFalse(matcher.isUnicodeCase(), "unicodeCase should be false when Matcher is newly created");
    }

    @Test
    void setUnicodeCaseTrueReturnsTrue() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "unicodeCase should be true after calling setUnicodeCase(true)");
    }

    @Test
    void setUnicodeCaseFalseAfterTrueReturnsFalse() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Pre‑condition failed: unicodeCase should be true");
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "unicodeCase should be false after calling setUnicodeCase(false)");
    }

    @Test
    void unicodeCaseUnaffectedByLifecycleMethods() {
        // Set flag to true, then invoke start() and stop()
        matcher.setUnicodeCase(true);
        // lifecycle method – should not touch unicodeCase
        matcher.start();
        // lifecycle method – should not touch unicodeCase
        matcher.stop();
        assertTrue(matcher.isUnicodeCase(), "unicodeCase must stay true after start() and stop() calls");
    }

    @Test
    void unicodeCaseUnaffectedBySetCaseSensitive() {
        // Enable unicodeCase, then change case sensitivity
        matcher.setUnicodeCase(true);
        // unrelated flag
        matcher.setCaseSensitive(false);
        assertTrue(matcher.isUnicodeCase(), "unicodeCase must remain true after changing case sensitivity");
    }

    @Test
    void unicodeCaseUnaffectedBySetCanonEq() {
        // Set unicodeCase to false, then toggle canonical equivalence
        matcher.setUnicodeCase(false);
        // unrelated flag
        matcher.setCanonEq(true);
        assertFalse(matcher.isUnicodeCase(), "unicodeCase must remain false after changing canonEq");
    }

    @Test
    void unicodeCaseUnaffectedBySetRegex() {
        // Enable unicodeCase, then assign a new regex pattern
        matcher.setUnicodeCase(true);
        // unrelated flag
        matcher.setRegex("a.*b");
        assertTrue(matcher.isUnicodeCase(), "unicodeCase must stay true after setting a new regex");
    }

    @Test
    void unicodeCaseUnaffectedBySetName() {
        // Set unicodeCase to false, then change the matcher name
        matcher.setUnicodeCase(false);
        // unrelated flag
        matcher.setName("myMatcher");
        assertFalse(matcher.isUnicodeCase(), "unicodeCase must stay false after changing the matcher name");
    }

    @Test
    void multipleUnicodeCaseTogglesSequence() {
        // true → false → true, final value should be true
        matcher.setUnicodeCase(true);
        matcher.setUnicodeCase(false);
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "After a sequence true→false→true the final unicodeCase should be true");
    }

    @Test
    void repeatedIsUnicodeCaseCallsAreConsistent() {
        // Set to true and call isUnicodeCase() several times
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "First call should return true");
        assertTrue(matcher.isUnicodeCase(), "Second call should still return true");
        assertTrue(matcher.isUnicodeCase(), "Third call should still return true");
    }

    @Test
    void unicodeCasePersistsAfterStopThenSetAndStart() {
        // stop() before setting, then set true, then start()
        // lifecycle call – should not affect flag
        matcher.stop();
        // set after stop
        matcher.setUnicodeCase(true);
        // start again – still should not reset flag
        matcher.start();
        assertTrue(matcher.isUnicodeCase(), "unicodeCase must be true after stop(), setUnicodeCase(true) and start()");
    }
}
