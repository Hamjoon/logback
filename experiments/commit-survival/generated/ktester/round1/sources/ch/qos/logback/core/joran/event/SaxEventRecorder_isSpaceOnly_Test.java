package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_isSpaceOnly_Test {

    private SaxEventRecorder recorder;

    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context is cheap; we create it once for the whole suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // use the public constructor that takes only a Context
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly required but keeps the pattern consistent
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Supplies the test data for the basic group.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideBasicCases() {
        return Stream.of(// Empty string
        org.junit.jupiter.params.provider.Arguments.of("", true, null), // Only spaces
        org.junit.jupiter.params.provider.Arguments.of("   ", true, null), // Tab, newline, carriage‑return
        org.junit.jupiter.params.provider.Arguments.of("\t\n\r", true, null), // Mixed whitespace characters
        org.junit.jupiter.params.provider.Arguments.of("  \t  \n  ", true, null), // Non‑whitespace character
        org.junit.jupiter.params.provider.Arguments.of("abc", false, null), // Leading/trailing whitespace but contains non‑whitespace
        org.junit.jupiter.params.provider.Arguments.of("  abc  ", false, null), // Spaces between characters
        org.junit.jupiter.params.provider.Arguments.of("a b c", false, null), // Null argument – should raise NPE
        org.junit.jupiter.params.provider.Arguments.of(null, null, NullPointerException.class));
    }

    /**
     * Supplies the test data for the additional Unicode cases.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideAdditionalCases() {
        return Stream.of(// Form‑feed (\\f) – trimmed to empty
        org.junit.jupiter.params.provider.Arguments.of("\f", true), // Non‑breaking space (U+00A0) – not trimmed
        org.junit.jupiter.params.provider.Arguments.of("\u00A0", false), // Zero‑width space (U+200B) – not trimmed
        org.junit.jupiter.params.provider.Arguments.of("\u200B", false), // Unicode line separator (U+2028) – not trimmed
        org.junit.jupiter.params.provider.Arguments.of("\u2028", false), // NBSP followed by regular space and tab – NBSP remains
        org.junit.jupiter.params.provider.Arguments.of("\u00A0 \t", false), // Figure space (U+2007) – not trimmed
        org.junit.jupiter.params.provider.Arguments.of("\u2007", false), // Ideographic space (U+3000) – not trimmed
        org.junit.jupiter.params.provider.Arguments.of("\u3000", false), // Em space (U+2003) followed by regular spaces – EM space remains
        org.junit.jupiter.params.provider.Arguments.of("\u2003   ", false));
    }

    /**
     * Utility method to make invisible characters visible in assertion messages.
     */
    private static String escape(String s) {
        if (s == null) {
            return "null";
        }
        return s.replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r").replace("\f", "\\f").replace("\u00A0", "\\u00A0").replace("\u200B", "\\u200B").replace("\u2028", "\\u2028").replace("\u2007", "\\u2007").replace("\u3000", "\\u3000").replace("\u2003", "\\u2003");
    }

    @Test
    void emptyStringIsSpaceOnly() {
        assertTrue(recorder.isSpaceOnly(""), "An empty string should be considered space‑only");
    }

    @Test
    void onlySpacesIsSpaceOnly() {
        assertTrue(recorder.isSpaceOnly("   "), "String containing only spaces should be considered space‑only");
    }

    @Test
    void tabsNewlinesAndCarriageReturnAreSpaceOnly() {
        String whitespace = "\t \n\r  ";
        assertTrue(recorder.isSpaceOnly(whitespace), "String containing only whitespace characters should be considered space‑only");
    }

    @Test
    void nonSpaceCharacterIsNotSpaceOnly() {
        assertFalse(recorder.isSpaceOnly("a"), "A string with a non‑space character should not be considered space‑only");
    }

    @Test
    void mixedSpaceAndNonSpaceIsNotSpaceOnly() {
        assertFalse(recorder.isSpaceOnly("  abc  "), "A string that contains non‑space characters after trimming should not be considered space‑only");
    }

    @Test
    void whitespaceAroundNonSpaceIsNotSpaceOnly() {
        assertFalse(recorder.isSpaceOnly("\n\t xyz \t"), "Whitespace surrounding non‑space characters should not make the string space‑only");
    }

    /**
     * Parameterized test covering the first group of cases.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>input string (may be {@code null})</li>
     *   <li>expected boolean result (ignored when an exception is expected)</li>
     *   <li>expected exception type (or {@code null} when no exception)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] isSpaceOnly({0}) → {2 != null ? \"throws \" + 2.getSimpleName() : \"returns \" + 1}")
    @MethodSource("provideBasicCases")
    void testIsSpaceOnly_BasicGroup(String bodyStr, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // The method does not guard against null, so a NullPointerException is expected.
            assertThrows(expectedException, () -> recorder.isSpaceOnly(bodyStr), () -> "Calling isSpaceOnly(null) should throw " + expectedException.getSimpleName());
        } else {
            boolean actual = recorder.isSpaceOnly(bodyStr);
            assertEquals(expectedResult, actual, () -> "isSpaceOnly(\"" + escape(bodyStr) + "\") should return " + expectedResult);
        }
    }

    /**
     * Parameterized test for the second group of cases.
     * All inputs are non‑null, so we only verify the boolean result.
     */
    @ParameterizedTest(name = "[{index}] isSpaceOnly({0}) → {1}")
    @MethodSource("provideAdditionalCases")
    void testIsSpaceOnly_AdditionalGroup(String bodyStr, boolean expectedResult) {
        boolean actual = recorder.isSpaceOnly(bodyStr);
        assertEquals(expectedResult, actual, () -> "isSpaceOnly(\"" + escape(bodyStr) + "\") should return " + expectedResult);
    }
}
