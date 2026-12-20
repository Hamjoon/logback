package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class FormatInfo_getMax_Test {

    /**
     * Instance created with the no‑arg constructor (max defaults to {@code Integer.MAX_VALUE}).
     */
    private FormatInfo defaultInfo;

    /**
     * Instance created with the two‑arg constructor (explicit max).
     */
    private FormatInfo twoArgInfo;

    /**
     * Instance created with the four‑arg constructor (explicit max).
     */
    private FormatInfo fullInfo;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: fresh instances for each test case.
        // max = Integer.MAX_VALUE
        defaultInfo = new FormatInfo();
        // max = 10
        twoArgInfo = new FormatInfo(5, 10);
        // max = 7
        fullInfo = new FormatInfo(3, 7, true, false);
    }

    /**
     * Provides a stream of arguments: each entry contains a description,
     * a value to set via {@code setMax} (or {@code null} to skip the call),
     * and the expected result of {@code getMax()}.
     */
    private static Stream<Arguments> maxProvider() {
        return Stream.of(// description, value to set (null = no setMax call), expected max
        Arguments.of("default value after construction", null, Integer.MAX_VALUE), Arguments.of("setMax(0) should return 0", 0, 0), Arguments.of("setMax(123) should return 123", 123, 123), Arguments.of("setMax(-5) should return -5 (negative values accepted)", -5, -5), Arguments.of("setMax(Integer.MAX_VALUE) should return Integer.MAX_VALUE", Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("setMax(Integer.MIN_VALUE) should return Integer.MIN_VALUE", Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void getMax_ShouldReturnIntegerMaxValue_WhenUsingNoArgConstructor() {
        // WHEN
        int actualMax = defaultInfo.getMax();
        // THEN
        assertEquals(Integer.MAX_VALUE, actualMax, "Default constructor should initialise max to Integer.MAX_VALUE");
    }

    @Test
    void getMax_ShouldReturnProvidedMax_WhenUsingTwoArgConstructor() {
        // WHEN
        int actualMax = twoArgInfo.getMax();
        // THEN
        assertEquals(10, actualMax, "Two‑arg constructor should initialise max to the supplied value");
    }

    @Test
    void getMax_ShouldReturnProvidedMax_WhenUsingFullConstructor() {
        // WHEN
        int actualMax = fullInfo.getMax();
        // THEN
        assertEquals(7, actualMax, "Full constructor should initialise max to the supplied value");
    }

    @Test
    void getMax_ShouldReflectUpdatedValue_AfterCallingSetMax() {
        // GIVEN
        int newMax = 42;
        defaultInfo.setMax(newMax);
        // WHEN
        int actualMax = defaultInfo.getMax();
        // THEN
        assertEquals(newMax, actualMax, "setMax should update the internal max value returned by getMax");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maxProvider")
    void getMax_VariousSetMaxScenarios(String description, Integer valueToSet, int expected) {
        // GIVEN: a fresh FormatInfo instance
        FormatInfo info = new FormatInfo();
        // Apply setMax only when a concrete value is supplied
        if (valueToSet != null) {
            info.setMax(valueToSet);
        }
        // WHEN
        int actual = info.getMax();
        // THEN
        assertEquals(expected, actual, () -> String.format("Scenario '%s' failed: expected %d but got %d", description, expected, actual));
    }

    @Test
    void getMax_ShouldThrowNullPointerException_WhenReferenceIsNull() {
        // GIVEN
        FormatInfo nullInfo = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> {
            // The call is deliberately on a null reference to trigger NPE
            nullInfo.getMax();
        }, "Calling getMax() on a null FormatInfo reference should throw NullPointerException");
    }
}
