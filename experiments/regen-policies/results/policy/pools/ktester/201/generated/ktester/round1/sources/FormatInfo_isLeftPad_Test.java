package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class FormatInfo_isLeftPad_Test {

    /**
     * Instance used in the {@code @BeforeEach} setup.
     */
    private FormatInfo formatInfo;

    /**
     * Create a fresh {@link FormatInfo} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – leftPad defaults to {@code true}
        formatInfo = new FormatInfo();
    }

    static Stream<Arguments> defaultAndSetterProvider() {
        return Stream.of(// default constructor – leftPad defaults to true (setValue true → expected true)
        Arguments.of(true, true), // set false explicitly
        Arguments.of(false, false));
    }

    static Stream<Arguments> valueOfParsingProvider() {
        return Stream.of(// "-10" means left‑align → leftPad = false
        Arguments.of("-10", false), // "10" means right‑align (default) → leftPad = true
        Arguments.of("10", true));
    }

    /**
     * The default constructor should initialise {@code leftPad} to {@code true}.
     */
    @Test
    void defaultConstructor_leftPadIsTrue() {
        assertTrue(formatInfo.isLeftPad(), "Default FormatInfo should have leftPad = true");
    }

    /**
     * The three‑argument constructor (min, max, leftPad) should respect the supplied flag.
     */
    @Test
    void threeArgConstructor_leftPadTrue() {
        // leftTruncate set to false (irrelevant for this test)
        FormatInfo fi = new FormatInfo(5, 10, true, false);
        assertTrue(fi.isLeftPad(), "Four‑arg constructor with leftPad = true should return true");
    }

    /**
     * The three‑argument constructor (min, max, leftPad) should respect the supplied flag when false.
     */
    @Test
    void threeArgConstructor_leftPadFalse() {
        // leftTruncate set to false (irrelevant for this test)
        FormatInfo fi = new FormatInfo(5, 10, false, false);
        assertFalse(fi.isLeftPad(), "Four‑arg constructor with leftPad = false should return false");
    }

    /**
     * The full‑argument constructor should respect the supplied leftPad flag.
     */
    @Test
    void fullConstructor_leftPadTrue() {
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertTrue(fi.isLeftPad(), "Full constructor with leftPad = true should return true");
    }

    /**
     * The full‑argument constructor should respect the supplied leftPad flag when false.
     */
    @Test
    void fullConstructor_leftPadFalse() {
        FormatInfo fi = new FormatInfo(1, 2, false, true);
        assertFalse(fi.isLeftPad(), "Full constructor with leftPad = false should return false");
    }

    /**
     * The {@code setLeftPad} mutator must change the value returned by {@code isLeftPad}.
     */
    @Test
    void setLeftPad_changesValue() {
        // initially true (default constructor)
        assertTrue(formatInfo.isLeftPad());
        // change to false
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "After setLeftPad(false) isLeftPad() should return false");
        // change back to true
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "After setLeftPad(true) isLeftPad() should return true");
    }

    /**
     * Group: {@code FormatInfo.isLeftPad() default and setter behavior}
     *
     * <p>Three scenarios are exercised via a parameterised test:
     * <ul>
     *   <li>Default instance (should be true).</li>
     *   <li>Explicitly set to true.</li>
     *   <li>Explicitly set to false.</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index} => set={0}, expected={1}")
    @MethodSource("defaultAndSetterProvider")
    void defaultAndSetterBehavior(boolean setValue, boolean expected) {
        if (setValue) {
            formatInfo.setLeftPad(true);
        } else {
            formatInfo.setLeftPad(false);
        }
        assertEquals(expected, formatInfo.isLeftPad(), "After setLeftPad(" + setValue + ") isLeftPad() should be " + expected);
    }

    /**
     * Group: {@code FormatInfo.isLeftPad() toggling sequence}
     *
     * <p>Two separate tests verify that the last call to {@code setLeftPad}
     * wins, regardless of the number of previous toggles.</p>
     */
    @Test
    void togglingSequence_lastCallTrue() {
        formatInfo.setLeftPad(true);
        formatInfo.setLeftPad(false);
        // last call
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "After true → false → true sequence, isLeftPad() must be true");
    }

    @Test
    void togglingSequence_lastCallFalse() {
        formatInfo.setLeftPad(false);
        formatInfo.setLeftPad(true);
        // last call
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "After false → true → false sequence, isLeftPad() must be false");
    }

    /**
     * Group: {@code FormatInfo.isLeftPad() unaffected by other flags}
     *
     * <p>Changing {@code leftTruncate} must not influence {@code leftPad}.</p>
     */
    @Test
    void leftTruncateDoesNotAffectLeftPad_defaultTrue() {
        // leftPad is true by default
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftPad(), "Calling setLeftTruncate(true) must not change default leftPad (true)");
    }

    @Test
    void leftTruncateDoesNotAffectLeftPad_afterSetter() {
        // make leftPad false
        formatInfo.setLeftPad(false);
        // change unrelated flag
        formatInfo.setLeftTruncate(true);
        assertFalse(formatInfo.isLeftPad(), "After setLeftPad(false) and setLeftTruncate(true), leftPad must stay false");
    }

    /**
     * Group: {@code FormatInfo.isLeftPad() derived from valueOf parsing}
     *
     * <p>Parsing strings with and without a leading minus sign determines the
     * initial {@code leftPad} value.</p>
     */
    @ParameterizedTest(name = "{index} => pattern=''{0}'', expected={1}")
    @MethodSource("valueOfParsingProvider")
    void valueOfParsing_setsLeftPadCorrectly(String pattern, boolean expected) {
        FormatInfo parsed = FormatInfo.valueOf(pattern);
        assertEquals(expected, parsed.isLeftPad(), "Parsing '" + pattern + "' should produce leftPad=" + expected);
    }

    /**
     * Verify that an explicit {@code setLeftPad(false)} after parsing a string
     * with leftPad true overrides the parsed value.
     */
    @Test
    void parsedThenSetterOverrides() {
        // leftPad true
        FormatInfo fi = FormatInfo.valueOf("10");
        assertTrue(fi.isLeftPad(), "Parsed FormatInfo should initially have leftPad = true");
        fi.setLeftPad(false);
        assertFalse(fi.isLeftPad(), "After setLeftPad(false) the flag must be false");
    }

    /**
     * Group: {@code FormatInfo.isLeftPad() null reference safety}
     *
     * <p>Calling an instance method on a {@code null} reference must throw
     * {@link NullPointerException} – this is the standard Java behaviour.</p>
     */
    @Test
    void isLeftPad_onNullReference_throwsNPE() {
        FormatInfo nullInfo = null;
        assertThrows(NullPointerException.class, () -> nullInfo.isLeftPad(), "Invoking isLeftPad() on a null reference should throw NullPointerException");
    }
}
