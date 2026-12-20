package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_convertInt_Test {

    /**
     * Shared {@link Context} used by all test instances.
     */
    private static Context sharedContext;

    /**
     * Instance created for each test method (pattern specific).
     */
    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // A real Context implementation is cheap and does not need mocking.
        sharedContext = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is cleared between tests.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
        sharedContext = null;
    }

    /**
     * Supplies the data from the JSON block:
     * <pre>
     * [
     *   {"i":42,"expected":"42"},
     *   {"i":0,"expected":"0"},
     *   {"i":-7,"expected":"-7"},
     *   {"i":2147483647,"expected":"2147483647"},
     *   {"i":-2147483648,"expected":"-2147483648"}
     * ]
     * </pre>
     *
     * @return a stream of arguments for the parameterised test.
     */
    private static Stream<Arguments> provideConvertIntCases() {
        return Stream.of(Arguments.of(42, "42"), Arguments.of(0, "0"), Arguments.of(-7, "-7"), Arguments.of(Integer.MAX_VALUE, "2147483647"), Arguments.of(Integer.MIN_VALUE, "-2147483648"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_withoutIntegerToken_returnsPatternUnchanged() {
        fileNamePattern = new FileNamePattern("staticPattern", sharedContext);
        assertEquals("staticPattern", fileNamePattern.convertInt(0));
        assertEquals("staticPattern", fileNamePattern.convertInt(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_simpleIntegerToken_replacesWithValue() {
        fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
        assertEquals("file-5.log", fileNamePattern.convertInt(5));
        assertEquals("file-0.log", fileNamePattern.convertInt(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_zeroPaddedWidth_formatsCorrectly() {
        // Width 3, no explicit padding character – defaults to '0'
        fileNamePattern = new FileNamePattern("log-%3i.txt", sharedContext);
        assertEquals("log-005.txt", fileNamePattern.convertInt(5));
        assertEquals("log-123.txt", fileNamePattern.convertInt(123));
        // Width 2, explicit padding with '0' (same as default)
        fileNamePattern = new FileNamePattern("log-%02i.txt", sharedContext);
        assertEquals("log-07.txt", fileNamePattern.convertInt(7));
        assertEquals("log-10.txt", fileNamePattern.convertInt(10));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_multipleIntegerTokens_allReplaced() {
        fileNamePattern = new FileNamePattern("%i-%i-%i", sharedContext);
        assertEquals("4-4-4", fileNamePattern.convertInt(4));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_flowingIntegerToken_respectsBoundary() {
        fileNamePattern = new FileNamePattern("prefix%iXsuffix", sharedContext);
        assertEquals("prefix9Xsuffix", fileNamePattern.convertInt(9));
        // The token is still recognised even when the following character is a
        // brace that starts a format option – the parser treats "{}" as a
        // literal option block.
        fileNamePattern = new FileNamePattern("foo%i{}bar%i", sharedContext);
        assertEquals("foo7bar7", fileNamePattern.convertInt(7));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_escapedPercent_isPreserved() {
        // The pattern contains an escaped percent before the integer token.
        fileNamePattern = new FileNamePattern("\\%i-%i", sharedContext);
        // Expected result: literal "%i-" followed by the integer value.
        assertEquals("%i-3", fileNamePattern.convertInt(3));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInt_negativeValue_isRenderedWithMinusSign() {
        fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
        assertEquals("file--12.log", fileNamePattern.convertInt(-12));
        // With padding, the minus sign is part of the number and padding is
        // applied to the absolute value.
        fileNamePattern = new FileNamePattern("file-%04i.log", sharedContext);
        assertEquals("file--012.log", fileNamePattern.convertInt(-12));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "convertInt({0}) → \"{1}\"")
    @MethodSource("provideConvertIntCases")
    void convertInt_variousValues(int input, String expected) {
        // Pattern "%i" means the whole result should be the string representation
        // of the supplied integer (including any sign).
        fileNamePattern = new FileNamePattern("%i", sharedContext);
        assertEquals(expected, fileNamePattern.convertInt(input));
    }
}
