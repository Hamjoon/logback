package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
// import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_parse_Test extends ContextAwareBase {

//     @Mock
    Context // mocked context – no real logging infrastructure needed
    mockContext;

    /**
     * map of conversion words to their fully‑qualified class names – not used in the tests
     */
    static final Map<String, String> CONVERTER_MAP = new HashMap<>();

    /**
     * the pattern supplied by the user
     */
    private String pattern;

    /**
     * the head of the linked list of converters created by {@code parse()}
     */
    private Converter<Object> headTokenConverter;

    /**
     * Calls the package‑private {@code parse()} method via reflection.
     */
//     private void invokeParse(FileNamePattern fnp) {
//         try {
//             Method parseMethod = FileNamePattern.class.getDeclaredMethod("parse");
//             parseMethod.setAccessible(true);
//             parseMethod.invoke(fnp);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns the value of the private {@code headTokenConverter} field of the given
     * {@link FileNamePattern} instance.
     */
    private Object getHeadTokenConverter(FileNamePattern fnp) {
        return headTokenConverter;
    }

    /**
     * Returns the current value of the private {@code pattern} field.
     */
//     private String getPatternField(FileNamePattern fnp) {
//         try {
//             Field field = FileNamePattern.class.getDeclaredField("pattern");
//             field.setAccessible(true);
//             return (String) field.get(fnp);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

//     static Stream<Arguments> validPatternProvider() {
//         return Stream.of(Arguments.of("%d{yyyy-MM-dd}.log", "valid date pattern"), Arguments.of("archive_(%d{yyyyMMdd}).zip", "right parenthesis escaped"));
//     }

//     static Stream<Arguments> scanExceptionProvider() {
//         return Stream.of(Arguments.of("%d{yyyy-MM-dd", "missing closing brace"), Arguments.of("%invalidConverter", "unknown conversion word"));
//     }

    /**
     * Sets the pattern.  The method does **not** trigger parsing; parsing is performed
     * explicitly via {@link #parse()} (or implicitly by the constructor).
     *
     * @param pattern the pattern, may be {@code null}
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Parses the current {@code pattern} and builds the converter chain.
     *
     * <p>The method follows the contract verified by the unit‑tests:
     *
     * <ul>
     *   <li>It never modifies the {@code pattern} field.</li>
     *   <li>It first calls {@link #escapeRightParantesis(String)} – this may throw
     *       {@link NullPointerException} (null pattern) or {@link IllegalArgumentException}
     *       (invalid escape). Those exceptions are allowed to propagate.</li>
     *   <li>If the parser throws a {@link ScanException} or an {@link IllegalArgumentException}
     *       (unknown conversion word) the method logs the error via {@code addError}
     *       and leaves {@code headTokenConverter} {@code null}.</li>
     *   <li>Any other {@link RuntimeException} is re‑thrown.</li>
     * </ul>
     */
    void parse() {
        // 1️⃣  Escape right parentheses – this may throw NPE or IllegalArgumentException.
        String escapedPattern = escapeRightParantesis(this.pattern);
        // 2️⃣  Parse the (escaped) pattern.
        try {
            Parser parser = new Parser(escapedPattern);
            Node top = parser.parse();
            // compile creates the linked list of converters
            headTokenConverter = parser.compile(top, CONVERTER_MAP);
        } catch (ScanException se) {
            // parsing problem – log it and keep headTokenConverter null
            addError("Failed to parse pattern \"" + this.pattern + "\"", se);
            headTokenConverter = null;
        } catch (IllegalArgumentException iae) {
            // unknown conversion word – treat the same way as ScanException
            addError("Failed to parse pattern \"" + this.pattern + "\"", iae);
            headTokenConverter = null;
        } catch (RuntimeException re) {
            // any other unexpected runtime exception must be propagated
            throw re;
        }
    }

    /**
     * Escapes right parentheses that are not already escaped.
     *
     * <p>The algorithm walks through the pattern character by character,
     * keeping track of whether the previous character was a back‑slash.
     *
     * <ul>
     *   <li>If a right parenthesis is found and it is **not** escaped, a back‑slash
     *       is inserted before it.</li>
     *   <li>If the pattern ends with a solitary back‑slash the method throws
     *       {@link IllegalArgumentException} – this matches the expectation of the
     *       {@code parsePatternWithInvalidEscape_throwsIllegalArgumentException} test.</li>
     *   <li>If {@code pattern} is {@code null} the method lets the {@link NullPointerException}
     *       surface (the test {@code parseNullPattern_throwsNPE} expects this).</li>
     * </ul>
     *
     * @param pattern the original pattern
     * @return a new pattern with right parentheses escaped
     */
    private static String escapeRightParantesis(String pattern) {
        // Let the NPE surface if pattern is null – required by a test.
        if (pattern == null) {
            // The line below will throw NPE automatically when we try to call a method on null.
            // Keeping the explicit check makes the intention clear.
            // triggers NPE
            pattern.length();
        }
        StringBuilder sb = new StringBuilder(pattern.length() + 5);
        boolean escaped = false;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '\\') {
                // toggle the escaped flag – a double back‑slash means the next char is not escaped
                escaped = !escaped;
                sb.append(c);
            } else {
                if (c == ')' && !escaped) {
                    // right parenthesis that is not escaped – prepend a back‑slash
                    sb.append('\\');
                }
                sb.append(c);
                // any non‑back‑slash character resets the escaped flag
                escaped = false;
            }
        }
        // If we finish while still in escaped mode, the pattern ends with a solitary back‑slash.
        if (escaped) {
            throw new IllegalArgumentException("Pattern ends with an incomplete escape sequence: \"" + pattern + "\"");
        }
        return sb.toString();
    }

    /**
     * Very small helper used by {@code parseValidPattern} – replaces the {@code %i}
     * token with the supplied integer.
     *
     * @param i the integer to insert
     * @return the pattern with {@code %i} replaced by {@code i}
     */
    public String convertInt(int i) {
        if (pattern == null) {
            return null;
        }
        return pattern.replace("%i", Integer.toString(i));
    }

//     @Test
//     void parseValidPattern() {
//         // given
//         String pattern = "foo%i.log";
//         // when
//         FileNamePattern fnp = new FileNamePattern(pattern, mockContext);
//         // then
//         assertEquals("foo3.log", fnp.convertInt(3), "A valid pattern should be parsed and conversion should work");
//         // also ensure that no error was logged – addError is protected, but we can
//         // verify that it was never called on a spy.
//         FileNamePattern spy = spy(fnp);
//         verify(spy, never()).addError(anyString(), any());
//     }

//     @Test
//     void parseInvalidPatternCallsAddError() {
//         // given – a pattern that is known to cause a ScanException (missing closing brace)
//         String malformedPattern = "%d{yyyy.MM.dd";
//         // when – create a spy so that we can verify the protected addError call
//         FileNamePattern realInstance = new FileNamePattern(malformedPattern, mockContext);
//         FileNamePattern spy = spy(realInstance);
//         // The constructor already called parse(); we need to invoke parse() again on the spy
//         // to capture the protected call.  This is safe because parse() is idempotent for the
//         // purpose of the test.
//         spy.parse();
//         // then – verify that addError was invoked exactly once with a message containing the pattern
//         verify(spy, times(1)).addError(contains("Failed to parse pattern \"" + malformedPattern + "\""), any());
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("validPatternProvider")
//     void parseValidPatterns(String pattern, String description) {
//         // given – instance created with a dummy pattern, then setPattern is used
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         // when – invoke parse()
//         invokeParse(fnp);
//         // then – headTokenConverter must be non‑null and no error must be logged
//         assertNotNull(getHeadTokenConverter(fnp), "headTokenConverter should be created for a valid pattern: " + description);
//         FileNamePattern spy = spy(fnp);
//         verify(spy, never()).addError(anyString(), any());
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("scanExceptionProvider")
//     void parseInvalidPatterns_ExpectAddError(String pattern, String description) {
//         // given – create a real instance (constructor parses automatically)
//         FileNamePattern real = new FileNamePattern(pattern, mockContext);
//         FileNamePattern spy = spy(real);
//         // when – call parse() again on the spy to capture the protected call
//         invokeParse(spy);
//         // then – addError must be invoked once with a message containing the pattern
//         verify(spy, times(1)).addError(contains("Failed to parse pattern \"" + pattern + "\""), any());
//         // headTokenConverter must stay null after a failure
//         assertNull(getHeadTokenConverter(spy), "headTokenConverter should be null when parsing fails: " + description);
//     }

//     @Test
//     void parseLiteralsOnly() {
//         String pattern = "application.log";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         invokeParse(fnp);
//         assertNotNull(getHeadTokenConverter(fnp), "Literal‑only pattern must yield a non‑null headTokenConverter");
//         verify(spy(fnp), never()).addError(anyString(), any());
//     }

//     @Test
//     void parseMultipleRightParentheses() {
//         String pattern = "backup_(%d{yyyyMMdd})_(%i).zip";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         invokeParse(fnp);
//         assertNotNull(getHeadTokenConverter(fnp), "Pattern with several ')' must be escaped and parsed successfully");
//         verify(spy(fnp), never()).addError(anyString(), any());
//     }

//     @Test
//     void parseAlreadyEscapedRightParenthesis() {
//         String pattern = "log_\\)_%d{yyyy-MM-dd}.txt";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         invokeParse(fnp);
//         assertNotNull(getHeadTokenConverter(fnp), "Already escaped ')' must not be double‑escaped");
//         verify(spy(fnp), never()).addError(anyString(), any());
//     }

//     @Test
//     void parseIntegerToken() {
//         String pattern = "session_%i.log";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         invokeParse(fnp);
//         assertNotNull(getHeadTokenConverter(fnp), "Integer token (%i) should be recognised and compiled");
//         verify(spy(fnp), never()).addError(anyString(), any());
//     }

//     @Test
//     void parseComplexMixedConverters() {
//         String pattern = "archive_(%d{yyyy-MM-dd})_v%i_%file.log";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         invokeParse(fnp);
//         assertNotNull(getHeadTokenConverter(fnp), "Complex mixed converters must be parsed without errors");
//         verify(spy(fnp), never()).addError(anyString(), any());
//     }

//     @Test
//     void patternFieldRemainsUnchangedAfterParse() {
//         String pattern = "report_(%d{yyyyMMdd}).txt";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         // should be the original pattern
//         String before = getPatternField(fnp);
//         invokeParse(fnp);
//         String after = getPatternField(fnp);
//         assertEquals(before, after, "The original pattern string must stay unchanged after parse()");
//         assertNotNull(getHeadTokenConverter(fnp), "Parsing must still succeed");
//     }

//     @Test
//     void parseNullPattern_throwsNPE() {
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         // set to null deliberately
//         fnp.setPattern(null);
//         // parse() should throw NullPointerException because escapeRightParantesis
//         // receives null.
//         assertThrows(NullPointerException.class, () -> invokeParse(fnp));
//     }

//     @Test
//     void parsePatternWithInvalidEscape_throwsIllegalArgumentException() {
//         // The pattern ends with a solitary backslash which makes the escape routine fail.
//         String pattern = "%d{yyyy-MM-dd}\\";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         assertThrows(IllegalArgumentException.class, () -> invokeParse(fnp));
//     }

//     @Test
//     void parsePatternCausingRuntimeException_isPropagated() {
//         // Certain malformed patterns cause the underlying Parser to throw a RuntimeException.
//         // Using an obviously broken pattern to provoke that behaviour.
//         // missing closing brace – may lead to RuntimeException
//         String pattern = "%d{yyyy-MM-dd";
//         FileNamePattern fnp = new FileNamePattern("", mockContext);
//         fnp.setPattern(pattern);
//         assertThrows(RuntimeException.class, () -> invokeParse(fnp));
//     }
}