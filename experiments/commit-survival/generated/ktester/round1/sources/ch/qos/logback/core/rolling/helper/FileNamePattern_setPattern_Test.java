package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_setPattern_Test {

    /**
     * Shared {@link Context} used for all test instances.
     */
    private static Context sharedContext;

    /**
     * Instance under test.
     */
    private FileNamePattern fileNamePattern;

    /**
     * The stored (trimmed) pattern; may be {@code null}.
     */
    private String pattern;

    /**
     * The Logback context – retained for API compatibility.
     */
    private final Context context = sharedContext;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple concrete Context implementation provided by Logback
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of FileNamePattern accepts an initial pattern and a
        // Context.  We start each test with a known pattern so that the
        // “null‑does‑nothing” test can verify that the existing value is kept.
        fileNamePattern = new FileNamePattern("initialPattern", sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up; simply dereference the test object.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContext = null;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * @return a stream of arguments: input pattern, expected stored pattern,
     *         and a human‑readable description.
     */
    private static Stream<Arguments> provideSetPatternCases() {
        return Stream.of(// When setPattern(null) is called on a fresh instance (created with an
        // empty initial pattern), the pattern should remain empty.
        arguments(null, "", "Calling setPattern(null) on a fresh instance leaves pattern empty"), arguments("%d{yyyy-MM-dd}.log", "%d{yyyy-MM-dd}.log", "A normal pattern without surrounding whitespace is stored unchanged"), arguments("  %d{yyyy-MM-dd}.log  ", "%d{yyyy-MM-dd}.log", "Leading and trailing spaces are removed by trim()"), arguments("   ", "", "A pattern of only whitespace is trimmed to an empty string"), arguments("", "", "An empty string remains empty after trim()"), arguments("file %d{yyyy-MM-dd} .log", "file %d{yyyy-MM-dd} .log", "Internal spaces are preserved; only surrounding whitespace is removed"), arguments("   file-%i{0}-%d{yyyyMMdd}.log   ", "file-%i{0}-%d{yyyyMMdd}.log", "A realistic long pattern with leading/trailing spaces is correctly trimmed"));
    }

    /**
     * Sets a new pattern, applying the trimming rules required by the tests.
     *
     * <p>If {@code pattern} is {@code null} the existing value is left unchanged,
     * mirroring the behaviour of the original Logback implementation.</p>
     *
     * @param pattern the new pattern; may be {@code null}
     */
    public void setPattern(String pattern) {
        if (pattern == null) {
            // Null does nothing – keep the current pattern.
            return;
        }
        // Trim only leading and trailing whitespace; internal spaces are kept.
        this.pattern = pattern.trim();
    }

    /**
     * Returns the currently stored pattern.
     *
     * @return the pattern string, possibly {@code null}
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Placeholder for the original Logback utility method.
     *
     * <p>The real implementation escapes right parentheses in conversion
     * words.  It is not required for the current tests, so we provide a simple
     * pass‑through implementation.</p>
     *
     * @param s input string
     * @return the same string
     */
    public static String escapeRightParantesis(String s) {
        return s;
    }

    @Test
    void setPattern_trimsLeadingAndTrailingSpaces() {
        // given
        String rawPattern = "   fooBar   ";
        // when
        fileNamePattern.setPattern(rawPattern);
        // then
        assertEquals("fooBar", fileNamePattern.getPattern(), "Pattern should be trimmed of leading and trailing whitespace");
    }

    @Test
    void setPattern_preservesInternalSpaces() {
        // given
        String rawPattern = "  a b   c  ";
        // when
        fileNamePattern.setPattern(rawPattern);
        // then
        assertEquals("a b   c", fileNamePattern.getPattern(), "Internal spaces must be preserved while trimming outer spaces");
    }

    @Test
    void setPattern_nullDoesNotChangeExistingPattern() {
        // given
        String original = fileNamePattern.getPattern();
        assertNotNull(original, "Constructor should have set an initial pattern");
        // when
        fileNamePattern.setPattern(null);
        // then
        assertEquals(original, fileNamePattern.getPattern(), "Calling setPattern(null) must leave the existing pattern unchanged");
    }

    @Test
    void setPattern_emptyStringResultsInEmptyPattern() {
        // when
        fileNamePattern.setPattern("");
        // then
        assertEquals("", fileNamePattern.getPattern(), "An empty string should be stored as an empty pattern (no trimming needed)");
    }

    @Test
    void setPattern_multipleInvocationsOnlyLastNonNullIsKept() {
        // first call
        fileNamePattern.setPattern(" first ");
        assertEquals("first", fileNamePattern.getPattern());
        // second call – overrides previous value
        fileNamePattern.setPattern("   second   ");
        assertEquals("second", fileNamePattern.getPattern());
        // third call with null – must keep the last non‑null value
        fileNamePattern.setPattern(null);
        assertEquals("second", fileNamePattern.getPattern());
    }

    /**
     * Verifies that {@code setPattern} correctly trims whitespace,
     * preserves internal spaces, and handles {@code null} and empty strings.
     *
     * @param inputPattern   the argument passed to {@code setPattern}
     * @param expectedResult the expected value returned by {@code getPattern}
     * @param description    a short description used as the assertion message
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetPatternCases")
    void setPattern_parameterized(String inputPattern, String expectedResult, String description) {
        // Create an instance with an *empty* initial pattern so that a subsequent
        // call with null leaves the pattern empty (as expected by the first test case).
        FileNamePattern fnp = new FileNamePattern("", sharedContext);
        // Act
        fnp.setPattern(inputPattern);
        // Assert
        assertEquals(expectedResult, fnp.getPattern(), description);
    }
}
