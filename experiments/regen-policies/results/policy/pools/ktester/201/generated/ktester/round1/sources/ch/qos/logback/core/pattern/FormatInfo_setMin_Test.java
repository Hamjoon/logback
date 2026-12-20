package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setMin_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor to get the default state
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test
        formatInfo = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Integer.MIN_VALUE (sentinel)
        Arguments.of(Integer.MIN_VALUE), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE), // zero
        Arguments.of(0), // negative number
        Arguments.of(-5), // positive number
        Arguments.of(10));
    }

    private static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(// Integer.MIN_VALUE + 1
        Arguments.of(Integer.MIN_VALUE + 1), // Integer.MAX_VALUE - 1
        Arguments.of(Integer.MAX_VALUE - 1), // -1 (boundary negative)
        Arguments.of(-1), // 1 (boundary positive)
        Arguments.of(1), // large positive number
        Arguments.of(123_456_789));
    }

    @Test
    @DisplayName("Default min value should be Integer.MIN_VALUE")
    void defaultMinIsIntegerMinValue() {
        // given – formatInfo is created in @BeforeEach
        // when – we query the min value
        int actualMin = formatInfo.getMin();
        // then – it must be the sentinel value
        assertEquals(Integer.MIN_VALUE, actualMin, "The default min should be Integer.MIN_VALUE");
    }

    @Test
    @DisplayName("setMin updates the min field correctly")
    void setMinUpdatesMin() {
        // given
        int newMin = 42;
        // when
        formatInfo.setMin(newMin);
        // then
        assertEquals(newMin, formatInfo.getMin(), "setMin should update the internal min value");
    }

    @Test
    @DisplayName("setMin works with zero")
    void setMinZero() {
        // given
        int newMin = 0;
        // when
        formatInfo.setMin(newMin);
        // then
        assertEquals(newMin, formatInfo.getMin(), "setMin should correctly handle zero");
    }

    @Test
    @DisplayName("setMin works with negative values")
    void setMinNegative() {
        // given
        int newMin = -123;
        // when
        formatInfo.setMin(newMin);
        // then
        assertEquals(newMin, formatInfo.getMin(), "setMin should correctly handle negative numbers");
    }

    @Test
    @DisplayName("setMin works with Integer.MAX_VALUE")
    void setMinMaxInt() {
        // given
        int newMin = Integer.MAX_VALUE;
        // when
        formatInfo.setMin(newMin);
        // then
        assertEquals(newMin, formatInfo.getMin(), "setMin should correctly handle Integer.MAX_VALUE");
    }

    @Test
    @DisplayName("setMin does not affect max value")
    void setMinDoesNotChangeMax() {
        // given – initialise max to a known value using the (int min, int max) ctor
        int initialMax = 50;
        formatInfo = new FormatInfo(Integer.MIN_VALUE, initialMax);
        assertEquals(initialMax, formatInfo.getMax(), "Pre‑condition: max must be set to the expected value");
        // when
        formatInfo.setMin(10);
        // then – max must stay unchanged
        assertEquals(initialMax, formatInfo.getMax(), "Changing min should not affect the max field");
        assertEquals(10, formatInfo.getMin(), "Min should be updated to the new value");
    }

    @ParameterizedTest(name = "{index} ⇒ setMin({0}) → getMin()={0}")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("setMin updates the min field for typical values")
    void setMinBasicFunctionality(int input) {
        // when
        formatInfo.setMin(input);
        // then
        assertEquals(input, formatInfo.getMin(), "setMin should store the exact value supplied");
    }

    @Test
    @DisplayName("Multiple calls to setMin update the stored value each time")
    void setMinMultipleCallsUpdateState() {
        // first call
        formatInfo.setMin(0);
        assertEquals(0, formatInfo.getMin(), "First setMin(0) should be reflected");
        // second call – change the value
        formatInfo.setMin(5);
        assertEquals(5, formatInfo.getMin(), "Subsequent setMin(5) should overwrite previous value");
    }

    @ParameterizedTest(name = "{index} ⇒ setMin({0}) → getMin()={0}")
    @MethodSource("edgeValuesProvider")
    @DisplayName("setMin handles values close to integer limits")
    void setMinEdgeValues(int input) {
        // when
        formatInfo.setMin(input);
        // then
        assertEquals(input, formatInfo.getMin(), "setMin should correctly store edge‑case values");
    }

    @Test
    @DisplayName("setMin does not affect left‑pad flag")
    void setMinDoesNotChangeLeftPadFlag() {
        // given – enable left‑pad
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "Pre‑condition: left‑pad must be true");
        // when
        formatInfo.setMin(20);
        // then – flag stays true
        assertTrue(formatInfo.isLeftPad(), "Calling setMin must not toggle the left‑pad flag");
    }

    @Test
    @DisplayName("setMin does not affect left‑truncate flag")
    void setMinDoesNotChangeLeftTruncateFlag() {
        // given – enable left‑truncate
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "Pre‑condition: left‑truncate must be true");
        // when
        formatInfo.setMin(-15);
        // then – flag stays true
        assertTrue(formatInfo.isLeftTruncate(), "Calling setMin must not toggle the left‑truncate flag");
    }
}