package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toString_Test {

    /**
     * Shared Context for all tests.
     */
    private static Context context;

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
        return Stream.of(// 1. freshly created instance – pattern is still null
        Arguments.of(null, null, "When a newly created FileNamePattern has never had setPattern called, its internal pattern field is null; toString() should return null."), // 2. explicitly set to empty string
        Arguments.of("", "", "After explicitly setting the pattern to an empty string, toString() must return the empty string."), // 3. typical rolling file name pattern
        Arguments.of("log-%d{yyyy-MM-dd}.log", "log-%d{yyyy-MM-dd}.log", "When the pattern is set to a typical rolling file name pattern, toString() should return exactly that string."), // 4. pattern with multiple specifiers and special characters
        Arguments.of("%d{yyyy-MM-dd HH:mm:ss}-%i.log.gz", "%d{yyyy-MM-dd HH:mm:ss}-%i.log.gz", "When the pattern contains multiple conversion specifiers and special characters (dash, dot, gzip suffix), toString() must return the full pattern unchanged."), // 5. pattern with escaped backslashes and percent signs
        Arguments.of("\\%literal\\", "\\%literal\\", "When the pattern includes escaped backslashes and percent signs, toString() should preserve the escape sequences exactly as stored."));
    }

    /**
     * Verify that {@code toString()} returns the pattern that was supplied to the
     * constructor when the pattern does not contain any back‑slashes.
     */
    @Test
    void toStringReturnsExactPatternForSimpleString() {
        String pattern = "simplePattern";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertEquals(pattern, fnp.toString(), "toString() should return the original pattern when no slash conversion is required");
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
        assertEquals(expected, fnp.toString(), "toString() should return the slashified pattern");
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
        assertEquals(pattern, fnp.toString(), "toString() should still return the original pattern after conversions");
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
        assertEquals(expected, fnp.toString(), () -> "toString() returned unexpected value for pattern: " + pattern);
    }
}
