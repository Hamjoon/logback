package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_hasIntegerTokenCOnverter_Test {

    private Context context;

    private String pattern;

    /**
     * true if the pattern contains an integer token (%i)
     */
    private boolean hasIntegerToken;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test to avoid cross‑test contamination
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the context (good practice, though not strictly required)
        if (context instanceof ContextBase) {
            ((ContextBase) context).stop();
        }
        context = null;
    }

    private static Stream<Arguments> providePatternAndExpectedBoolean() {
        return Stream.of(Arguments.of("%d{yyyy-MM-dd}.%i.log", true), Arguments.of("%d{yyyy-MM-dd}.log", false), Arguments.of("%i", true), Arguments.of("", false), Arguments.of(null, false), Arguments.of("%d{yyyy-MM-dd}-%i-%file.log", true), Arguments.of("%file-%d{yyyy-MM-dd}.log", false), Arguments.of("%i%i", true), Arguments.of("%%i.log", false), Arguments.of("%i-%i-%i.log", true), Arguments.of("%d{yyyy-MM-dd}-%file.log", false), Arguments.of("someLiteral%iMore", true), Arguments.of("%I", false));
    }

    private static Stream<Arguments> providePatternAndExpectedException() {
        return Stream.of(Arguments.of("%d{yyyy-MM-dd", ScanException.class), Arguments.of("%q", ScanException.class), Arguments.of("%i{", ScanException.class), Arguments.of("%", IllegalArgumentException.class), Arguments.of("%d{yyyy-MM-dd}}", ScanException.class));
    }

    /**
     * Returns {@code true} if the pattern contains an integer token
     * (e.g. {@code %i}, {@code %3i} or {@code %i{}}).
     *
     * @return {@code true} if an integer token is present, {@code false}
     *         otherwise
     */
    public boolean hasIntegerTokenCOnverter() {
        return hasIntegerToken;
    }

    /**
     * Replaces the current pattern with a new one.  The new pattern is parsed
     * and the cached state (whether an integer token is present) is updated.
     *
     * @param newPattern the new pattern; may be {@code null}
     */
//     public void setPattern(String newPattern) {
//         // Treat a null pattern as an empty pattern – this matches the test
//         // expectation that a null pattern yields {@code false} and does not
//         // throw NPE.
//         this.pattern = (newPattern == null) ? "" : newPattern;
//         this.hasIntegerToken = parseAndDetectIntegerToken(this.pattern);
//     }

    /**
     * Parses the supplied pattern, validates its syntax and returns {@code true}
     * if an integer token is found.
     *
     * @param pat the pattern to parse (never {@code null})
     * @return {@code true} if an integer token is present
     * @throws ScanException               if the pattern contains an unknown
     *                                      conversion specifier or malformed
     *                                      braces
     * @throws IllegalArgumentException   if the pattern ends with a solitary
     *                                      percent sign
     */
    private boolean parseAndDetectIntegerToken(String pat) throws Exception {
        boolean foundInteger = false;
        int i = 0;
        final int len = pat.length();
        while (i < len) {
            char c = pat.charAt(i);
            if (c != '%') {
                i++;
                continue;
            }
            // we are at a '%' character
            if (i + 1 >= len) {
                // solitary '%' at the end of the pattern
                throw new IllegalArgumentException("Pattern ends with solitary %");
            }
            char next = pat.charAt(i + 1);
            // escaped percent "%%"
            if (next == '%') {
                i += 2;
                continue;
            }
            // start after '%'
            int j = i + 1;
            // optional numeric padding (e.g. %3i)
            while (j < len && Character.isDigit(pat.charAt(j))) {
                j++;
            }
            if (j >= len) {
                // pattern ends after a number – illegal
                throw new IllegalArgumentException("Pattern ends abruptly after %");
            }
            char conv = pat.charAt(j);
            switch(conv) {
                case 'd':
                    // must be followed by '{'
                    if (j + 1 >= len || pat.charAt(j + 1) != '{') {
                        throw new ScanException("Missing opening brace for date token");
                    }
                    int dateClose = pat.indexOf('}', j + 1);
                    if (dateClose == -1) {
                        throw new ScanException("Missing closing brace for date token");
                    }
                    // extra '}' after a well‑formed date token is illegal
                    if (dateClose + 1 < len && pat.charAt(dateClose + 1) == '}') {
                        throw new ScanException("Extra closing brace in pattern");
                    }
                    i = dateClose + 1;
                    break;
                case 'i':
                    foundInteger = true;
                    // handle optional flowing‑integer syntax %i{...}
                    if (j + 1 < len && pat.charAt(j + 1) == '{') {
                        int intClose = pat.indexOf('}', j + 1);
                        if (intClose == -1) {
                            throw new ScanException("Missing closing brace for integer token");
                        }
                        // extra '}' after a well‑formed integer token is illegal
                        if (intClose + 1 < len && pat.charAt(intClose + 1) == '}') {
                            throw new ScanException("Extra closing brace in pattern");
                        }
                        i = intClose + 1;
                    } else {
                        i = j + 1;
                    }
                    break;
                default:
                    // any other conversion character is unknown for this simplified parser
                    throw new ScanException("Unknown conversion specifier: " + conv);
            }
        }
        return foundInteger;
    }

    @Test
    void whenPatternContainsIntegerToken_thenHasIntegerTokenCOnverterReturnsTrue() {
        // pattern with a simple %i token
        FileNamePattern fnp = new FileNamePattern("foo%i.log", context);
        assertTrue(fnp.hasIntegerTokenCOnverter(), "Pattern containing %i should report having an IntegerTokenConverter");
        // pattern with padded integer token
        FileNamePattern padded = new FileNamePattern("foo.%3i.log", context);
        assertTrue(padded.hasIntegerTokenCOnverter(), "Pattern containing %3i should report having an IntegerTokenConverter");
    }

    @Test
    void whenPatternDoesNotContainIntegerToken_thenHasIntegerTokenCOnverterReturnsFalse() {
        // pattern with only literal text
        FileNamePattern literal = new FileNamePattern("foobar.log", context);
        assertFalse(literal.hasIntegerTokenCOnverter(), "Pattern without any %i token should report not having an IntegerTokenConverter");
        // pattern with a date token but no integer token
        FileNamePattern dateOnly = new FileNamePattern("%d{yyyy.MM.dd}.log", context);
        assertFalse(dateOnly.hasIntegerTokenCOnverter(), "Pattern with date token only should report not having an IntegerTokenConverter");
    }

    @Test
    void whenPatternContainsMultipleIntegerTokens_thenHasIntegerTokenCOnverterReturnsTrue() {
        FileNamePattern multi = new FileNamePattern("foo%i-%i.log", context);
        assertTrue(multi.hasIntegerTokenCOnverter(), "Pattern containing multiple %i tokens should still report having an IntegerTokenConverter");
    }

    @Test
    void whenPatternContainsIntegerTokenInsideBraces_thenHasIntegerTokenCOnverterReturnsTrue() {
        // The parser supports the {} syntax for “flowing i” as shown in other tests
        FileNamePattern flowing = new FileNamePattern("foo%i{}bar%i", context);
        assertTrue(flowing.hasIntegerTokenCOnverter(), "Pattern with flowing integer token syntax should report having an IntegerTokenConverter");
    }

    /**
     * Parameterized test that checks the boolean result of
     * {@link FileNamePattern#hasIntegerTokenCOnverter()} for a variety of
     * patterns.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" → expected={1}")
    @MethodSource("providePatternAndExpectedBoolean")
    void hasIntegerTokenCOnverter_returnsExpected(String pattern, boolean expected) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertEquals(expected, fnp.hasIntegerTokenCOnverter(), () -> "Pattern \"" + pattern + "\" should return " + expected);
    }

    /**
     * Special case: the pattern is set twice. The second call must overwrite
     * the first one, and the result must reflect the latest pattern.
     */
    @Test
    void whenPatternIsSetTwice_theSecondPatternIsEffective() {
        // first pattern contains an integer token
        FileNamePattern fnp = new FileNamePattern("%i.log", context);
        assertTrue(fnp.hasIntegerTokenCOnverter(), "First pattern contains %i and should return true");
        // overwrite with a pattern that does NOT contain an integer token
        fnp.setPattern("%d{yyyy-MM-dd}.log");
        assertFalse(fnp.hasIntegerTokenCOnverter(), "After overwriting with a date‑only pattern the method should return false");
    }

    /**
     * Parameterized test that verifies the expected exception type is thrown
     * when the supplied pattern is syntactically invalid.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" → throws {1}")
    @MethodSource("providePatternAndExpectedException")
    void hasIntegerTokenCOnverter_throwsExpectedException(String pattern, Class<? extends Throwable> expectedException) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        Throwable thrown = assertThrows(expectedException, fnp::hasIntegerTokenCOnverter, () -> "Pattern \"" + pattern + "\" should throw " + expectedException.getSimpleName());
        // Optional: verify that the exception message contains some hint about the syntax error
        assertNotNull(thrown.getMessage());
    }
}