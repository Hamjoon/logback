package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormatInfo_getMin_Test {

    private static Stream<Arguments> provideSetMinValues() {
        return Stream.of(Arguments.of(0), Arguments.of(123), Arguments.of(-456), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideValueOfStrings() {
        return Stream.of(Arguments.of("5", 5), Arguments.of("10.20", 10), // no explicit min component
        Arguments.of(".30", Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Default constructor should initialise min to Integer.MIN_VALUE")
    void defaultConstructorReturnsMinValue() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        int actualMin = formatInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actualMin, "When using the default constructor, getMin() should return Integer.MIN_VALUE");
    }

    @Test
    @DisplayName("Constructor with explicit min should return that value")
    void constructorWithMinReturnsProvidedValue() {
        // given
        int expectedMin = 5;
        // arbitrary, not relevant for this test
        int max = 10;
        FormatInfo formatInfo = new FormatInfo(expectedMin, max);
        // when
        int actualMin = formatInfo.getMin();
        // then
        assertEquals(expectedMin, actualMin, "getMin() should return the min value supplied to the (int,int) constructor");
    }

    @Test
    @DisplayName("Constructor with all parameters should return the supplied min")
    void fullConstructorReturnsSuppliedMin() {
        // given
        int expectedMin = 3;
        int max = 8;
        boolean leftPad = true;
        boolean leftTruncate = false;
        FormatInfo formatInfo = new FormatInfo(expectedMin, max, leftPad, leftTruncate);
        // when
        int actualMin = formatInfo.getMin();
        // then
        assertEquals(expectedMin, actualMin, "getMin() should return the min value supplied to the full constructor");
    }

    @Test
    @DisplayName("setMin should update the value returned by getMin")
    void setMinUpdatesInternalState() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        int newMin = 42;
        // when
        formatInfo.setMin(newMin);
        int actualMin = formatInfo.getMin();
        // then
        assertEquals(newMin, actualMin, "After calling setMin(int), getMin() should return the newly set value");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setMin({0}) → getMin() = {0}")
    @MethodSource("provideSetMinValues")
    @DisplayName("setMin should store various integer values correctly")
    void setMinVariousValues(int valueToSet) {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        formatInfo.setMin(valueToSet);
        int actual = formatInfo.getMin();
        // then
        assertEquals(valueToSet, actual, "getMin() must return the value previously set via setMin()");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("setMax alone must not change default min")
    void setMaxDoesNotAffectDefaultMin() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        formatInfo.setMax(10);
        int actual = formatInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actual, "Calling setMax() without touching min should leave min at its default");
    }

    @Test
    @DisplayName("setMin followed by setMax retains the previously set min")
    void setMinThenSetMaxKeepsMin() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        formatInfo.setMin(42);
        // when
        formatInfo.setMax(100);
        int actual = formatInfo.getMin();
        // then
        assertEquals(42, actual, "setMax() must not modify the min value that was set earlier");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("setLeftPad does not modify min")
    void setLeftPadDoesNotChangeMin() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        formatInfo.setLeftPad(true);
        int actual = formatInfo.getMin();
        // then
        assertEquals(Integer.MIN_VALUE, actual, "Changing left‑pad flag must not affect the stored min");
    }

    @Test
    @DisplayName("setLeftTruncate after setMin keeps the min unchanged")
    void setLeftTruncateDoesNotChangeMin() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        formatInfo.setMin(-1);
        // when
        formatInfo.setLeftTruncate(true);
        int actual = formatInfo.getMin();
        // then
        assertEquals(-1, actual, "Changing left‑truncate flag must not affect the stored min");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Multiple setMin calls keep the last value")
    void repeatedSetMinCalls_LastValueWins() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        formatInfo.setMin(1);
        formatInfo.setMin(2);
        formatInfo.setMin(1);
        int actual = formatInfo.getMin();
        // then
        assertEquals(1, actual, "After several setMin calls, getMin() should reflect the most recent value");
    }

    @Test
    @DisplayName("Repeated negative setMin calls keep the last negative value")
    void repeatedNegativeSetMinCalls_LastValueWins() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // when
        formatInfo.setMin(-500_000);
        formatInfo.setMin(-999_999);
        int actual = formatInfo.getMin();
        // then
        assertEquals(-999_999, actual, "The last setMin call determines the current min value");
    }

    @Test
    @DisplayName("Setting min close to Integer.MAX_VALUE is stored correctly")
    void setMinNearUpperBound() {
        // given
        FormatInfo formatInfo = new FormatInfo();
        // 2147483646
        int nearMax = Integer.MAX_VALUE - 1;
        // when
        formatInfo.setMin(nearMax);
        int actual = formatInfo.getMin();
        // then
        assertEquals(nearMax, actual, "Values close to Integer.MAX_VALUE must be stored without overflow");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") → min = {1}")
    @MethodSource("provideValueOfStrings")
    @DisplayName("FormatInfo.valueOf parses min component correctly")
    void valueOfParsesMinCorrectly(String input, int expectedMin) {
        // when
        FormatInfo formatInfo = FormatInfo.valueOf(input);
        int actual = formatInfo.getMin();
        // then
        assertEquals(expectedMin, actual, () -> "Parsing \"" + input + "\" should result in min = " + expectedMin);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling getMin on a null reference throws NullPointerException")
    void getMinOnNullReferenceThrowsNPE() {
        // given
        FormatInfo formatInfo = null;
        // when / then
        assertThrows(NullPointerException.class, () -> {
            // This line should trigger the NPE
            formatInfo.getMin();
        }, "Invoking getMin() on a null FormatInfo reference must throw NullPointerException");
    }
}