package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EnvUtil_getJDKVersion_Test {

    /**
     * Holds the original {@code java.version} system property so we can restore it after the suite runs.
     */
    private static String originalJavaVersion;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original system property – the tests may change it.
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the system property after each test to avoid cross‑test contamination.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up – ensure the original value is restored for any subsequent tests.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    /**
     * Supplies all non‑null inputs that are expected to produce a concrete integer result.
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// Typical legacy and modern strings
        arguments("1.8.0_275", 8), arguments("11.0.2", 11), // Strings that start with a non‑digit
        arguments("jdk-17", 0), // Empty string
        arguments("", 0), // Digits followed by a non‑digit while version == 1 (reset to 0 then continue)
        arguments("1a2", 2), // Single digit '1'
        arguments("1", 1), // Digit '1' followed by a dot – reset to 0
        arguments("1.", 0), // Various edge cases from the JSON payload
        arguments("1.9", 9), arguments("1..0", 0), arguments("1_8", 8), arguments("001", 1), arguments("01", 1), arguments("0.9", 0), arguments("9abc", 9), arguments("10.0", 10), arguments("1.10", 10), arguments("12345", 12345), arguments(" 1.8", 0), arguments("+11", 0), arguments("-1", 0), arguments("a123", 0), arguments("abc", 0), arguments("12a", 12), arguments("12abc", 12), arguments("1.2.3", 2));
    }

    /**
     * Supplies the single case that should result in a NullPointerException.
     */
    private static Stream<Arguments> provideNullCase() {
        return Stream.of(// the actual value is ignored; we just need a placeholder
        arguments((String) null));
    }

    @Test
    void shouldParseLegacyVersionStrings() {
        assertEquals(4, EnvUtil.getJDKVersion("1.4.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5AA"));
        assertEquals(6, EnvUtil.getJDKVersion("1.6"));
        assertEquals(7, EnvUtil.getJDKVersion("1.7"));
        assertEquals(8, EnvUtil.getJDKVersion("1.8"));
    }

    @Test
    void shouldParseModernVersionStrings() {
        assertEquals(9, EnvUtil.getJDKVersion("9"));
        assertEquals(9, EnvUtil.getJDKVersion("9EA"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(17, EnvUtil.getJDKVersion("17.0.2"));
        assertEquals(18, EnvUtil.getJDKVersion("18.3+xx"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
    }

    @Test
    void shouldStopParsingWhenNonDigitAfterFirstSegment() {
        // After the first numeric segment, any non‑digit that is not part of a
        // leading “1.” sequence terminates parsing.
        assertEquals(1, EnvUtil.getJDKVersion("1x"));
        assertEquals(0, EnvUtil.getJDKVersion("1."));
        assertEquals(0, EnvUtil.getJDKVersion("1"));
        // The algorithm treats the leading “1” as a version of 1 only if it is
        // followed by a dot; otherwise it falls back to 0.
        assertEquals(0, EnvUtil.getJDKVersion("1a"));
    }

    @Test
    void shouldReturnZeroForEmptyOrNonNumericStrings() {
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion("."));
    }

    @Test
    void shouldHandleVeryLargeVersionNumbers() {
        // Ensure that the method does not overflow for reasonable inputs.
        assertEquals(123456, EnvUtil.getJDKVersion("123456"));
        assertEquals(123456, EnvUtil.getJDKVersion("123456.xxx"));
    }

    @Test
    void shouldBeRobustAgainstNullInput() {
        // The method does not guard against null, so we expect a NPE.
        assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(null));
    }

    /**
     * Parameterized test that verifies the expected integer result for a
     * collection of representative version strings.
     *
     * The data originates from the JSON block supplied with the kata.
     */
    @ParameterizedTest(name = "[{index}] getJDKVersion({0}) = {1}")
    @MethodSource("provideSuccessfulCases")
    void shouldParseVersionStringAccordingToSpecification(String input, int expected) {
        assertEquals(expected, EnvUtil.getJDKVersion(input));
    }

    /**
     * Parameterized test that verifies a {@link NullPointerException} is thrown
     * when the input is {@code null}.  The JSON test suite contains exactly one
     * such case.
     */
    @ParameterizedTest(name = "[{index}] getJDKVersion(null) throws NPE")
    @MethodSource("provideNullCase")
    void shouldThrowNPEForNullInput(String ignored) {
        assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(null));
    }
}
