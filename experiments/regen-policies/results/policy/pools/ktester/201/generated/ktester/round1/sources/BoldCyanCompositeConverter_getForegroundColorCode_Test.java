package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.CYAN_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class BoldCyanCompositeConverter_getForegroundColorCode_Test {

    private BoldCyanCompositeConverter<Object> converter;

    /**
     * Simple user‑defined class used to verify that the converter does not depend
     * on the concrete type of the event object.
     */
    static class CustomEvent {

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
        // Create a fresh instance for each test.
        converter = new BoldCyanCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Supplies a stream of different event objects to be used by the
     * {@link #getForegroundColorCode_isEventAgnostic(Object)} test.
     *
     * @return a stream of arguments where each argument is a single event object.
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// Normal (non‑null) String event
        arguments("sample event"), // Null event
        arguments((Object) null), // Integer event
        arguments(12345), // User‑defined custom event
        arguments(new CustomEvent("test")), // Array of Objects
        arguments(new Object[] { "a", "b", "c" }));
    }

    @Test
    void getForegroundColorCode_returnsBoldCyanSequence() {
        // given
        // the event is not used by the method
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(BOLD + CYAN_FG, result, "The foreground color code should be the ANSI bold code followed by the cyan foreground code.");
    }

    /**
     * Parameterized test that verifies the method returns the same ANSI sequence
     * for a variety of event inputs, including {@code null}, strings, numbers,
     * custom objects and arrays.
     */
    @ParameterizedTest(name = "{index}: event={0} → expected=Bold+Cyan")
    @MethodSource("eventProvider")
    void getForegroundColorCode_isEventAgnostic(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(BOLD + CYAN_FG, result, "The method must ignore the event argument and always return the bold‑cyan ANSI sequence.");
    }
}
