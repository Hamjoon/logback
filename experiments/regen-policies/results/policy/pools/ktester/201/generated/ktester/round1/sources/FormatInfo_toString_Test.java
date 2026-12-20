package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_toString_Test {

    // used for the default‑constructor tests
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test that needs the default state.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        formatInfo = null;
    }

    @Test
    void toString_returnsCorrectRepresentationForDefaultConstructor() {
        // given – formatInfo is created in @BeforeEach with the default constructor
        String expected = "FormatInfo(" + Integer.MIN_VALUE + ", " + Integer.MAX_VALUE + ", true, true)";
        // when
        String actual = formatInfo.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_returnsCorrectRepresentationForAllArgsConstructor() {
        // given
        FormatInfo fi = new FormatInfo(5, 10, false, false);
        String expected = "FormatInfo(5, 10, false, false)";
        // when
        String actual = fi.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_reflectsChangesMadeThroughSetters() {
        // given – default instance from @BeforeEach
        formatInfo.setMin(3);
        formatInfo.setMax(7);
        formatInfo.setLeftPad(false);
        formatInfo.setLeftTruncate(true);
        String expected = "FormatInfo(3, 7, false, true)";
        // when
        String actual = formatInfo.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_handlesMixedPaddingAndTruncationFlags() {
        // given
        FormatInfo fi = new FormatInfo(-1, 0, true, false);
        String expected = "FormatInfo(-1, 0, true, false)";
        // when
        String actual = fi.toString();
        // then
        assertEquals(expected, actual);
    }

    /**
     * Default values – the freshly created object must reflect the class defaults.
     */
    @Test
    void toString_defaultValues() {
        String expected = "FormatInfo(" + Integer.MIN_VALUE + ", " + Integer.MAX_VALUE + ", true, true)";
        assertEquals(expected, formatInfo.toString(), "A newly instantiated FormatInfo should use its default field values.");
    }

    /**
     * Custom values – positive range, flags stay at default (true).
     */
    @Test
    void toString_customPositiveRange() {
        formatInfo.setMin(5);
        formatInfo.setMax(10);
        String expected = "FormatInfo(5, 10, true, true)";
        assertEquals(expected, formatInfo.toString(), "After setting min=5 and max=10, toString() must display the updated bounds.");
    }

    /**
     * Custom values – negative range, flags stay at default (true).
     */
    @Test
    void toString_customNegativeRange() {
        formatInfo.setMin(-5);
        formatInfo.setMax(-1);
        String expected = "FormatInfo(-5, -1, true, true)";
        assertEquals(expected, formatInfo.toString(), "Negative numeric bounds must be shown verbatim.");
    }

    /**
     * Left padding disabled while numeric bounds are zero.
     */
    @Test
    void toString_leftPaddingDisabled() {
        formatInfo.setMin(0);
        formatInfo.setMax(0);
        formatInfo.setLeftPad(false);
        String expected = "FormatInfo(0, 0, false, true)";
        assertEquals(expected, formatInfo.toString(), "When leftPad is false the flag must appear as false.");
    }

    /**
     * Left truncation disabled while numeric bounds are positive.
     */
    @Test
    void toString_leftTruncationDisabled() {
        formatInfo.setMin(1);
        formatInfo.setMax(2);
        formatInfo.setLeftTruncate(false);
        String expected = "FormatInfo(1, 2, true, false)";
        assertEquals(expected, formatInfo.toString(), "When leftTruncate is false the flag must appear as false.");
    }

    /**
     * Combined flag changes and extreme numeric values (min > max).
     */
    @Test
    void toString_combinedFlagsExtremeNumeric() {
        formatInfo.setMin(Integer.MAX_VALUE);
        formatInfo.setMax(Integer.MIN_VALUE);
        formatInfo.setLeftPad(false);
        formatInfo.setLeftTruncate(false);
        String expected = "FormatInfo(" + Integer.MAX_VALUE + ", " + Integer.MIN_VALUE + ", false, false)";
        assertEquals(expected, formatInfo.toString(), "toString() concatenates current field values without validation.");
    }

    /**
     * Min equals Max, both flags remain true.
     */
    @Test
    void toString_minEqualsMaxBothFlagsTrue() {
        formatInfo.setMin(3);
        formatInfo.setMax(3);
        String expected = "FormatInfo(3, 3, true, true)";
        assertEquals(expected, formatInfo.toString(), "Identical min and max must be shown correctly.");
    }

    /**
     * Min greater than Max, flags stay true.
     */
    @Test
    void toString_minGreaterThanMaxFlagsTrue() {
        formatInfo.setMax(5);
        // min > max
        formatInfo.setMin(10);
        String expected = "FormatInfo(10, 5, true, true)";
        assertEquals(expected, formatInfo.toString(), "When min > max the values are still reported as‑is.");
    }

    /**
     * Extreme numeric defaults with both flags false.
     */
    @Test
    void toString_extremeNumericBothFlagsFalse() {
        formatInfo.setMin(Integer.MIN_VALUE);
        formatInfo.setMax(Integer.MAX_VALUE);
        formatInfo.setLeftPad(false);
        formatInfo.setLeftTruncate(false);
        String expected = "FormatInfo(" + Integer.MIN_VALUE + ", " + Integer.MAX_VALUE + ", false, false)";
        assertEquals(expected, formatInfo.toString(), "Both flags disabled together with extreme bounds.");
    }

    /**
     * Mixed flags with negative range (only leftPad disabled).
     */
    @Test
    void toString_mixedFlagsNegativeRange() {
        formatInfo.setMin(-10);
        formatInfo.setMax(-2);
        formatInfo.setLeftPad(false);
        // leftTruncate stays true (default)
        String expected = "FormatInfo(-10, -2, false, true)";
        assertEquals(expected, formatInfo.toString(), "Only leftPad disabled must be reflected while leftTruncate stays true.");
    }

    /**
     * Sequential updates – the final state after a series of mutations.
     */
    @Test
    void toString_sequentialUpdates() {
        // first mutation block
        formatInfo.setMin(1);
        formatInfo.setMax(5);
        formatInfo.setLeftPad(false);
        formatInfo.setLeftTruncate(false);
        // second mutation block – overwrite previous values
        formatInfo.setMin(2);
        formatInfo.setMax(4);
        formatInfo.setLeftPad(true);
        formatInfo.setLeftTruncate(true);
        String expected = "FormatInfo(2, 4, true, true)";
        assertEquals(expected, formatInfo.toString(), "The final state after sequential updates must be reported.");
    }

    /**
     * Zero range with leftTruncate false (leftPad stays true).
     */
    @Test
    void toString_zeroRangeLeftTruncateFalse() {
        formatInfo.setMin(0);
        formatInfo.setMax(0);
        formatInfo.setLeftTruncate(false);
        String expected = "FormatInfo(0, 0, true, false)";
        assertEquals(expected, formatInfo.toString(), "Correct flag combination when leftTruncate is false.");
    }

    /**
     * Only leftPad false with a positive range.
     */
    @Test
    void toString_onlyLeftPadFalsePositiveRange() {
        formatInfo.setMin(7);
        formatInfo.setMax(9);
        formatInfo.setLeftPad(false);
        // leftTruncate remains true
        String expected = "FormatInfo(7, 9, false, true)";
        assertEquals(expected, formatInfo.toString(), "Only leftPad disabled must be reflected in the string.");
    }
}