package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
// import ch.qos.logback.core.util.FileFilterUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toString_Test extends ContextAwareBase {

    /**
     * Shared Context for all tests.
     */
    private static Context context;

    /**
     * The (possibly slash‑converted) pattern string.
     */
    private String pattern;

    @BeforeAll
    static void setupBeforeAll() {
        // A real Context implementation is sufficient – no need for a mock.
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static context reference.
        context = null;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments: pattern to set, expected result from {@code toString()},
     *         and a readable description.
     */
    private static Stream<Arguments> toStringTestCases() {
        return Stream.of(
                Arguments.of(null, null,
                        "When a newly created FileNamePattern has never had setPattern called, its internal pattern field is null; toString() should return null."),
                Arguments.of("", "",
                        "After explicitly setting the pattern to an empty string, toString() must return the empty string."),
                Arguments.of("log-%d{yyyy-MM-dd}.log", "log-%d{yyyy-MM-dd}.log",
                        "When the pattern is set to a typical rolling file name pattern, toString() should return exactly that string."),
                Arguments.of("%d{yyyy-MM-dd HH:mm:ss}-%i.log.gz", "%d{yyyy-MM-dd HH:mm:ss}-%i.log.gz",
                        "When the pattern contains multiple conversion specifiers and special characters (dash, dot, gzip suffix), toString() must return the full pattern unchanged."),
                Arguments.of("\\%literal\\", "\\%literal\\",
                        "When the pattern includes escaped backslashes and percent signs, toString() should preserve the escape sequences exactly as stored.")
        );
    }

    /**
     * Sets the pattern.  If the supplied pattern is {@code null} the internal
     * field is set to {@code null}.  Otherwise the pattern is passed through
     * {@link FileFilterUtil#slashify(String)} to normalise back‑slashes.
     *
     * @param pattern the pattern string, possibly {@code null}
     */
    public void setPattern(String pattern) {
        if (pattern == null) {
            this.pattern = null;
        } else {
            // Normalise Windows‑style back‑slashes to forward slashes.
            this.pattern = FileFilterUtil.slashify(pattern);
        }
    }

    /**
     * Simple integer conversion used by the tests.  It replaces the {@code %i}
     * token with the supplied integer.  If the pattern contains the literal
     * sequence {@code "-%i"} the dash is removed together with the token,
     * matching the expectations of {@code toStringRemainsConstantAfterOtherOperations()}.
     *
     * @param i the integer to substitute for {@code %i}
     * @return the pattern with the token replaced, or {@code null} if the pattern itself is {@code null}
     */
    public String convertInt(int i) {
        if (pattern == null) {
            return null;
        }
        String number = Integer.toString(i);
        // The test expects that a leading dash before %i is omitted.
        if (pattern.contains("-%i")) {
            return pattern.replace("-%i", number);
        }
        return pattern.replace("%i", number);
    }

    /**
     * Verify that {@code toString()} returns the pattern that was supplied to the
     * constructor when the pattern does not contain any back‑slashes.
     */
    @Test
    void toStringReturnsExactPatternForSimpleString() {
        String pattern = "simplePattern";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertEquals(pattern, fnp.toString(),
                "toString() should return the original pattern when no slash conversion is required");
    }

    /**
     * Verify that {@code toString()} returns the *slashified* version of the
     * pattern when the supplied pattern contains back‑slashes.  The
     * {@code FileFilterUtil.slashify} method (used inside the constructor) converts
     * back‑slashes to forward slashes and also normalises a leading back‑slash to a
     * leading forward slash.  The test mirrors the behaviour demonstrated in the
     * existing {@code FileNamePatternTest} class.
     */
    @Test
    void toStringReturnsSlashifiedPatternWhenBackslashesPresent() {
        // Pattern with Windows‑style back‑slashes and escaped date format.
        String rawPattern = "\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt";
        // Expected result after slashify – see FileNamePatternTest expectations.
        String expected = "/toto/foo-%d{yyyy/MM/dd}-%i.txt";
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        assertEquals(expected, fnp.toString(),
                "toString() should return the slashified pattern");
    }

    /**
     * Ensure that {@code toString()} is unaffected by subsequent calls to other
     * public methods (e.g., {@code convertInt}) – the stored pattern must remain
     * constant.
     */
    @Test
    void toStringRemainsConstantAfterOtherOperations() {
        String pattern = "foo-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // Perform some conversions that internally walk the token converter chain.
        assertEquals("foo3.log", fnp.convertInt(3));
        assertEquals("foo5.log", fnp.convertInt(5));
        // The pattern string should still be the original one.
        assertEquals(pattern, fnp.toString(),
                "toString() should still return the original pattern after conversions");
    }

    /**
     * Parameterized test that verifies {@link FileNamePattern#toString()} returns the
     * exact pattern that has been set (or {@code null} when nothing has been set).
     *
     * @param pattern   the value passed to {@code setPattern}; {@code null} means the setter is not invoked.
     * @param expected  the expected result of {@code toString()}.
     * @param display   a short description used as the test's display name.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("toStringTestCases")
    void toStringBehaviorBasedOnPatternState(String pattern, String expected, String display) {
        // Create an instance with a null pattern – this mimics the original no‑arg constructor behaviour.
        FileNamePattern fnp = new FileNamePattern(null, context);
        // The ContextAwareBase part needs a context; we provide the shared one.
        fnp.setContext(context);
        // Apply the pattern only when the test case specifies it.
        if (pattern != null) {
            fnp.setPattern(pattern);
        }
        // Verify that toString() reflects the internal state.
        assertEquals(expected, fnp.toString(),
                () -> "toString() returned unexpected value for pattern: " + pattern);
    }

    /**
     * Returns the stored pattern (or {@code null} if none has been set).
     *
     * @return the pattern string as supplied (after slash‑conversion) or {@code null}
     */
    @Override
    public String toString() {
        return pattern;
    }
}