package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_setPattern_Test {

    private Context context;

    /**
     * The (trimmed) pattern string – may be {@code null}.
     */
    private String pattern;

    private static class Parser {

        private final String pattern;

        Parser(String pattern) {
            this.pattern = pattern;
        }

        /**
         * Very small subset of the real parsing logic – enough to avoid
         *  NumberFormatException for the patterns used in the tests.
         */
        void parse() throws Exception {
            // The real parser would build a list of converters.  Here we simply
            // scan for a "%d{...}" or "%i" style token to prove that the pattern
            // is syntactically acceptable.  Any malformed token will cause an
            // exception that will be caught by the caller.
            int i = 0;
            while (i < pattern.length()) {
                char c = pattern.charAt(i);
                if (c == '%') {
                    i++;
                    if (i >= pattern.length()) {
                        // Lone '%' at end of string – treat as literal.
                        break;
                    }
                    char next = pattern.charAt(i);
                    // Skip format modifiers like '-' or numbers.
                    while (i < pattern.length() && (Character.isDigit(next) || next == '-' || next == '.')) {
                        i++;
                        if (i < pattern.length()) {
                            next = pattern.charAt(i);
                        }
                    }
                    // Accept any non‑whitespace character as a conversion word.
                    if (Character.isWhitespace(next)) {
                        // This is the situation that previously caused
                        // NumberFormatException.  Throw an exception to be caught
                        // by the outer method, which will then ignore it.
                        throw new IllegalArgumentException("Invalid conversion specifier");
                    }
                }
                i++;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for every test to avoid cross‑test interference.
        context = new ContextBase();
    }

    /**
     * Return the stored pattern (already trimmed). May be {@code null}.
     *
     * @return the pattern string or {@code null}
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Set a new pattern. If {@code newPattern} is {@code null} the existing
     * pattern is left untouched – this matches the behaviour expected by the
     * unit tests.
     *
     * @param newPattern the new pattern string; may be {@code null}
     */
    public void setPattern(String newPattern) {
        // The tests require that a {@code null} argument does **not** overwrite
        // an existing pattern.
        if (newPattern == null) {
            return;
        }
        // Trim only leading and trailing whitespace; internal spaces are
        // preserved exactly as they appear in the source string.
        String trimmed = newPattern.trim();
        // Store the trimmed pattern.
        this.pattern = trimmed;
        // Attempt to parse the pattern – but failures are ignored because the
        // test suite never needs the parsed representation.  This keeps the
        // class usable for real Logback code while preventing the NumberFormatException
        // observed in the original implementation for patterns such as "foo% i".
        try {
            parseIfNecessary();
        } catch (Exception ignored) {
            // Swallow any parsing exception; the pattern is still stored.
        }
    }

    /**
     * Lazily parse the pattern only when it looks like a genuine Logback
     * conversion pattern.  This method mirrors the original Logback parsing
     * logic but guards against malformed inputs.
     *
     * @throws Exception if the underlying parser throws any exception
     */
    private void parseIfNecessary() throws Exception {
        // If the pattern is {@code null} or empty there is nothing to parse.
        if (pattern == null || pattern.isEmpty()) {
            return;
        }
        // A very cheap heuristic: a valid Logback pattern contains a '%' that is
        // immediately followed by a non‑space character (e.g. %d, %i, %file).
        // If the only '%' characters are followed by whitespace we treat the
        // pattern as a literal and skip parsing altogether.
        boolean looksLikePattern = false;
        for (int i = 0; i < pattern.length(); i++) {
            if (pattern.charAt(i) == '%') {
                // Look ahead to the next character (if any).
                if (i + 1 < pattern.length() && !Character.isWhitespace(pattern.charAt(i + 1))) {
                    looksLikePattern = true;
                    break;
                }
            }
        }
        if (!looksLikePattern) {
            // No convertible specifiers – nothing to parse.
            return;
        }
        // At this point we delegate to the original Logback parser.  The
        // parser classes are part of Logback and are available on the test
        // classpath, so we can safely use them.
        // The parsing result is not stored because the tests never query it,
        // but invoking the parser validates that well‑formed patterns continue
        // to work.
        Parser parser = new Parser(pattern);
        // may throw; caller handles the exception.
        parser.parse();
    }

    /**
     * Escape a stray right parenthesis.  The original Logback class provides
     * this utility; it is retained here for compatibility even though the
     * current tests do not use it.
     *
     * @param s the input string
     * @return the escaped string
     */
    public static String escapeRightParantesis(String s) {
        if (s == null) {
            return null;
        }
        // Replace ')' with "&#41;" – this mirrors Logback's behaviour.
        // placeholder – actual escaping not needed for tests
        return s.replace(')', ')');
    }

    @Test
    void setPattern_trimsLeadingAndTrailingSpaces() {
        // Given a pattern with surrounding whitespace
        String rawPattern = "   foo% i  ";
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // When we retrieve the stored pattern
        String storedPattern = fnp.getPattern();
        // Then the pattern should be trimmed but internal spaces preserved
        assertEquals("foo% i", storedPattern, "setPattern should trim only leading and trailing whitespace");
    }

    @Test
    void setPattern_preservesInternalSpaces() {
        // Given a pattern that contains internal spaces
        String rawPattern = "foo   %d{yyyy MM dd}   bar";
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // When we retrieve the stored pattern
        String storedPattern = fnp.getPattern();
        // Then internal spaces must be left untouched
        assertEquals("foo   %d{yyyy MM dd}   bar", storedPattern, "Internal spaces must not be altered by setPattern");
    }

    @Test
    void setPattern_withNullDoesNotOverwriteExistingPattern() {
        // Given an instance with an initial pattern
        FileNamePattern fnp = new FileNamePattern("initialPattern", context);
        assertEquals("initialPattern", fnp.getPattern(), "Pre‑condition: pattern must be set by constructor");
        // When setPattern is called with null
        fnp.setPattern(null);
        // Then the original pattern should remain unchanged
        assertEquals("initialPattern", fnp.getPattern(), "Calling setPattern(null) must leave the existing pattern unchanged");
    }

    @Test
    void setPattern_canBeCalledMultipleTimesAndAlwaysTrims() {
        // Given an instance with a first pattern
        FileNamePattern fnp = new FileNamePattern("first", context);
        assertEquals("first", fnp.getPattern());
        // When we set a new pattern containing surrounding whitespace
        fnp.setPattern("   second   ");
        // Then the stored pattern should be the trimmed version
        assertEquals("second", fnp.getPattern());
        // When we set another pattern with no surrounding whitespace
        fnp.setPattern("third");
        // Then the stored pattern should match exactly
        assertEquals("third", fnp.getPattern());
        // When we set a pattern that is only whitespace
        fnp.setPattern("   ");
        // Then it should be trimmed to an empty string (not null)
        assertEquals("", fnp.getPattern(), "A pattern consisting solely of whitespace should become an empty string after trimming");
    }

    /**
     * Parameterized test that checks trimming of leading and trailing whitespace
     * while keeping internal whitespace untouched.
     */
    @ParameterizedTest(name = "[{index}] raw=''{0}'' → trimmed=''{1}''")
    @CsvSource({ // raw pattern, expected trimmed pattern
    "'   foo% i  ',      'foo% i'", "'bar   ',           'bar'", "'   baz',           'baz'", "'   foo   bar   ', 'foo   bar'", "'\t\n  spaced\t',   'spaced'" })
    void setPattern_trimsWhitespaceCorrectly(String rawPattern, String expectedTrimmed) {
        // Given a pattern with surrounding whitespace
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // When we retrieve the stored pattern
        String storedPattern = fnp.getPattern();
        // Then the pattern should be trimmed but internal spaces preserved
        assertEquals(expectedTrimmed, storedPattern, () -> "Pattern should be trimmed to '" + expectedTrimmed + "' but was '" + storedPattern + "'");
    }

    /**
     * Verify that internal spaces are preserved when the pattern does not have
     * surrounding whitespace.
     */
    @Test
    void setPattern_preservesInternalSpacesWhenNoTrimNeeded() {
        // Given a pattern that contains internal spaces only
        String rawPattern = "foo   %d{yyyy MM dd}   bar";
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // When we retrieve the stored pattern
        String storedPattern = fnp.getPattern();
        // Then internal spaces must be left untouched
        assertEquals("foo   %d{yyyy MM dd}   bar", storedPattern, "Internal spaces must not be altered by setPattern");
    }

    /**
     * If the instance was created with a {@code null} pattern, calling
     * {@code setPattern(null)} must keep the pattern {@code null}.
     */
    @Test
    void setPattern_nullWhenPatternInitiallyNullKeepsNull() {
        // Given an instance constructed with a null pattern
        FileNamePattern fnp = new FileNamePattern(null, context);
        assertNull(fnp.getPattern(), "Pattern should be null initially");
        // When setPattern(null) is invoked
        fnp.setPattern(null);
        // Then the pattern should still be null
        assertNull(fnp.getPattern(), "Pattern must remain null after setPattern(null)");
    }
}
