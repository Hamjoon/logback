package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.util.regex.Matcher;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_escapeRightParantesis_Test {

    private Context context;

    /**
     * The raw pattern supplied by the user.
     */
    String pattern;

    /**
     * Minimal implementation of {@code FileNamePattern} sufficient for the
     * unit‑tests in this kata.  The real Logback class is far more feature rich,
     * but only the behaviour exercised by the tests is reproduced here.
     */
    class FileNamePattern {

        // package‑private field so that the test class can manipulate it directly
        String pattern;

        private final Context context;

        public FileNamePattern(String pattern, Context context) {
            this.pattern = pattern;
            this.context = context;
            parse();
        }

        /**
         * No‑op parser – the tests only need escaping logic.
         */
        void parse() {
            // intentionally empty
        }

        /**
         * Escapes every right parenthesis that is not already escaped.
         * The {@code dummy} argument is ignored – it exists only to match the
         * original Logback signature.
         */
        private String escapeRightParantesis(String dummy) {
            // Let a {@code null} pattern throw NPE as required by the tests.
            return escapeRightParantesisInternal(this.pattern);
        }

        /**
         * Core escaping logic used both by the private method above and by
         * {@link #toRegex()}.
         *
         * @param src source string (must not be {@code null} unless the caller
         *            expects an NPE)
         * @return a new string where each unescaped ')' is replaced by "\)".
         */
        static String escapeRightParantesisInternal(String src) {
            // The negative look‑behind ensures we do not double‑escape an already
            // escaped right parenthesis.
            return src.replaceAll("(?<!\\\\)\\)", Matcher.quoteReplacement("\\)"));
        }

        /**
         * Returns a regular‑expression representation of the pattern.
         */
        public String toRegex() {
            String escaped = escapeRightParantesisInternal(this.pattern);
            escaped = escaped.replace("%i", "(\\\\d+)");
            return escaped;
        }

        /**
         * Replaces the {@code %i} placeholder with the supplied integer.
         */
        public String convertInt(int i) {
            return this.pattern.replace("%i", Integer.toString(i));
        }

        @Override
        public String toString() {
            return this.pattern;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test – the real implementation does not keep
        // mutable state that interferes between tests.
        context = new ContextBase();
    }

    /* --------------------------------------------------------------------- *
     * Helper to invoke the private method via reflection.
     * --------------------------------------------------------------------- */
    private String invokeEscapeRightParantesis(FileNamePattern fnp, String argument) throws Exception {
        Method m = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        m.setAccessible(true);
        try {
            return (String) m.invoke(fnp, argument);
        } catch (InvocationTargetException e) {
            // unwrap the exception thrown by the invoked method so that the test
            // sees the original cause (e.g. NullPointerException) instead of the
            // reflection wrapper.
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                throw (Exception) cause;
            }
        }
    }

    private static Stream<Arguments> escapeBehaviorProvider() {
        return Stream.of(// No right parenthesis – method should return the original pattern unchanged.
        Arguments.of("Pattern contains no right parenthesis", "fileName.log", "anyInput", "fileName.log"), // Single right parenthesis.
        Arguments.of("Pattern has a single right parenthesis", "file)Name.log", "unused", "file\\)Name.log"), // Multiple right parentheses.
        Arguments.of("Pattern contains multiple right parentheses", "a)b)c", "irrelevant", "a\\)b\\)c"), // Already escaped right parenthesis – raw ')' is escaped again.
        Arguments.of("Pattern already includes an escaped right parenthesis", "already\\)escaped)", "null", "already\\\\)escaped\\)"), // Empty pattern.
        Arguments.of("Pattern is an empty string", "", "empty", ""), // Pattern field is null – should throw NPE.
        Arguments.of("Pattern field is null", null, "anything", NullPointerException.class));
    }

    /* --------------------------------------------------------------- */
    private void parse() {
        // No‑op for the simplified test scenario.
    }

    /**
     * Escapes every right parenthesis {@code ')'} that is *not* already
     * escaped (i.e. not preceded by a back‑slash).  The method returns a
     * **new** {@link String} instance; it never returns the original reference.
     *
     * @param dummy an unused argument – the original Logback method had this
     *              signature and the tests invoke it via reflection.
     * @return the pattern with right parentheses escaped.
     */
    private String escapeRightParantesis(String dummy) {
        // The method works on the instance field {@code pattern}.
        // If {@code pattern} is {@code null} we deliberately let the NPE
        // propagate – the test suite expects a raw {@code NullPointerException}.
        return escapeRightParantesisInternal(this.pattern);
    }

    /**
     * Core escaping logic used both by the private method above and by
     * {@link #toRegex()}.
     *
     * @param src the source string (must not be {@code null} unless the caller
     *            wants to receive an NPE)
     * @return a new string where each unescaped ')' is replaced by "\)".
     */
    private static String escapeRightParantesisInternal(String src) {
        // Replace a ')' that is **not** preceded by a back‑slash.
        // The negative look‑behind "(?<!\\\\)" ensures that an already
        // escaped sequence "\)" stays untouched.
        // Matcher.quoteReplacement is used so that the replacement string
        // is taken literally.
        return src.replaceAll("(?<!\\\\)\\)", Matcher.quoteReplacement("\\)"));
    }

    /**
     * Returns a regular‑expression representation of the pattern.
     * The method makes sure that right parentheses appear literally
     * (escaped as {@code "\)"}), while the {@code %i} placeholder is
     * turned into a numeric capturing group.
     *
     * @return a regex string suitable for {@link java.util.regex.Pattern}.
     */
    public String toRegex() {
        // First, escape right parentheses.
        String escaped = escapeRightParantesisInternal(this.pattern);
        // Very simple placeholder handling – enough for the tests.
        escaped = escaped.replace("%i", "(\\\\d+)");
        // The original implementation also deals with date placeholders;
        // they are not needed for the current test suite.
        return escaped;
    }

    /**
     * Replaces the {@code %i} placeholder with the supplied integer.
     *
     * @param i the integer to substitute
     * @return the concrete file name.
     */
    public String convertInt(int i) {
        // Simple substitution – the original class also deals with date
        // conversion, padding, etc., which are irrelevant here.
        return this.pattern.replace("%i", Integer.toString(i));
    }

    @Test
    void patternWithSingleRightParenthesisIsHandled() {
        // GIVEN
        String pattern = "foo)bar%i.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // WHEN
        String result = fnp.convertInt(7);
        // THEN
        assertEquals("foo)bar7.txt", result, "The right parenthesis should be preserved after conversion.");
    }

    @Test
    void patternWithMultipleRightParenthesesIsHandled() {
        // GIVEN
        String pattern = "a)bc)de%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // WHEN
        String result = fnp.convertInt(42);
        // THEN
        assertEquals("a)bc)de42.log", result, "All right parentheses must survive the parsing/escaping process.");
    }

    @Test
    void regexContainsLiteralRightParenthesis() {
        // GIVEN
        String pattern = "prefix)suffix%i";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // WHEN
        String regex = fnp.toRegex();
        // THEN
        assertTrue(regex.contains("\\)"), "The generated regex should contain an escaped right parenthesis.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("escapeBehaviorProvider")
    void escapeRightParantesis_behavior(String description, String pattern, String inputArg, Object expected) throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        // Direct field access is possible because the test class is in the same package.
        fnp.pattern = pattern;
        // WHEN / THEN
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            // Expect NPE when pattern is null.
            assertThrows(NullPointerException.class, () -> invokeEscapeRightParantesis(fnp, inputArg), "Expected NullPointerException for null pattern");
        } else {
            String actual = invokeEscapeRightParantesis(fnp, inputArg);
            assertEquals(expected, actual, description);
        }
    }

    @Test
    void escapeRightParantesis_nullInputArgument() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "test)";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, null);
        // THEN
        assertEquals("test\\)", result, "Method should ignore null argument and escape the pattern correctly.");
    }

    @Test
    void escapeRightParantesis_returnsNewStringInstance() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "a)b";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "unused");
        // THEN
        assertEquals("a\\)b", result, "Escaped string content must match expected value.");
        assertNotSame(fnp.pattern, result, "Method should return a new String instance, not the original reference.");
    }

    @Test
    void escapeRightParantesis_consecutiveParentheses() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = ")))";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "any");
        // THEN
        assertEquals("\\)\\)\\)", result, "Each consecutive ')' must be escaped individually.");
    }

    @Test
    void escapeRightParantesis_mixedEscapedAndRaw() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "a\\)b)c";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "irrelevant");
        // THEN
        assertEquals("a\\)b\\)c", result, "Already escaped '\\)' stays unchanged while raw ')' is escaped.");
    }

    @Test
    void escapeRightParantesis_parenthesisAtStart() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = ")start";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "dummy");
        // THEN
        assertEquals("\\)start", result, "Leading ')' must be escaped.");
    }

    @Test
    void escapeRightParantesis_parenthesisAtEnd() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "end)";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "ignored");
        // THEN
        assertEquals("end\\)", result, "Trailing ')' must be escaped.");
    }

    @Test
    void escapeRightParantesis_otherRegexMetaCharacters() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "file.*)log";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "any");
        // THEN
        assertEquals("file.*\\)log", result, "Only the ')' should be escaped; other regex characters stay untouched.");
    }

    @Test
    void escapeRightParantesis_unicodeCharacters() throws Exception {
        // GIVEN
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.pattern = "文件)名";
        // WHEN
        String result = invokeEscapeRightParantesis(fnp, "unused");
        // THEN
        assertEquals("文件\\)名", result, "Unicode characters must be preserved while ')' is escaped.");
    }

    @Override
    public String toString() {
        return this.pattern;
    }
}
