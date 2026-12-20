package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.YELLOW_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

class BoldYellowCompositeConverter_getForegroundColorCode_Test {

    private BoldYellowCompositeConverter<Object> converter;

    /**
     * Simple user‑defined class used in one of the parameterized test cases.
     */
    private static class CustomEvent {
        // No fields or methods – the converter does not inspect this class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new BoldYellowCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release instance reference.
        converter = null;
    }

    /**
     * Supplies the different event instances described in the JSON test cases.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(Arguments.of("event is null", null), Arguments.of("event is a non‑null String", "sample string"), Arguments.of("event is an arbitrary Object", new Object()), Arguments.of("event is an Integer", 123), Arguments.of("event is an int array", new int[] { 1, 2, 3 }), Arguments.of("event is a List", Arrays.asList("a", "b")), Arguments.of("event is a user‑defined CustomEvent", new CustomEvent()), Arguments.of("event is a Boolean", Boolean.TRUE));
    }

    @Test
    void getForegroundColorCode_returnsBoldYellowEscapeCode() {
        // GIVEN
        // the event is not used by the method
        Object dummyEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        assertEquals(BOLD + YELLOW_FG, result, "The foreground color code should be the concatenation of BOLD and YELLOW_FG ANSI constants.");
    }

    /**
     * Parameterized test that supplies a variety of event objects.
     * The method must ignore the actual value and always return the same ANSI code.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_variousInputs_alwaysReturnsBoldYellow(String description, Object event) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(BOLD + YELLOW_FG, result, () -> "Failed for case: " + description);
    }

    /**
     * Verifies that calling {@code getForegroundColorCode} twice in a row
     * yields the same result each time (method is pure and stateless).
     */
    @Test
    void getForegroundColorCode_repeatability_returnsSameCodeTwice() {
        // GIVEN
        Object anyEvent = "any";
        // WHEN
        String firstCall = converter.getForegroundColorCode(anyEvent);
        String secondCall = converter.getForegroundColorCode(anyEvent);
        // THEN
        assertEquals(BOLD + YELLOW_FG, firstCall, "First invocation should return the bold‑yellow ANSI code.");
        assertEquals(firstCall, secondCall, "Second invocation should return the same code as the first one.");
    }
}
