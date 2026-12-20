package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toString_Test {

    /**
     * Shared Logback context used for all test instances.
     */
    private static Context sharedContext;

    /**
     * Instance under test – created fresh for each test method.
     */
    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single Context that can be reused.  ContextBase has a
        // no‑arg public constructor, so no external resources are required.
        sharedContext = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help the garbage collector; not strictly
        // necessary but keeps the test class tidy.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No explicit clean‑up required for ContextBase.
        sharedContext = null;
    }

    /**
     * Verifies that {@code toString()} returns the exact pattern supplied to the
     * constructor for a simple literal pattern.
     */
    @Test
    void toStringReturnsLiteralPattern() {
        String pattern = "simpleLiteral";
        fileNamePattern = new FileNamePattern(pattern, sharedContext);
        assertEquals(pattern, fileNamePattern.toString(), "toString() should return the original literal pattern");
    }

    /**
     * Verifies that patterns containing conversion specifiers are returned
     * unchanged by {@code toString()}.
     */
    @Test
    void toStringReturnsPatternWithConversionSpecifiers() {
        String pattern = "%i foo %d{yyyy.MM.dd}";
        fileNamePattern = new FileNamePattern(pattern, sharedContext);
        assertEquals(pattern, fileNamePattern.toString(), "toString() should return the pattern containing conversion specifiers unchanged");
    }

    /**
     * Ensures that patterns containing back‑slashes are normalised by the
     * internal {@code slashify} call but that {@code toString()} reflects the
     * normalised value.
     */
    @Test
    void toStringReflectsSlashifiedPattern() {
        // The constructor uses FileFilterUtil.slashify which converts back‑slashes
        // to forward slashes.  The expected pattern after normalisation is therefore
        // "a/b/c".
        String originalPattern = "a\\b\\c";
        String expectedPattern = "a/b/c";
        fileNamePattern = new FileNamePattern(originalPattern, sharedContext);
        assertEquals(expectedPattern, fileNamePattern.toString(), "toString() should return the slash‑ified pattern");
    }

    /**
     * Checks that calling other public methods does not mutate the internal
     * pattern, i.e. {@code toString()} remains stable after a conversion.
     */
    @Test
    void toStringRemainsStableAfterConversion() {
        String pattern = "log-%i.txt";
        fileNamePattern = new FileNamePattern(pattern, sharedContext);
        // Perform a conversion that should not affect the stored pattern.
        String converted = fileNamePattern.convertInt(7);
        assertNotNull(converted, "convertInt should produce a non‑null result");
        // The pattern string must still be the original one.
        assertEquals(pattern, fileNamePattern.toString(), "toString() must remain unchanged after other operations");
    }

    /**
     * Validates that a pattern consisting solely of a conversion specifier is
     * handled correctly.
     */
    @Test
    void toStringWithOnlyConverter() {
        String pattern = "%i";
        fileNamePattern = new FileNamePattern(pattern, sharedContext);
        assertEquals(pattern, fileNamePattern.toString(), "toString() should correctly return a pattern that is only a converter");
    }

    /**
     * Parameterised test that runs the same assertion for a collection of
     * representative patterns. This reduces duplication while still covering
     * edge‑cases such as empty strings, trailing slashes and mixed literals/
     * converters.
     *
     * @param inputPattern   the pattern passed to the constructor
     * @param expectedResult the expected result of {@code toString()}
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected=''{1}''")
    @CsvSource({ // simple literals
    // literals with spaces
    "'', ''", // literals with spaces
    "'logfile', 'logfile'", // patterns with converters
    "'my log file', 'my log file'", // back‑slash normalisation
    "'%i', '%i'", // back‑slash normalisation
    "'%d{yyyy-MM-dd}', '%d{yyyy-MM-dd}'", // back‑slash normalisation
    "'log-%i-%d{yyyyMMdd}.log', 'log-%i-%d{yyyyMMdd}.log'", // mixture of back‑slashes and converters
    "'dir\\\\sub\\\\file', 'dir/sub/file'", // pattern ending with a back‑slash (should become a trailing slash)
    "'dir\\\\%i-%d{yy}.txt', 'dir/%i-%d{yy}.txt'", "'path\\\\', 'path/'" })
    void toStringParameterized(String inputPattern, String expectedResult) {
        // The CSV source supplies escaped back‑slashes (e.g. "dir\\\\sub").
        // Collapse any double back‑slashes to a single back‑slash before handing
        // the pattern to Logback so that its slashify logic produces a single '/'.
        String normalisedInput = inputPattern.replace("\\\\", "\\");
        fileNamePattern = new FileNamePattern(normalisedInput, sharedContext);
        assertEquals(expectedResult, fileNamePattern.toString(), () -> "Expected toString() to return normalized pattern for input: " + inputPattern);
    }
}
