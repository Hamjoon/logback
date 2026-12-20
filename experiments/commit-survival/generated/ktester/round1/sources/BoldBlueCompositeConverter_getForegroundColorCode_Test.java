package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;

class BoldBlueCompositeConverter_getForegroundColorCode_Test {

    private BoldBlueCompositeConverter<Object> converter;

    /**
     * Simple user‑defined event class used in one of the test scenarios.
     */
    private static class CustomEvent {

        private final String name;

        CustomEvent(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomEvent{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new BoldBlueCompositeConverter<>();
    }

    /**
     * Supplies a stream of arguments covering all test cases described in the JSON.
     *
     * @return stream of {@link Arguments}
     */
    private static Stream<Arguments> provideEventValues() {
        // "\u001b[1;34m"
        String boldBlue = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        return Stream.of(// Group: BoldBlueCompositeConverter#getForegroundColorCode
        // non‑null String
        Arguments.of("sample event", boldBlue), // null event
        Arguments.of(null, boldBlue), // arbitrary Object
        Arguments.of(new Object(), boldBlue), // Group: unnamed (additional edge cases)
        // Integer (autoboxed)
        Arguments.of(123, boldBlue), // Boolean
        Arguments.of(true, boldBlue), // primitive array
        Arguments.of(new int[] { 1, 2, 3 }, boldBlue), // empty collection
        Arguments.of(Collections.emptyList(), boldBlue), // user‑defined object
        Arguments.of(new CustomEvent("test"), boldBlue));
    }

    @Test
    void getForegroundColorCode_returnsBoldBlueEscapeCode() {
        // Given
        // event is not used by the implementation
        Object dummyEvent = new Object();
        // When
        String colorCode = converter.getForegroundColorCode(dummyEvent);
        // Then
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals(expected, colorCode, "The foreground color code should be bold blue");
    }

    /**
     * Parameterized test that verifies the converter returns the same bold‑blue
     * ANSI code for every possible event value.
     *
     * @param event    the event object passed to the method (may be null)
     * @param expected the expected ANSI escape sequence
     */
    @ParameterizedTest(name = "[{index}] event={0}")
    @MethodSource("provideEventValues")
    void getForegroundColorCode_returnsBoldBlueRegardlessOfEvent(Object event, String expected) {
        // When
        String actual = converter.getForegroundColorCode(event);
        // Then
        assertEquals(expected, actual, "The foreground color code should always be bold blue irrespective of the event value.");
    }
}
