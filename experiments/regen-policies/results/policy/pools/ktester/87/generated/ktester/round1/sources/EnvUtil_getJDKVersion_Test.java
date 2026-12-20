package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class EnvUtil_getJDKVersion_Test {

    /**
     * Preserve the original {@code java.version} system property for safety.
     */
    private static String originalJavaVersion;

    @BeforeAll
    static void setupBeforeAll() {
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the system property in case a test changes it.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up – ensure the original value is put back.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    /**
     * Supplies all non‑null test cases where an integer result is expected.
     */
    private static Stream<Arguments> jdkVersionProvider() {
        return Stream.of(// Legacy style strings
        Arguments.of("1.8.0_271", 8), Arguments.of("1.5", 5), Arguments.of("1.5.xx", 5), Arguments.of("1.5AA", 5), Arguments.of("1.4.xx", 4), // Modern style strings
        Arguments.of("11.0.2", 11), Arguments.of("9", 9), Arguments.of("9EA", 9), Arguments.of("9.0.1", 9), Arguments.of("18.3+xx", 18), Arguments.of("21.0.1", 21), Arguments.of("100.0.0", 100), // Reset‑after‑legacy‑one cases
        Arguments.of("1a2", 2), Arguments.of("1a8", 8), Arguments.of("1a0", 0), Arguments.of("1a01", 1), Arguments.of("1a", 0), Arguments.of("1.", 0), Arguments.of("1.0", 0), Arguments.of("1.9", 9), Arguments.of("1.10", 10), Arguments.of("1..8", 0), Arguments.of("1_8", 8), Arguments.of("1-8", 8), // Simple numeric strings
        Arguments.of("0", 0), Arguments.of("00", 0), Arguments.of("01", 1), Arguments.of("0012", 12), Arguments.of("10", 10), Arguments.of("10.0", 10), Arguments.of("10a", 10), // Mixed digit / non‑digit strings
        Arguments.of("12.34", 12), Arguments.of("12b3", 12), Arguments.of("8.1", 8), Arguments.of("0a1", 0), Arguments.of("v1.8", 0), Arguments.of(" 11", 0), Arguments.of("+11", 0), // Empty / whitespace only
        Arguments.of("", 0), // Single‑character edge cases
        Arguments.of("1", 1), Arguments.of("0", 0), // Additional cases from the original scaffold
        Arguments.of("1.0.1", 0), Arguments.of("1b", 0), Arguments.of("1b3", 0), Arguments.of("1b2", 0));
    }

    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of((String) null));
    }

    @Test
    void typicalLegacyVersions() {
        assertEquals(4, EnvUtil.getJDKVersion("1.4.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5AA"));
    }

    @Test
    void modernVersions() {
        assertEquals(9, EnvUtil.getJDKVersion("9EA"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(18, EnvUtil.getJDKVersion("18.3+xx"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
    }

    @Test
    void versionResetAfterLegacyOne() {
        // "1a8" → after reading '1' (version=1) the non‑digit 'a' resets to 0,
        // then '8' yields version 8.
        assertEquals(8, EnvUtil.getJDKVersion("1a8"));
    }

    @Test
    void versionWithLeadingZeroes() {
        assertEquals(0, EnvUtil.getJDKVersion("0"));
        assertEquals(0, EnvUtil.getJDKVersion("00"));
        assertEquals(10, EnvUtil.getJDKVersion("01"));
    }

    @Test
    void versionWithMultipleDigitsAfterReset() {
        // "1.10" → '1' → version=1, '.' resets to 0, then '1','0' → 10
        assertEquals(10, EnvUtil.getJDKVersion("1.10"));
    }

    @Test
    void emptyStringReturnsZero() {
        assertEquals(0, EnvUtil.getJDKVersion(""));
    }

    @Test
    void nonDigitPrefixReturnsZero() {
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion("!@#"));
    }

    @Test
    void nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(null));
    }

    @Test
    void onlyNonDigitCharactersAfterLegacyOne() {
        // "1xyz" → '1' (version=1), then 'x' resets to 0, subsequent chars are ignored.
        assertEquals(0, EnvUtil.getJDKVersion("1xyz"));
    }

    @Test
    void longNumericSequence() {
        // Simulate a future JDK version string like "100.0.0"
        assertEquals(100, EnvUtil.getJDKVersion("100.0.0"));
    }

    /**
     * Executes the full matrix of valid and edge‑case inputs defined in the
     * JSON document.  Each {@link Arguments} entry contains the input string
     * and the expected integer result.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("jdkVersionProvider")
    void getJDKVersion_returnsExpected(String javaVersionStr, int expected) {
        assertEquals(expected, EnvUtil.getJDKVersion(javaVersionStr), () -> "Failed for input: \"" + javaVersionStr + "\"");
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}.
     */
    @ParameterizedTest
    @MethodSource("nullInputProvider")
    void getJDKVersion_nullInput_throwsNPE(String nullInput) {
        assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(nullInput));
    }
}
