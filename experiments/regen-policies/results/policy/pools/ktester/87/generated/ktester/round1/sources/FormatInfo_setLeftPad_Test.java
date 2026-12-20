package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setLeftPad_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so that default values are applied.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up after each test.
        formatInfo = null;
    }

    /**
     * Supplies the two test cases extracted from the provided JSON.
     *
     * @return a stream of arguments: leftAlign, expectedIsLeftPad
     */
    private static Stream<Arguments> provideSetLeftPadCases() {
        return Stream.of(// { "parameter": "leftAlign", "value": true }
        Arguments.of(true, true), // { "parameter": "leftAlign", "value": false }
        Arguments.of(false, false));
    }

    @Test
    @DisplayName("Default leftPad value should be true")
    void defaultLeftPadIsTrue() {
        // given – formatInfo is created in @BeforeEach
        // when – we simply query the flag
        boolean leftPad = formatInfo.isLeftPad();
        // then – the default must be true
        assertTrue(leftPad, "leftPad should be true by default");
    }

    @Test
    @DisplayName("setLeftPad(false) disables left padding")
    void setLeftPadToFalse() {
        // given – default leftPad is true
        assertTrue(formatInfo.isLeftPad(), "pre‑condition: leftPad must start as true");
        // when
        formatInfo.setLeftPad(false);
        // then
        assertFalse(formatInfo.isLeftPad(), "leftPad should be false after setLeftPad(false)");
    }

    @Test
    @DisplayName("setLeftPad(true) enables left padding even after being disabled")
    void setLeftPadToTrueAfterFalse() {
        // given – disable leftPad first
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "pre‑condition: leftPad should be false");
        // when
        formatInfo.setLeftPad(true);
        // then
        assertTrue(formatInfo.isLeftPad(), "leftPad should be true after setLeftPad(true)");
    }

    @Test
    @DisplayName("Changing leftPad does not affect min and max values")
    void leftPadChangeDoesNotAffectMinMax() {
        // given – construct with explicit min/max values
        // The two‑arg constructor is part of the original Logback API.
        FormatInfo customInfo = new FormatInfo(5, 10);
        assertEquals(5, customInfo.getMin(), "pre‑condition: min must be 5");
        assertEquals(10, customInfo.getMax(), "pre‑condition: max must be 10");
        // when – toggle leftPad
        customInfo.setLeftPad(false);
        assertFalse(customInfo.isLeftPad(), "leftPad should be false after change");
        // then – min and max remain unchanged
        assertEquals(5, customInfo.getMin(), "min must remain unchanged after leftPad modification");
        assertEquals(10, customInfo.getMax(), "max must remain unchanged after leftPad modification");
    }

    /**
     * Parameterised test that covers the JSON‑driven scenarios:
     * <ul>
     *   <li>setLeftPad(true) → isLeftPad() returns true</li>
     *   <li>setLeftPad(false) → isLeftPad() returns false</li>
     * </ul>
     *
     * @param leftAlign the argument passed to {@link FormatInfo#setLeftPad(boolean)}
     * @param expected  the expected result of {@link FormatInfo#isLeftPad()}
     */
    @ParameterizedTest(name = "setLeftPad({0}) → isLeftPad() == {1}")
    @MethodSource("provideSetLeftPadCases")
    @DisplayName("JSON‑driven setLeftPad scenarios")
    void setLeftPadParameterized(boolean leftAlign, boolean expected) {
        // when
        formatInfo.setLeftPad(leftAlign);
        // then
        assertEquals(expected, formatInfo.isLeftPad(), () -> String.format("After setLeftPad(%s) expected isLeftPad() to be %s", leftAlign, expected));
    }
}
