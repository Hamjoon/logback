package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setLeftTruncate_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Start from the default state for every test.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        formatInfo = null;
    }

    private static Stream<Arguments> setLeftTruncateProvider() {
        return Stream.of(arguments(true, true, "setLeftTruncate(true) keeps true"), arguments(false, false, "setLeftTruncate(false) changes to false"));
    }

    private static Stream<Arguments> setLeftTruncateExtendedProvider() {
        return Stream.of(// 1. After a previous call to setLeftTruncate(false), calling true should set it back to true.
        arguments(// first call value
        false, // second call value
        true, // no pre‑setup
        null, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            assertTrue(test.formatInfo.isLeftTruncate(), "leftTruncate should be true after toggling from false to true");
        }, "Toggle from false to true"), // 2. Calling setLeftTruncate(false) twice – flag stays false, other flags unchanged.
        arguments(false, false, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            test.formatInfo.setLeftPad(false);
            test.formatInfo.setMin(3);
            test.formatInfo.setMax(8);
        }, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            FormatInfo fi = test.formatInfo;
            assertFalse(fi.isLeftTruncate(), "leftTruncate must remain false after second call");
            assertFalse(fi.isLeftPad(), "leftPad must stay unchanged (false)");
            assertEquals(3, fi.getMin(), "min must stay unchanged");
            assertEquals(8, fi.getMax(), "max must stay unchanged");
        }, "Repeated false calls keep state unchanged"), // 3. leftPad true before invoking setLeftTruncate(false) – leftPad stays true.
        arguments(true, false, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            test.formatInfo.setLeftPad(true);
        }, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            FormatInfo fi = test.formatInfo;
            assertFalse(fi.isLeftTruncate(), "leftTruncate should be false after setLeftTruncate(false)");
            assertTrue(fi.isLeftPad(), "leftPad must remain true");
        }, "leftPad true remains true after setLeftTruncate(false)"), // 4. After configuring min=5 and max=10, calling setLeftTruncate(true) leaves min/max unchanged.
        arguments(false, true, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            test.formatInfo.setMin(5);
            test.formatInfo.setMax(10);
        }, (Consumer<FormatInfo_setLeftTruncate_Test>) test -> {
            FormatInfo fi = test.formatInfo;
            assertTrue(fi.isLeftTruncate(), "leftTruncate should be true after final call");
            assertEquals(5, fi.getMin(), "min must remain 5");
            assertEquals(10, fi.getMax(), "max must remain 10");
        }, "min/max unchanged after setLeftTruncate(true)"));
    }

    @Test
    @DisplayName("Default leftTruncate value should be true")
    void defaultLeftTruncateIsTrue() {
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true by default");
    }

    @Test
    @DisplayName("setLeftTruncate(false) updates the leftTruncate flag")
    void setLeftTruncateToFalse() {
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should be false after calling setLeftTruncate(false)");
    }

    @Test
    @DisplayName("setLeftTruncate(true) updates the leftTruncate flag")
    void setLeftTruncateToTrue() {
        // Ensure we start from a false state to verify the toggle.
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "pre‑condition failed: flag should be false");
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true after calling setLeftTruncate(true)");
    }

    @Test
    @DisplayName("setLeftTruncate does not affect other properties")
    void setLeftTruncateDoesNotAffectOtherFields() {
        FormatInfo custom = new FormatInfo(5, 10, true, true);
        assertTrue(custom.isLeftTruncate(), "pre‑condition: leftTruncate should start as true");
        assertTrue(custom.isLeftPad(), "pre‑condition: leftPad should start as true");
        assertEquals(5, custom.getMin(), "pre‑condition: min should start as 5");
        assertEquals(10, custom.getMax(), "pre‑condition: max should start as 10");
        custom.setLeftTruncate(false);
        assertFalse(custom.isLeftTruncate(), "leftTruncate should be false after setting it");
        assertTrue(custom.isLeftPad(), "leftPad must remain unchanged");
        assertEquals(5, custom.getMin(), "min must remain unchanged");
        assertEquals(10, custom.getMax(), "max must remain unchanged");
    }

    /**
     * Simple cases for {@code setLeftTruncate} – default value,
     * setting true, setting false and ensuring leftPad is untouched.
     */
    @ParameterizedTest(name = "{index} ⇒ setLeftTruncate({0}) → expect leftTruncate={1}")
    @MethodSource("setLeftTruncateProvider")
    void setLeftTruncate_basicCases(boolean newValue, boolean expectedLeftTruncate, String description) {
        // Set leftPad to a known value to ensure it is untouched.
        formatInfo.setLeftPad(true);
        formatInfo.setLeftTruncate(newValue);
        assertEquals(expectedLeftTruncate, formatInfo.isLeftTruncate(), "Unexpected leftTruncate after setLeftTruncate(" + newValue + ") – " + description);
        assertTrue(formatInfo.isLeftPad(), "leftPad must remain unchanged after setLeftTruncate");
    }

    /**
     * Extended scenarios that involve previous state changes,
     * repeated calls and interaction with other properties.
     */
//     @ParameterizedTest(name = "{index} ⇒ {2}")
//     @MethodSource("setLeftTruncateExtendedProvider")
//     void setLeftTruncate_extendedScenarios(boolean firstCallValue, Boolean secondCallValue, Runnable preSetup, Runnable postAssertions, String description) {
//         // given – optional pre‑setup (e.g., set leftPad, min, max)
//         if (preSetup != null) {
//             preSetup.accept(this);
//         }
//         // first call
//         if (firstCallValue) {
//             formatInfo.setLeftTruncate(true);
//         } else {
//             formatInfo.setLeftTruncate(false);
//         }
//         // second call – may be null (meaning we only performed the first call)
//         if (secondCallValue != null) {
//             formatInfo.setLeftTruncate(secondCallValue);
//         }
//         // then – execute the assertions supplied by the test data
//         if (postAssertions != null) {
//             postAssertions.accept(this);
//         }
//     }
}