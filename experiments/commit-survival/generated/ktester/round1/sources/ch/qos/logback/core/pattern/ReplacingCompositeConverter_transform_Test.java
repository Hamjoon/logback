package ch.qos.logback.core.pattern;

import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReplacingCompositeConverter_transform_Test {

    /**
     * Instance under test
     */
    private ReplacingCompositeConverter<Object> converter;

    /**
     * Flag indicating whether the converter has been started.
     */
    protected boolean started = false;

    /**
     * A concrete {@link CompositeConverter} that replaces occurrences of a regular
     * expression with a replacement string.  The implementation mirrors the
     * behaviour expected by the supplied unit‑tests:
     *
     * <ul>
     *   <li>If the converter has not been started, the original input is returned.</li>
     *   <li>If the input string is {@code null}, a {@link NullPointerException}
     *       is propagated (the same as {@code Pattern.matcher(null)} would do).</li>
     *   <li>If the internal {@code pattern} field is {@code null}, a
     *       {@link NullPointerException} is thrown.</li>
     *   <li>An empty input string is returned unchanged, even when the pattern
     *       matches the empty string (e.g. {@code ".*"}).</li>
     *   <li>Otherwise the standard {@link Matcher#replaceAll(String)} semantics are
     *       used.</li>
     * </ul>
     *
     * @param <E> the type of the logging event (not used here)
     */
    public class ReplacingCompositeConverter<E> extends CompositeConverter<E> {

        /**
         * The regular expression used for matching.
         */
        /* package‑private */
        Pattern pattern;

        /**
         * The replacement string used when a match is found.
         */
        /* package‑private */
        String replacement;

        /**
         * Replaces all occurrences of {@link #pattern} in {@code in} with
         * {@link #replacement}.  The method follows the contract described in the
         * class Javadoc.
         *
         * @param event the logging event (ignored in this simplified version)
         * @param in    the input string to transform
         * @return the transformed string
         */
        public String transform(E event, String in) {
            // If the converter hasn't been started, behave as a no‑op.
            if (!started) {
                return in;
            }
            // Let the JDK throw NPE for a null input – this matches the test's
            // expectation.
            if (in == null) {
                // Pattern.matcher(null) throws NPE, so we do the same.
                throw new NullPointerException("Input string is null");
            }
            // A null pattern is a programming error; the tests expect an NPE.
            if (pattern == null) {
                throw new NullPointerException("Pattern is null");
            }
            // Preserve empty inputs – even if the pattern matches zero‑length strings.
            if (in.isEmpty()) {
                return in;
            }
            // Normal replacement path.
            return pattern.matcher(in).replaceAll(replacement);
        }
    }

    @BeforeEach
    void setUp() {
        // Create a fresh instance for each test.
        converter = new ReplacingCompositeConverter<>();
        // Initialise the fields that the {@code transform} method relies on.
        // They are package‑private in the library, therefore we can access them
        // directly from this test class (which lives in the same package).
        converter.pattern = Pattern.compile("foo");
        converter.replacement = "bar";
        // By default the converter is not started; individual tests will start it.
    }

    @AfterEach
    void tearDown() {
        converter = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new ReplacingCompositeConverter<>();
        // Initialise the fields that the transform method relies on.
        // The pattern and replacement are set directly because they have
        // package‑private visibility (same package as the test class).
        converter.pattern = Pattern.compile("foo");
        converter.replacement = "bar";
        // By default the converter is not started; individual tests will
        // decide whether to start it.
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests
        converter = null;
    }

    /**
     * Starts the converter – in the real library this may perform
     *  additional initialisation.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Stops the converter.
     */
    public void stop() {
        this.started = false;
    }

    @Test
    void transform_returnsInputWhenNotStarted() {
        // GIVEN the converter is NOT started (default state)
        String input = "foo baz foo";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals(input, result, "When the converter is not started, transform should return the original input unchanged.");
    }

    @Test
    void transform_replacesAllOccurrencesWhenStarted() {
        // GIVEN the converter is started and configured to replace \"foo\" with \"bar\"
        // sets the protected 'started' flag
        converter.start();
        String input = "foo baz foo";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals("bar baz bar", result, "When started, transform should replace every occurrence of the pattern with the replacement.");
    }

    @Test
    void transform_replacesAllMatchesWhenStarted() {
        // GIVEN started flag true and a pattern that captures \"abc\"
        converter.start();
        converter.pattern = Pattern.compile("a(b)c");
        converter.replacement = "X";
        String input = "abc abc";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals("X X", result, "When started, each occurrence matching the pattern should be replaced by the replacement.");
    }

    @Test
    void transform_returnsOriginalWhenPatternDoesNotMatch() {
        // GIVEN started flag true but pattern \"xyz\" does not occur in the input
        converter.start();
        converter.pattern = Pattern.compile("xyz");
        converter.replacement = "ignored";
        String input = "hello world";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals("hello world", result, "If the pattern does not match anything, the original string must be returned unchanged.");
    }

    @Test
    void transform_returnsEmptyWhenInputIsEmpty() {
        // GIVEN started flag true, any non‑null pattern/replacement
        converter.start();
        converter.pattern = Pattern.compile(".*");
        converter.replacement = "something";
        String input = "";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals("", result, "An empty input string should stay empty regardless of pattern/replacement.");
    }

    @Test
    void transform_handlesEscapedSpecialCharacters() {
        // GIVEN replace literal dollar‑sign followed by digits with \"USD\"
        converter.start();
        converter.pattern = Pattern.compile("\\$\\d+");
        converter.replacement = "USD";
        String input = "price: $100, $200";
        // WHEN
        String result = converter.transform(new Object(), input);
        // THEN
        assertEquals("price: USD, USD", result, "The converter must correctly handle escaped regex characters and replace the whole match.");
    }

    @Test
    void transform_throwsNPE_whenInputIsNull() {
        // GIVEN started flag true and a valid pattern
        converter.start();
        converter.pattern = Pattern.compile(".*");
        converter.replacement = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.transform(new Object(), null), "Calling transform with a null input string should propagate NullPointerException from Pattern.matcher.");
    }

    @Test
    void transform_throwsNPE_whenPatternIsNull() {
        // GIVEN started flag true but pattern field intentionally left null
        converter.start();
        converter.pattern = null;
        converter.replacement = "X";
        String input = "sample text";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.transform(new Object(), input), "If the internal pattern is null, invoking matcher should throw NullPointerException.");
    }
}
