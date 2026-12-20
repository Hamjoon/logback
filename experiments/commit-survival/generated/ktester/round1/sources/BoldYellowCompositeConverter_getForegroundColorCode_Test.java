package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.stream.Stream;

class BoldYellowCompositeConverter_getForegroundColorCode_Test {

    /**
     * Instance under test.
     */
    private BoldYellowCompositeConverter<Object> converter;

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    private static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomEvent{" + "payload='" + payload + '\'' + '}';
        }
    }

    /**
     * Event class whose {@code toString()} deliberately throws an exception.
     */
    private static class FaultyToStringEvent {

        @Override
        public String toString() {
            throw new RuntimeException("Intentional failure in toString()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new BoldYellowCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all cases described in the JSON test data.
     */
    private static Stream<Arguments> provideEventValues() {
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        return Stream.of(// null event
        Arguments.of(null, expected, "When the event argument is null, the method should still return the combined ANSI code for bold yellow foreground (BOLD + YELLOW_FG)."), // non‑null String
        Arguments.of("sample event", expected, "When the event argument is a non‑null object, the method should return the same ANSI code, demonstrating that the implementation is independent of the event value."), // Integer (autoboxed)
        Arguments.of(42, expected, "When the event is an Integer (autoboxed), the method should still return the bold‑yellow ANSI code, confirming type‑agnostic behavior."), // empty String
        Arguments.of("", expected, "When the event is an empty String, the returned code must be unchanged, demonstrating that the content of the String does not affect the result."), // empty String array
        Arguments.of(new String[0], expected, "When the event is an empty array, the method should still produce the constant ANSI sequence."), // empty List
        Arguments.of(Collections.emptyList(), expected, "When the event is an empty List, the method must ignore the collection and return the same code."), // singleton Map
        Arguments.of(Collections.singletonMap("key", "value"), expected, "When the event is a Map containing a single entry, the method should still return the bold‑yellow code, showing that map contents are irrelevant."), // user‑defined class instance
        Arguments.of(new CustomEvent("test"), expected, "When the event is an instance of a user‑defined class (CustomEvent), the method must return the constant ANSI code, confirming that no reflection or property access occurs."), // object whose toString() throws
        Arguments.of(new FaultyToStringEvent(), expected, "When the event object's toString() throws an exception, the method still returns the ANSI code because it never invokes toString()."), // repeated null call (idempotence)
        Arguments.of(null, expected, "Repeated call with null to verify idempotence: each invocation yields the same constant string."), // Date instance
        Arguments.of(new Date(), expected, "When the event is a Date object, the method should still return the bold‑yellow ANSI code, reinforcing that the implementation is independent of event type."));
    }

    @Test
    void getForegroundColorCode_returnsBoldYellowSequence() {
        // given
        // the event is irrelevant for this converter
        Object dummyEvent = new Object();
        // when
        String actual = converter.getForegroundColorCode(dummyEvent);
        // then
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals(expected, actual, "The foreground color code should be the concatenation of BOLD and YELLOW_FG constants.");
    }
}
