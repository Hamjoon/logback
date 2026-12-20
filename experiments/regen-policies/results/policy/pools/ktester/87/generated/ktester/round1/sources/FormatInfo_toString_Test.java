package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FormatInfo_toString_Test {

    /**
     * Instance used by the tests that need a fresh object for each test case.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test contamination.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in large test suites.
        formatInfo = null;
    }

    /**
     * Data for the first group – representation tests.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> representationCases() {
        return Stream.of(// Default constructor values.
        org.junit.jupiter.params.provider.Arguments.of("Default constructor values: min = Integer.MIN_VALUE, max = Integer.MAX_VALUE, leftPad = true, leftTruncate = true.", (Consumer<FormatInfo>) fi -> {
        }, // No mutation – keep defaults.
        "FormatInfo(-2147483648, 2147483647, true, true)"), // After setting all fields via setters.
        org.junit.jupiter.params.provider.Arguments.of("After setting min=5, max=10, leftPad=false, leftTruncate=false via setters.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(5);
            fi.setMax(10);
            fi.setLeftPad(false);
            fi.setLeftTruncate(false);
        }, "FormatInfo(5, 10, false, false)"), // Mixed sign values.
        org.junit.jupiter.params.provider.Arguments.of("Mixed sign values: min=-3, max=-1, leftPad=true, leftTruncate=false.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(-3);
            fi.setMax(-1);
            fi.setLeftPad(true);
            fi.setLeftTruncate(false);
        }, "FormatInfo(-3, -1, true, false)"), // Edge case where min > max.
        org.junit.jupiter.params.provider.Arguments.of("Edge case where min > max (Int.MAX_VALUE, Int.MIN_VALUE) and both boolean flags are true.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(Integer.MAX_VALUE);
            fi.setMax(Integer.MIN_VALUE);
            fi.setLeftPad(true);
            fi.setLeftTruncate(true);
        }, "FormatInfo(2147483647, -2147483648, true, true)"), // Re‑apply default boolean settings after having changed them earlier.
        org.junit.jupiter.params.provider.Arguments.of("Re‑apply default boolean settings after having changed them earlier (setLeftPad(true), setLeftTruncate(true)).", (Consumer<FormatInfo>) fi -> {
            fi.setLeftPad(true);
            fi.setLeftTruncate(true);
        }, // Explicitly set them to true to emphasize the reset.
        "FormatInfo(-2147483648, 2147483647, true, true)"));
    }

    /**
     * Data for the second group – additional scenario tests.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> additionalScenarioCases() {
        return Stream.of(// Only `min` is set to 0.
        org.junit.jupiter.params.provider.Arguments.of("Only `min` is set to 0 via setter; all other fields remain at their defaults.", (Consumer<FormatInfo>) fi -> fi.setMin(0), "FormatInfo(0, 2147483647, true, true)"), // Only `max` is set to 0.
        org.junit.jupiter.params.provider.Arguments.of("Only `max` is set to 0 via setter; all other fields remain at their defaults.", (Consumer<FormatInfo>) fi -> fi.setMax(0), "FormatInfo(-2147483648, 0, true, true)"), // `leftPad` false, `leftTruncate` default true.
        org.junit.jupiter.params.provider.Arguments.of("`leftPad` is set to false while `leftTruncate` stays true (default); numeric bounds are default.", (Consumer<FormatInfo>) fi -> fi.setLeftPad(false), "FormatInfo(-2147483648, 2147483647, false, true)"), // `leftTruncate` false, `leftPad` default true.
        org.junit.jupiter.params.provider.Arguments.of("`leftTruncate` is set to false while `leftPad` stays true (default); numeric bounds are default.", (Consumer<FormatInfo>) fi -> fi.setLeftTruncate(false), "FormatInfo(-2147483648, 2147483647, true, false)"), // Both `min` and `max` set to Integer.MAX_VALUE.
        org.junit.jupiter.params.provider.Arguments.of("Both `min` and `max` are set to `Integer.MAX_VALUE`; boolean flags remain default.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(Integer.MAX_VALUE);
            fi.setMax(Integer.MAX_VALUE);
        }, "FormatInfo(2147483647, 2147483647, true, true)"), // Both `min` and `max` set to Integer.MIN_VALUE.
        org.junit.jupiter.params.provider.Arguments.of("Both `min` and `max` are set to `Integer.MIN_VALUE`; boolean flags remain default.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(Integer.MIN_VALUE);
            fi.setMax(Integer.MIN_VALUE);
        }, "FormatInfo(-2147483648, -2147483648, true, true)"), // Mixed numeric range with leftPad false.
        org.junit.jupiter.params.provider.Arguments.of("Mixed numeric range with `min=-10`, `max=10`; `leftPad` false, `leftTruncate` true.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(-10);
            fi.setMax(10);
            fi.setLeftPad(false);
        }, "FormatInfo(-10, 10, false, true)"), // `min` set to 5, default max, leftPad false.
        org.junit.jupiter.params.provider.Arguments.of("`min` set to 5, `max` left at default max value; `leftPad` false, `leftTruncate` true.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(5);
            fi.setLeftPad(false);
        }, "FormatInfo(5, 2147483647, false, true)"), // `min`=5, `max`=10, leftTruncate false.
        org.junit.jupiter.params.provider.Arguments.of("`min`=5, `max`=10, `leftPad` true (default), `leftTruncate` false.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(5);
            fi.setMax(10);
            fi.setLeftTruncate(false);
        }, "FormatInfo(5, 10, true, false)"), // Both min and max -5, both flags false.
        org.junit.jupiter.params.provider.Arguments.of("Both `min` and `max` set to the same negative value; both boolean flags set to false.", (Consumer<FormatInfo>) fi -> {
            fi.setMin(-5);
            fi.setMax(-5);
            fi.setLeftPad(false);
            fi.setLeftTruncate(false);
        }, "FormatInfo(-5, -5, false, false)"));
    }

    @Test
    void toString_defaultConstructor_returnsExpectedString() {
        // given – formatInfo is created by @BeforeEach using the default ctor
        String expected = "FormatInfo(" + Integer.MIN_VALUE + ", " + Integer.MAX_VALUE + ", true, true)";
        // when
        String actual = formatInfo.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_minMaxConstructor_returnsExpectedString() {
        // given
        FormatInfo fi = new FormatInfo(3, 7);
        String expected = "FormatInfo(3, 7, true, true)";
        // when
        String actual = fi.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_fullConstructor_returnsExpectedString() {
        // given
        FormatInfo fi = new FormatInfo(5, 10, false, false);
        String expected = "FormatInfo(5, 10, false, false)";
        // when
        String actual = fi.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_afterUsingSetters_returnsUpdatedString() {
        // given – start from default instance
        formatInfo.setMin(12);
        formatInfo.setMax(20);
        formatInfo.setLeftPad(false);
        formatInfo.setLeftTruncate(false);
        String expected = "FormatInfo(12, 20, false, false)";
        // when
        String actual = formatInfo.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_mixedValues_returnsExpectedString() {
        // given
        FormatInfo fi = new FormatInfo(-1, 0, true, false);
        String expected = "FormatInfo(-1, 0, true, false)";
        // when
        String actual = fi.toString();
        // then
        assertEquals(expected, actual);
    }

    /**
     * Tests covering the main representation scenarios described in the
     * "FormatInfo.toString() representation" group.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("representationCases")
    @DisplayName("FormatInfo.toString() representation")
    void toString_representationGroup(String description, Consumer<FormatInfo> configurator, String expected) {
        // Apply the specific configuration for this case.
        configurator.accept(formatInfo);
        // Verify that toString reflects the internal state.
        assertEquals(expected, formatInfo.toString(), description);
    }

    /**
     * Tests covering the additional scenarios described in the
     * "FormatInfo.toString() additional scenarios" group.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalScenarioCases")
    @DisplayName("FormatInfo.toString() additional scenarios")
    void toString_additionalScenariosGroup(String description, Consumer<FormatInfo> configurator, String expected) {
        configurator.accept(formatInfo);
        assertEquals(expected, formatInfo.toString(), description);
    }
}
