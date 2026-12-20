package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnvUtil_getJDKVersion_Test {

    /**
     * Supplies all normal test cases (i.e. those that should return an int)
     * extracted from the JSON specification.
     *
     * @return a stream of arguments: version string, expected int, description
     */
    static Stream<Arguments> provideJDKVersionCases() {
        return Stream.of(// -----------------------------------------------------------------
        // Standard version strings
        // -----------------------------------------------------------------
        Arguments.of("1.8.0_275", 0, "String starts with '1.' – after reading '1' the next non‑digit resets version to 0."), Arguments.of("11.0.2", 11, "Digits are accumulated until a non‑digit ('.') is encountered; version != 1 so loop breaks."), Arguments.of("8", 8, "Only digits are present, loop finishes normally."), Arguments.of("1", 1, "Single digit '1' never meets a non‑digit condition, so version stays 1."), // -----------------------------------------------------------------
        // Empty and whitespace strings
        // -----------------------------------------------------------------
        Arguments.of("", 0, "Empty string – no digits, version remains 0."), Arguments.of("   ", 0, "String with only whitespace – first char not a digit, loop breaks immediately."), // -----------------------------------------------------------------
        // Non‑digit leading characters
        // -----------------------------------------------------------------
        Arguments.of("abc12", 0, "First character is a letter, loop breaks before any digit is processed."), Arguments.of("+11", 0, "Leading '+' is not a digit, loop exits immediately."), Arguments.of("-11", 0, "Leading '-' is not a digit, loop exits immediately."), // -----------------------------------------------------------------
        // Reset‑after‑'1' behaviour
        // -----------------------------------------------------------------
        Arguments.of("1a2", 2, "Read '1' → version=1; 'a' resets to 0; then '2' builds version=2."), Arguments.of("1.0", 0, "After reading '1', '.' triggers reset; next digit '0' yields version 0."), Arguments.of("1.2.3", 2, "Read '1' → reset on '.'; digit '2' builds version=2; next '.' breaks loop."), // -----------------------------------------------------------------
        // Leading zeros and multi‑digit accumulation
        // -----------------------------------------------------------------
        Arguments.of("01", 1, "Leading zero does not affect the numeric value."), Arguments.of("0012", 12, "Multiple leading zeros are ignored; final integer is 12."), Arguments.of("9_10", 9, "Digits accumulated until '_' (non‑digit); version != 1, loop breaks, returning 9."), // -----------------------------------------------------------------
        // Very large numeric strings (overflow handling)
        // -----------------------------------------------------------------
        Arguments.of("12345678901234567890", -1311768465, "Overflow occurs due to 32‑bit int arithmetic; result matches Java's overflow behaviour."));
    }

    @Test
    void testGetJDKVersionVariousInputs() {
        // Legacy “1.x” format – the leading “1.” should be ignored.
        assertEquals(4, EnvUtil.getJDKVersion("1.4.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5.xx"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5AA"));
        // Modern format – first numeric token is the version.
        assertEquals(9, EnvUtil.getJDKVersion("9EA"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(18, EnvUtil.getJDKVersion("18.3+xx"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
        // Edge cases
        // empty string
        assertEquals(0, EnvUtil.getJDKVersion(""));
        // no digits at start
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // “1” alone – version resets to 0
        assertEquals(0, EnvUtil.getJDKVersion("1"));
        // “1.” – same as above
        assertEquals(0, EnvUtil.getJDKVersion("1."));
        // “1.x” – non‑digit after 1 resets to 0
        assertEquals(0, EnvUtil.getJDKVersion("1.x"));
        // digits followed by letters
        assertEquals(12, EnvUtil.getJDKVersion("12beta"));
        // pure numeric string
        assertEquals(123, EnvUtil.getJDKVersion("123"));
    }

    /**
     * Executes {@link EnvUtil#getJDKVersion(String)} for a variety of inputs
     * and checks that the returned integer matches the expected value.
     *
     * @param javaVersionStr the version string supplied to the method
     * @param expected       the integer that should be returned
     * @param description    a short description of the scenario (used as test name)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideJDKVersionCases")
    void testGetJDKVersion(String javaVersionStr, int expected, String description) {
        assertEquals(expected, EnvUtil.getJDKVersion(javaVersionStr), description);
    }

    @Test
    @DisplayName("Null input should throw NullPointerException")
    void testGetJDKVersion_NullInput() {
        assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(null), "Passing null should result in NullPointerException when toCharArray() is invoked.");
    }
}
