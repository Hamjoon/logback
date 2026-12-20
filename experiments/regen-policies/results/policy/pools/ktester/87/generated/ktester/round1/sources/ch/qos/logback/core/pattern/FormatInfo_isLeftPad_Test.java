package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_isLeftPad_Test {

    /**
     * Instance used by the tests that need a fresh object for each test.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly required but keeps the
        // pattern consistent with the template.
        formatInfo = null;
    }

    @Test
    @DisplayName("Default constructor sets leftPad to true")
    void defaultConstructor_leftPadIsTrue() {
        // given – formatInfo created in @BeforeEach (no‑arg constructor)
        // when
        boolean actual = formatInfo.isLeftPad();
        // then
        assertTrue(actual, "isLeftPad() should return true for a newly constructed FormatInfo");
    }

    @Test
    @DisplayName("Constructor with leftPad=false results in isLeftPad() returning false")
    void constructorWithLeftPadFalse_isLeftPadReturnsFalse() {
        // given – a FormatInfo created with an explicit leftPad flag set to false.
        // The full constructor signature is (int min, int max, boolean leftPad, boolean leftTruncate)
        FormatInfo customInfo = new FormatInfo(5, 10, false, true);
        // when
        boolean actual = customInfo.isLeftPad();
        // then
        assertFalse(actual, "isLeftPad() should reflect the leftPad flag supplied to the constructor");
    }

    @Test
    @DisplayName("setLeftPad(boolean) correctly updates the leftPad flag")
    void setLeftPad_updatesFlag() {
        // given – formatInfo created in @BeforeEach, default leftPad = true
        // when – change to false
        formatInfo.setLeftPad(false);
        boolean afterFirstSet = formatInfo.isLeftPad();
        // then
        assertFalse(afterFirstSet, "After setLeftPad(false) the flag should be false");
        // when – change back to true
        formatInfo.setLeftPad(true);
        boolean afterSecondSet = formatInfo.isLeftPad();
        // then
        assertTrue(afterSecondSet, "After setLeftPad(true) the flag should be true again");
    }

    @Test
    @DisplayName("valueOf parses a simple numeric string and leaves leftPad true")
    void valueOf_parsesNumber_leftPadRemainsTrue() {
        // given – a string that does not contain a leading minus sign.
        String input = "5";
        // when
        FormatInfo parsed = FormatInfo.valueOf(input);
        // then
        assertNotNull(parsed, "valueOf should never return null for a valid input");
        assertTrue(parsed.isLeftPad(), "Parsed FormatInfo should have leftPad == true for positive width specifications");
    }

    @Test
    @DisplayName("valueOf parses a negative width string and leftPad becomes false")
    void valueOf_parsesNegativeNumber_leftPadIsFalse() {
        // given – a string with a leading minus sign, which indicates left alignment.
        String input = "-5";
        // when
        FormatInfo parsed = FormatInfo.valueOf(input);
        // then
        assertNotNull(parsed, "valueOf should never return null for a valid input");
        assertFalse(parsed.isLeftPad(), "Parsed FormatInfo should have leftPad == false for negative width specifications");
    }

    @Test
    @DisplayName("valueOf throws IllegalArgumentException for malformed input")
    void valueOf_malformedInput_throwsException() {
        // given – an input that cannot be parsed into a FormatInfo.
        String malformed = "abc";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf(malformed), "valueOf should throw IllegalArgumentException for non‑numeric input");
    }
}
