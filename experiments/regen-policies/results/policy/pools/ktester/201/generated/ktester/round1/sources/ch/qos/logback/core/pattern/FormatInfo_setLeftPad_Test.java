package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormatInfo_setLeftPad_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so that the default values are applied.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        formatInfo = null;
    }

    @Test
    @DisplayName("Default leftPad should be true")
    void defaultLeftPadIsTrue() {
        // given – formatInfo is created in @BeforeEach
        // when – we query the flag without modifying it
        boolean leftPad = formatInfo.isLeftPad();
        // then
        assertTrue(leftPad, "The default leftPad flag must be true");
    }

    @Test
    @DisplayName("setLeftPad(false) updates the flag to false")
    void setLeftPadToFalse() {
        // given
        assertTrue(formatInfo.isLeftPad(), "Precondition: default should be true");
        // when
        formatInfo.setLeftPad(false);
        // then
        assertFalse(formatInfo.isLeftPad(), "leftPad flag should be false after setLeftPad(false)");
    }

    @Test
    @DisplayName("setLeftPad(true) keeps the flag true")
    void setLeftPadToTrue() {
        // given
        // change state first
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "Precondition: flag should be false after previous change");
        // when
        formatInfo.setLeftPad(true);
        // then
        assertTrue(formatInfo.isLeftPad(), "leftPad flag should be true after setLeftPad(true)");
    }

    @Test
    @DisplayName("setLeftPad does not affect min and max values")
    void setLeftPadDoesNotChangeMinMax() {
        // given
        FormatInfo other = new FormatInfo(5, 10);
        assertEquals(5, other.getMin(), "Precondition: min should be 5");
        assertEquals(10, other.getMax(), "Precondition: max should be 10");
        // when
        other.setLeftPad(false);
        // then
        assertEquals(5, other.getMin(), "min value must remain unchanged");
        assertEquals(10, other.getMax(), "max value must remain unchanged");
    }

    /**
     * Executes the four scenarios described in the {@code setLeftPad} group:
     * <ul>
     *   <li>set true when default is true</li>
     *   <li>set false when default is true</li>
     *   <li>set false when already false (idempotent)</li>
     *   <li>set true after having set false (idempotent after a change)</li>
     * </ul>
     *
     * @param leftAlign   value passed to {@code setLeftPad}
     * @param preState    {@code "none"} = no prior call,
     *                    {@code "true"}  = call {@code setLeftPad(true)} before the test,
     *                    {@code "false"} = call {@code setLeftPad(false)} before the test
     * @param expected    the expected result of {@code isLeftPad()} after the call
     */
    @ParameterizedTest(name = "[{index}] preState={1}, setLeftPad({0}) → expect {2}")
    @CsvSource({ // leftAlign, preState, expected
    // default true, set true (no‑op)
    "true,  none,   true", // default true, set false
    "false, none,   false", // already false, set false again (idempotent)
    "false, false,  false", // after false, set true (state flip)
    "true,  false,  true" })
    @DisplayName("Parameterized tests for setLeftPad JSON group")
    void parameterizedSetLeftPadTests(boolean leftAlign, String preState, boolean expected) {
        // ----- arrange ----------------------------------------------------
        // Apply any required pre‑state.
        switch(preState) {
            case "true":
                formatInfo.setLeftPad(true);
                break;
            case "false":
                formatInfo.setLeftPad(false);
                break;
            case "none":
                // leave at default (true)
                break;
            default:
                fail("Unsupported preState value: " + preState);
        }
        // ----- act --------------------------------------------------------
        formatInfo.setLeftPad(leftAlign);
        // ----- assert -----------------------------------------------------
        assertEquals(expected, formatInfo.isLeftPad(), String.format("After preState='%s' and setLeftPad(%s) the flag should be %s", preState, leftAlign, expected));
    }

    /**
     * Verifies a sequence of state transitions:
     * <ol>
     *   <li>default true → set false (expect false)</li>
     *   <li>set true (expect true)</li>
     *   <li>set true again (idempotent, still true)</li>
     * </ol>
     */
    @Test
    @DisplayName("State‑transition sequence for setLeftPad")
    void setLeftPadStateTransitions() {
        // Step 1: default (true) → false
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "After first call setLeftPad(false) the flag must be false");
        // Step 2: false → true
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "After second call setLeftPad(true) the flag must be true");
        // Step 3: true → true (idempotent)
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "After third call setLeftPad(true) the flag must remain true");
    }
}
