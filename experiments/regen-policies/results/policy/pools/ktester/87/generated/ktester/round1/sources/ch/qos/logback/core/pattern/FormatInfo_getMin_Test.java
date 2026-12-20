package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class FormatInfo_getMin_Test {

    private FormatInfo defaultInfo;

    private FormatInfo minMaxInfo;

    private FormatInfo fullInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh instances for each test to avoid cross‑test interference.
        // min = Integer.MIN_VALUE
        defaultInfo = new FormatInfo();
        // min = 5
        minMaxInfo = new FormatInfo(5, 10);
        // min = 7
        fullInfo = new FormatInfo(7, 15, true, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state leaks to other tests.
        defaultInfo = null;
        minMaxInfo = null;
        fullInfo = null;
    }

    private static Stream<Arguments> provideSetMinValues() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(0, 0), Arguments.of(-123, -123), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideValidValueOfStrings() {
        return Stream.of(// simple integer
        Arguments.of("15", 15), // min with max
        Arguments.of("15.30", 15), // left‑align flag (negative sign indicates padding, not negative min)
        Arguments.of("-15", 15), // leading zeros
        Arguments.of("0015", 15));
    }

    private static Stream<String> provideInvalidValueOfStrings() {
        return Stream.of(// non‑numeric
        "abc", // null argument
        null, // empty string
        "", // multiple dots
        "12.34.56");
    }

    @Test
    void getMin_returnsIntegerMinValue_forDefaultConstructor() {
        // given – defaultInfo is created in @BeforeEach
        // when
        int actualMin = defaultInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actualMin, "Default constructor should initialise min to Integer.MIN_VALUE");
    }

    @Test
    void getMin_returnsProvidedMin_forTwoArgConstructor() {
        // given – minMaxInfo constructed with min = 5
        // when
        int actualMin = minMaxInfo.getMin();
        // then
        assertEquals(5, actualMin, "Two‑argument constructor should expose the supplied min value");
    }

    @Test
    void getMin_returnsProvidedMin_forFourArgConstructor() {
        // given – fullInfo constructed with min = 7
        // when
        int actualMin = fullInfo.getMin();
        // then
        assertEquals(7, actualMin, "Four‑argument constructor should expose the supplied min value");
    }

    @Test
    void getMin_reflectsChangeAfterSetMin() {
        // given
        int newMin = 42;
        defaultInfo.setMin(newMin);
        // when
        int actualMin = defaultInfo.getMin();
        // then
        assertEquals(newMin, actualMin, "setMin should update the value returned by getMin");
    }

    @ParameterizedTest(name = "{index} ⇒ setMin({0}) expects {1}")
    @MethodSource("provideSetMinValues")
    void getMin_reflectsSetMin_calls(int setValue, int expected) {
        // given a fresh instance
        FormatInfo info = new FormatInfo();
        // when
        info.setMin(setValue);
        // then
        assertEquals(expected, info.getMin(), () -> "After setMin(" + setValue + "), getMin() should return " + expected);
    }

    @Test
    void getMin_reflectsLastSetMin_whenSetMinCalledMultipleTimes() {
        // given
        FormatInfo info = new FormatInfo();
        info.setMin(100);
        // last call should win
        info.setMin(42);
        // when
        int actual = info.getMin();
        // then
        assertEquals(42, actual, "The last call to setMin should determine the value returned by getMin");
    }

    @Test
    void getMin_unchanged_afterSetMax() {
        // given
        defaultInfo.setMax(123);
        // when
        int actual = defaultInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actual, "Calling setMax should not modify the min value");
    }

    @Test
    void getMin_unchanged_afterSetLeftPad() {
        // given
        defaultInfo.setLeftPad(true);
        // when
        int actual = defaultInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actual, "Calling setLeftPad should not modify the min value");
    }

    @Test
    void getMin_unchanged_afterSetLeftTruncate() {
        // given
        defaultInfo.setLeftTruncate(true);
        // when
        int actual = defaultInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actual, "Calling setLeftTruncate should not modify the min value");
    }

    @ParameterizedTest(name = "{index} ⇒ valueOf(\"{0}\") expects min={1}")
    @MethodSource("provideValidValueOfStrings")
    void getMin_parsedFromValueOf_validStrings(String formatString, int expectedMin) {
        // when
        FormatInfo parsed = FormatInfo.valueOf(formatString);
        // then
        assertNotNull(parsed, "valueOf should never return null for a valid string");
        assertEquals(expectedMin, parsed.getMin(), () -> "Parsing \"" + formatString + "\" should yield min=" + expectedMin);
    }

    @ParameterizedTest(name = "{index} ⇒ valueOf(\"{0}\") throws IllegalArgumentException")
    @MethodSource("provideInvalidValueOfStrings")
    void valueOf_invalidStrings_throwsIllegalArgumentException(String formatString) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf(formatString), () -> "valueOf(\"" + formatString + "\") should throw IllegalArgumentException");
    }

    @Test
    void valueOf_parsedObject_hasCorrectMinAndDefaultMax() {
        // given a format that only specifies min
        FormatInfo info = FormatInfo.valueOf("20");
        // then
        assertEquals(20, info.getMin(), "Parsed min should be 20");
        // max defaults to Integer.MAX_VALUE (implementation detail) – we only assert it's not the min
        assertTrue(info.getMax() >= info.getMin(), "Parsed max should be greater than or equal to min");
    }
}
