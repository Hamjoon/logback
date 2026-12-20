package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.CYAN_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;
import java.util.stream.Stream;

class BoldCyanCompositeConverter_getForegroundColorCode_Test {

    /**
     * Instance under test.
     */
    private BoldCyanCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter before each test.
        converter = new BoldCyanCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear.
        converter = null;
    }

    /**
     * Supplies a stream of arguments representing the different test scenarios
     * described in the JSON test cases.
     *
     * @return a stream of {@link Arguments}
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// Case: null event
        Arguments.of(null, "When the event argument is null, the method should still return the constant bold‑cyan ANSI escape sequence."), // Case: regular String object
        Arguments.of("anyString", "When a regular object (String) is passed, the method must ignore the value and return the bold‑cyan code."), // Case: complex object (java.util.Date)
        Arguments.of(new Date(), "When a complex object (e.g., java.util.Date) is supplied, the method still returns the same constant sequence."));
    }

    @Test
    void getForegroundColorCode_returnsBoldCyan() {
        // GIVEN
        // The event argument is irrelevant for this implementation; we can pass null.
        Object event = null;
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(BOLD + CYAN_FG, result, "The foreground color code should be the concatenation of BOLD and CYAN_FG constants.");
    }

    /**
     * Parameterized test that supplies different kinds of event objects.
     * The expected ANSI escape sequence must be the same for all cases.
     *
     * @param event the event object passed to {@code getForegroundColorCode}
     * @param description a short description of the test case (used for assertion messages)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBoldCyan_forVariousEvents(Object event, String description) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(BOLD + CYAN_FG, result, () -> "Failed for case: " + description + ". Expected the constant bold‑cyan ANSI code.");
    }
}
