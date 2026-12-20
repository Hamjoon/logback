package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setMax_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        formatInfo = null;
    }

    private static Stream<Arguments> provideNormalValues() {
        return Stream.of(// typical positive
        Arguments.of(10), // zero boundary
        Arguments.of(0), // negative value
        Arguments.of(-5));
    }

    private static Stream<Arguments> provideEdgeIntegers() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("setMax should update the max field")
    void setMax_updatesMax() {
        // given
        int newMax = 42;
        // when
        formatInfo.setMax(newMax);
        // then
        assertEquals(newMax, formatInfo.getMax(), "The max value should be updated to the value passed to setMax()");
    }

    @Test
    @DisplayName("setMax should overwrite previous max value")
    void setMax_overwritesPreviousValue() {
        // given
        formatInfo.setMax(10);
        assertEquals(10, formatInfo.getMax(), "Pre‑condition check: max should be 10");
        // when
        formatInfo.setMax(99);
        // then
        assertEquals(99, formatInfo.getMax(), "Calling setMax again should replace the previous max value");
    }

    @Test
    @DisplayName("setMax does not affect min value")
    void setMax_doesNotAffectMin() {
        // given
        int initialMin = 5;
        formatInfo.setMin(initialMin);
        assertEquals(initialMin, formatInfo.getMin(), "Pre‑condition check: min should be set");
        // when
        formatInfo.setMax(123);
        // then
        assertEquals(initialMin, formatInfo.getMin(), "Changing max should not modify the min value");
    }

    @Test
    @DisplayName("setMax with Integer.MAX_VALUE restores default behaviour")
    void setMax_withMaxIntValue() {
        // given
        formatInfo.setMax(100);
        assertNotEquals(Integer.MAX_VALUE, formatInfo.getMax(), "Pre‑condition check: max should not be Integer.MAX_VALUE");
        // when
        formatInfo.setMax(Integer.MAX_VALUE);
        // then
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax(), "Setting max to Integer.MAX_VALUE should store that exact value");
    }

    @ParameterizedTest(name = "[{index}] max={0}")
    @MethodSource("provideNormalValues")
    @DisplayName("setMax with normal values (positive, zero, negative)")
    void testSetMax_NormalValues(int maxValue) {
        // when
        formatInfo.setMax(maxValue);
        // then
        assertEquals(maxValue, formatInfo.getMax(), "getMax() should return the value that was set");
    }

    @ParameterizedTest(name = "[{index}] max={0}")
    @MethodSource("provideEdgeIntegers")
    @DisplayName("setMax with edge integer values (MAX_VALUE, MIN_VALUE)")
    void testSetMax_EdgeIntegers(int maxValue) {
        // when
        formatInfo.setMax(maxValue);
        // then
        assertEquals(maxValue, formatInfo.getMax(), "getMax() should correctly store extreme integer values");
    }

    @Test
    @DisplayName("setMax called twice should keep the last supplied value")
    void testSetMax_MultipleInvocations() {
        // first call
        formatInfo.setMax(100);
        assertEquals(100, formatInfo.getMax(), "After first call, max should be 100");
        // second call
        formatInfo.setMax(50);
        assertEquals(50, formatInfo.getMax(), "After second call, max should be overwritten to 50");
    }

    @Test
    @DisplayName("setMax must not modify min, leftPad, or leftTruncate")
    void testSetMax_NoSideEffects() {
        // capture default values before invoking setMax
        int defaultMin = formatInfo.getMin();
        boolean defaultLeftPad = formatInfo.isLeftPad();
        boolean defaultLeftTruncate = formatInfo.isLeftTruncate();
        // act
        formatInfo.setMax(25);
        // assert that the other fields remain unchanged
        assertEquals(defaultMin, formatInfo.getMin(), "setMax should not change the min value");
        assertEquals(defaultLeftPad, formatInfo.isLeftPad(), "setMax should not change the leftPad flag");
        assertEquals(defaultLeftTruncate, formatInfo.isLeftTruncate(), "setMax should not change the leftTruncate flag");
    }

    @Test
    @DisplayName("Two FormatInfo objects with same max are equal and have same hashCode")
    void testEqualsAndHashCode_SameMax() {
        // given
        FormatInfo a = new FormatInfo();
        FormatInfo b = new FormatInfo();
        a.setMax(42);
        b.setMax(42);
        // then
        assertEquals(a, b, "Objects with identical max (and default other fields) should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hashCode values");
    }

    @Test
    @DisplayName("FormatInfo with custom max is not equal to default instance")
    void testEqualsAndHashCode_DifferentMax() {
        // given
        // max = Integer.MAX_VALUE by default
        FormatInfo defaultInfo = new FormatInfo();
        FormatInfo customInfo = new FormatInfo();
        customInfo.setMax(99);
        // then
        assertNotEquals(defaultInfo, customInfo, "Instance with max=99 should not be equal to default instance");
        // hashCode may differ; we only assert inequality of objects
    }
}