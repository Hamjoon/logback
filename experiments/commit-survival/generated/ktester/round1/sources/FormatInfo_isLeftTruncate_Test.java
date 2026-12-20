package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FormatInfo_isLeftTruncate_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required).
        formatInfo = null;
    }

//     private static Stream<Arguments> provideDefaultAndSetterScenarios() {
//         return Stream.of(Arguments.of("Default leftTruncate should be true", (Runnable) (() -> {
//         }), true), Arguments.of("After setLeftTruncate(false) → false", (Runnable) (() -> formatInfo.setLeftTruncate(false)), false), Arguments.of("Set false then true → true", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(true);
//         }), true), Arguments.of("Changing min/max/leftPad does not affect leftTruncate (still true)", (Runnable) (() -> {
//             formatInfo.setMin(3);
//             formatInfo.setMax(8);
//             formatInfo.setLeftPad(true);
//         }), true));
//     }

//     private static Stream<Arguments> provideMultipleStateChangeScenarios() {
//         return Stream.of(Arguments.of("Three consecutive setLeftTruncate(false) → false", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(false);
//         }), false), Arguments.of("Three consecutive setLeftTruncate(true) → true", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(true);
//             formatInfo.setLeftTruncate(true);
//             formatInfo.setLeftTruncate(true);
//         }), true), Arguments.of("Toggle sequence false → true → false → true → true", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(true);
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(true);
//         }), true));
//     }

//     private static Stream<Arguments> provideLeftPadInteractionScenarios() {
//         return Stream.of(Arguments.of("setLeftTruncate(false) then setLeftPad(true) → leftTruncate stays false", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftPad(true);
//         }), false), Arguments.of("setLeftTruncate(true) then setLeftPad(false) → leftTruncate stays true", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(true);
//             formatInfo.setLeftPad(false);
//         }), true));
//     }

    private static Stream<Arguments> provideValueOfScenarios() {
        return Stream.of(Arguments.of("Pattern without '-' defaults leftTruncate true", "5", true), Arguments.of("Pattern with only max defaults leftTruncate true", ".7", true), Arguments.of("Pattern with min and max defaults leftTruncate true", "5.7", true), Arguments.of("Pattern with leading '-' sets leftTruncate false", "-5.7", false), Arguments.of("Pattern with leading '-' and only max sets leftTruncate false", "-.7", false));
    }

//     private static Stream<Arguments> provideResetScenarios() {
//         return Stream.of(Arguments.of("set false then true → true", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(false);
//             formatInfo.setLeftTruncate(true);
//         }), true), Arguments.of("set true (no‑op) then false → false", (Runnable) (() -> {
//             formatInfo.setLeftTruncate(true);
//             formatInfo.setLeftTruncate(false);
//         }), false));
//     }

    @Test
    @DisplayName("Default constructor should set leftTruncate to true")
    void defaultConstructor_leftTruncateIsTrue() {
        // given – formatInfo is created in @BeforeEach using the no‑arg constructor
        // when
        boolean result = formatInfo.isLeftTruncate();
        // then
        assertTrue(result, "leftTruncate should be true by default");
    }

    @Test
    @DisplayName("Three‑arg constructor should honour supplied leftTruncate value")
    void threeArgConstructor_respectsLeftTruncateParameter() {
        // given
        int min = 5;
        int max = 10;
        boolean leftPad = false;
        boolean leftTruncate = false;
        FormatInfo customInfo = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        boolean result = customInfo.isLeftTruncate();
        // then
        assertFalse(result, "leftTruncate should reflect the value passed to the constructor");
    }

    @Test
    @DisplayName("Setter should change leftTruncate value")
    void setLeftTruncate_changesValue() {
        // given – default is true
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default must be true");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "setter should update leftTruncate to false");
        // when – set back to true
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "setter should update leftTruncate back to true");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideDefaultAndSetterScenarios")
    void defaultAndSetterScenarios(String description, Runnable setup, boolean expected) {
        setup.run();
        assertEquals(expected, formatInfo.isLeftTruncate(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMultipleStateChangeScenarios")
    void multipleStateChangeScenarios(String description, Runnable actions, boolean expected) {
        actions.run();
        assertEquals(expected, formatInfo.isLeftTruncate(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideLeftPadInteractionScenarios")
    void leftPadInteractionScenarios(String description, Runnable actions, boolean expected) {
        actions.run();
        assertEquals(expected, formatInfo.isLeftTruncate(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValueOfScenarios")
    void valueOfScenarios(String description, String pattern, boolean expected) {
        FormatInfo parsed = FormatInfo.valueOf(pattern);
        assertEquals(expected, parsed.isLeftTruncate(), () -> description + " (pattern: \"" + pattern + "\")");
    }

    @Test
    @DisplayName("Parse \"10.5\" then override leftTruncate to false")
    void valueOf_thenOverrideLeftTruncate() {
        FormatInfo fi = FormatInfo.valueOf("10.5");
        assertTrue(fi.isLeftTruncate(), "Parsed format should initially have leftTruncate = true");
        fi.setLeftTruncate(false);
        assertFalse(fi.isLeftTruncate(), "After overriding, leftTruncate must be false");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideResetScenarios")
    void resetScenarios(String description, Runnable actions, boolean expected) {
        actions.run();
        assertEquals(expected, formatInfo.isLeftTruncate(), description);
    }
}