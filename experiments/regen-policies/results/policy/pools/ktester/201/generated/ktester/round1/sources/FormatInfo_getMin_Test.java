package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class FormatInfo_getMin_Test {

    /**
     * Instance created before each test (default constructor).
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance with the default constructor.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary).
        formatInfo = null;
    }

    /**
     * Provides a stream of arguments for the {@code setMin} parameterized test.
     * Each argument consists of:
     * <ul>
     *   <li>the value to pass to {@code setMin}</li>
     *   <li>the expected result of {@code getMin}</li>
     *   <li>a description for readability in test reports</li>
     * </ul>
     */
    private static Stream<Arguments> provideSetMinValues() {
        return Stream.of(Arguments.of(0, 0, "Set min to zero"), Arguments.of(12345, 12345, "Set min to a positive value"), Arguments.of(-999, -999, "Set min to a negative value (other than Integer.MIN_VALUE)"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Set min to Integer.MAX_VALUE"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Set min back to Integer.MIN_VALUE explicitly"));
    }

    @Test
    @DisplayName("Default constructor should set min to Integer.MIN_VALUE")
    void defaultConstructor_minIsIntegerMinValue() {
        assertEquals(Integer.MIN_VALUE, formatInfo.getMin(), "Default constructor must initialise min to Integer.MIN_VALUE");
    }

    @Test
    @DisplayName("Constructor with min and max should return the supplied min")
    void ctorMinMax_minIsSuppliedValue() {
        FormatInfo fi = new FormatInfo(5, 10);
        assertEquals(5, fi.getMin(), "Constructor (min, max) should store the provided min value");
    }

    @Test
    @DisplayName("Full constructor should return the supplied min")
    void fullConstructor_minIsSuppliedValue() {
        FormatInfo fi = new FormatInfo(-3, 7, true, false);
        assertEquals(-3, fi.getMin(), "Full constructor should store the provided min value");
    }

    @Test
    @DisplayName("setMin should update the value returned by getMin")
    void setMin_updatesMinValue() {
        formatInfo.setMin(42);
        assertEquals(42, formatInfo.getMin(), "After calling setMin, getMin must reflect the new value");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideSetMinValues")
    @DisplayName("setMin should correctly store various integer values")
    void setMin_variousValues(int inputMin, int expectedMin, String description) {
        // Act
        formatInfo.setMin(inputMin);
        int actual = formatInfo.getMin();
        // Assert
        assertEquals(expectedMin, actual, () -> String.format("After setMin(%d), getMin() should return %d (%s)", inputMin, expectedMin, description));
    }

    /**
     * Test the scenario where {@code setMin} is called multiple times.
     * The last call should win.
     */
    @Test
    @DisplayName("Repeated setMin calls should retain the last supplied value")
    void repeatedSetMin_callsLastValueWins() {
        // First call
        formatInfo.setMin(10);
        assertEquals(10, formatInfo.getMin(), "After first setMin(10), getMin() should return 10");
        // Second call – this should overwrite the previous value
        formatInfo.setMin(20);
        assertEquals(20, formatInfo.getMin(), "After second setMin(20), getMin() should return 20 (the last value)");
    }
}
