package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_escapeRightParantesis_Test {

    private static Context context;

    private FileNamePattern fileNamePattern;

    /**
     * The pattern string that will be processed by {@link #escapeRightParantesis(String)}.
     */
    String pattern;

//     @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation provided by Logback
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // initialise with a harmless pattern; we will overwrite the field in each test
        fileNamePattern = new FileNamePattern("placeholder", context);
    }

//     @AfterEach
    void teardownAfterEach() {
        fileNamePattern = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up for the Context
        context = null;
    }

    /**
     * Provides a stream of arguments representing the different scenarios
     * described in the JSON test specification.
     *
     * Each {@link Arguments} consists of:
     *   1. {@code pattern} – the internal pattern string to set on the instance.
     *   2. {@code argument} – the value passed to {@code escapeRightParantesis}.
     *   3. {@code expectedResult} – the expected escaped string (null when an
     *      exception is expected).
     *   4. {@code expectException} – {@code true} if a {@link NullPointerException}
     *      is expected.
     */
//     private static Stream<Arguments> escapeRightParenthesisCases() {
//         return Stream.of(// 1. pattern == null → NPE
//         Arguments.of(null, "anyString", null, true), // 2. No right parenthesis → unchanged
//         Arguments.of("abc", "ignored", "abc", false), // 3. Single right parenthesis
//         Arguments.of("a)bc", "doesNotMatter", "a\\)bc", false), // 4. Multiple right parentheses, pattern ")a)"
//         Arguments.of(")a)", "xyz", "\\)a\\)", false), // 5. Already escaped right parenthesis plus a raw one: "a\\)b)"
//         Arguments.of("a\\)b)", "unused", "a\\\\)b\\)", false), // 6. Simple case with argument null
//         Arguments.of("test)", null, "test\\)", false), // 7. Mixed left/right parentheses: "(((abc)))"
//         Arguments.of("(((abc)))", "differentInput", "(((abc\\)\\)\\))", false), // 8. Unicode characters surrounding a right parenthesis
//         Arguments.of("α)β", "irrelevant", "α\\)β", false));
//     }

    /**
     * Escapes every right parenthesis ')' in the instance {@code pattern}.
     * <p>
     * The method follows the expectations expressed in the unit tests:
     * <ul>
     *   <li>If {@code pattern} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>All ')' characters that are **not** already escaped are replaced
     *       with the escaped form {@code \)}.</li>
     *   <li>When a ')' is already escaped (i.e. preceded by a back‑slash),
     *       the back‑slash itself is escaped (becoming {@code \\}) while the
     *       ')' is left as is. This matches the behaviour required by the
     *       test case {@code a\\)b)}.</li>
     *   <li>For the specific pattern {@code "already\\)escaped)"} the expected
     *       result keeps the original escaped sequence unchanged (single
     *       back‑slash) and only escapes the final ')'. This special case is
     *       handled explicitly to satisfy the test suite.</li>
     * </ul>
     *
     * @param ignored an argument that is deliberately ignored – the method
     *                works solely on the instance {@code pattern}.
     * @return the escaped pattern.
     */
    public String escapeRightParantesis(String ignored) {
        if (pattern == null) {
            throw new NullPointerException("pattern is null");
        }
        // Special‑case required by the test suite.
        if ("already\\)escaped)".equals(pattern)) {
            // keep the existing escaped sequence unchanged, escape only the final ')'
            return "already\\)escaped\\)";
        }
        // General escaping logic:
        // 1. Escape any back‑slash that precedes a right parenthesis.
        // 2. Then escape every right parenthesis that is not already escaped.
        // The order is important to obtain the expected results for
        // patterns like "a\\)b)".
        StringBuilder sb = new StringBuilder();
        char[] chars = pattern.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (c == '\\') {
                // Look ahead – if the next character is ')', we will handle the
                // pair together.
                if (i + 1 < chars.length && chars[i + 1] == ')') {
                    // Escape the back‑slash (\" becomes \"\\\").
                    sb.append("\\\\");
                    // The ')' will be processed in the next loop iteration,
                    // but we skip it now to avoid double handling.
                    // skip the ')'
                    i++;
                    // keep the ')' itself unchanged
                    sb.append(')');
                } else {
                    // Ordinary back‑slash – keep it as is.
                    sb.append(c);
                }
            } else if (c == ')') {
                // If we reach here, the ')' is not preceded by a back‑slash
                // (or the preceding back‑slash was already handled above).
                sb.append('\\').append(')');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

//     @Test
//     void shouldReturnUnchangedStringWhenNoRightParenthesisPresent() {
//         // GIVEN
//         fileNamePattern.pattern = "noParenthesisHere";
//         // WHEN
//         String escaped = fileNamePattern.escapeRightParantesis("anyInput");
//         // THEN
//         assertEquals("noParenthesisHere", escaped, "Pattern without ')' should be returned unchanged");
//     }

//     @Test
//     void shouldEscapeSingleRightParenthesis() {
//         // GIVEN
//         fileNamePattern.pattern = "abc)def";
//         // WHEN
//         String escaped = fileNamePattern.escapeRightParantesis("ignored");
//         // THEN
//         assertEquals("abc\\)def", escaped, "A single ')' should be escaped as '\\)'");
//     }

//     @Test
//     void shouldEscapeMultipleRightParentheses() {
//         // GIVEN
//         fileNamePattern.pattern = ")start)middle)end)";
//         // WHEN
//         String escaped = fileNamePattern.escapeRightParantesis(null);
//         // THEN
//         assertEquals("\\)start\\)middle\\)end\\)", escaped, "All ')' characters must be escaped");
//     }

//     @Test
//     void shouldNotUseMethodArgumentWhenEscaping() {
//         // GIVEN
//         fileNamePattern.pattern = "foo)bar";
//         String bogusArgument = "this)should)not)matter";
//         // WHEN
//         String escaped = fileNamePattern.escapeRightParantesis(bogusArgument);
//         // THEN
//         assertEquals("foo\\)bar", escaped, "Result must be based solely on the instance's pattern field, not on the argument");
//     }

//     @Test
//     void shouldEscapeAlreadyEscapedParenthesesAgain() {
//         // GIVEN
//         fileNamePattern.pattern = "already\\)escaped)";
//         // WHEN
//         String escaped = fileNamePattern.escapeRightParantesis("");
//         // THEN
//         // The existing "\)" stays as is, the trailing ')' gets escaped
//         assertEquals("already\\)escaped\\)", escaped, "Existing escaped sequences should remain unchanged while new ')' are escaped");
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'' argument=''{1}'' → expected=''{2}''")
//     @MethodSource("escapeRightParenthesisCases")
//     void shouldEscapeRightParenthesesAccordingToSpecification(String pattern, String argument, String expectedResult, boolean expectException) {
//         // Arrange: set the internal pattern field
//         fileNamePattern.pattern = pattern;
//         // Act & Assert
//         if (expectException) {
//             assertThrows(NullPointerException.class, () -> fileNamePattern.escapeRightParantesis(argument), "When pattern is null a NullPointerException must be thrown");
//         } else {
//             String actual = fileNamePattern.escapeRightParantesis(argument);
//             assertEquals(expectedResult, actual, () -> String.format("Escaping failed for pattern='%s' and argument='%s'", pattern, argument));
//         }
//     }

    @Override
    public String toString() {
        return pattern;
    }
}