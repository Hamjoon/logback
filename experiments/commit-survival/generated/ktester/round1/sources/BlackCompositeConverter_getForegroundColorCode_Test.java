package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;

class BlackCompositeConverter_getForegroundColorCode_Test {

    private BlackCompositeConverter<Object> converter;

    /**
     * Minimal custom event class used solely for the purpose of this test.
     */
    private static class CustomEvent {

        private final String message;

        CustomEvent(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return "CustomEvent{message='" + message + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new BlackCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all scenarios described in the
     * JSON test case specification.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(// Typical non‑null event (String)
        Arguments.of("testEvent"), // Null event – should be handled gracefully
        Arguments.of((Object) null), // Different type (Integer)
        Arguments.of(Integer.valueOf(123)), // Generic Object instance
        Arguments.of(new Object()), // Primitive array
        Arguments.of(new int[] { 1, 2, 3 }), // Boolean true
        Arguments.of(Boolean.TRUE), // User‑defined event type
        Arguments.of(new CustomEvent("sample message")), // Empty collection
        Arguments.of(Collections.emptyList()));
    }

    @Test
    void getForegroundColorCode_returnsBlackConstant() {
        // GIVEN
        // any event object; its type is irrelevant
        Object dummyEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        assertEquals(ANSIConstants.BLACK_FG, result, "BlackCompositeConverter should return the black foreground ANSI code");
    }

    /**
     * Parameterised test that feeds a collection of diverse event objects
     * into {@link BlackCompositeConverter#getForegroundColorCode(Object)}.
     * All inputs are expected to yield the same constant {@link ANSIConstants#BLACK_FG}.
     */
    @ParameterizedTest(name = "[{index}] event = {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_isTypeAgnostic(Object event) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(ANSIConstants.BLACK_FG, result, () -> "Expected BLACK_FG for event of type " + (event == null ? "null" : event.getClass().getSimpleName()));
    }
}
