package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class RedCompositeConverter_getForegroundColorCode_Test {

    private RedCompositeConverter<Object> converter;

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    static class MyCustomEvent {

        private final String payload;

        MyCustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "MyCustomEvent{" + "payload='" + payload + '\'' + '}';
        }
    }

    /**
     * Minimal stub that mimics a Logback {@code LoggingEvent}. It is only used
     * to provide an object of a distinct type for the parameterised test; the
     * converter does not inspect the object's class.
     */
    static class DummyLoggingEvent {
        // No behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test
        converter = new RedCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        converter = null;
    }

    /**
     * Supplies all event instances required by the test cases.
     *
     * @return a stream of arguments: the event object and a description
     */
    static Stream<Arguments> eventProvider() {
        // Create a Mockito mock of DummyLoggingEvent for the mock case
        DummyLoggingEvent mockLoggingEvent = Mockito.mock(DummyLoggingEvent.class);
        // Real DummyLoggingEvent instance
        DummyLoggingEvent realLoggingEvent = new DummyLoggingEvent();
        return Stream.of(// Null event
        arguments(null, "Verify that the method returns the RED foreground ANSI code even when the event argument is null."), // Generic Object
        arguments(new Object(), "Pass a generic Object instance; the method should ignore the argument and still return the RED ANSI code."), // String event
        arguments("Sample log message", "Pass a String representing a log message; the converter must always return the RED ANSI code regardless of content."), // Real DummyLoggingEvent
        arguments(realLoggingEvent, "Provide a concrete DummyLoggingEvent instance. The method should still return the constant RED foreground code."), // Integer wrapper
        arguments(Integer.valueOf(0), "Pass an Integer object; the converter should ignore the numeric wrapper and still return the RED ANSI code."), // Double wrapper
        arguments(Double.valueOf(1.23), "Pass a Double object; the method must return the RED foreground code irrespective of the floating‑point value."), // Boolean primitive (auto‑boxed)
        arguments(Boolean.TRUE, "Pass a Boolean primitive (auto‑boxed to Boolean); the converter should still produce the RED ANSI code."), // int array
        arguments(new int[] { 1, 2, 3 }, "Pass an int array; even though the event is an array type, the method must return the constant RED code."), // Empty List
        arguments(Collections.emptyList(), "Pass an empty List; the converter should ignore collection contents and return RED."), // HashMap instance
        arguments(new HashMap<>(), "Pass a HashMap instance; the method should still return the RED foreground ANSI code."), // User‑defined custom event
        arguments(new MyCustomEvent("test"), "Pass an instance of a user‑defined class; the converter must not depend on the event's type and must return RED."), // Mockito mock of DummyLoggingEvent
        arguments(mockLoggingEvent, "Pass a Mockito mock of DummyLoggingEvent; even a proxy object should yield the RED ANSI code."), // AtomicInteger
        arguments(new AtomicInteger(5), "Pass an AtomicInteger; the method should still return the constant RED code."), // Exception instance
        arguments(new Exception("error"), "Pass an Exception object; the converter must ignore the exception and return RED."));
    }

    @Test
    void getForegroundColorCode_returnsRedConstant() {
        // Given
        Object dummyEvent = new Object();
        // When
        String result = converter.getForegroundColorCode(dummyEvent);
        // Then
        assertEquals(ANSIConstants.RED_FG, result, "The foreground color code should be the ANSI red constant");
    }

    /**
     * Parameterized test that feeds a variety of event objects into
     * {@code getForegroundColorCode} and asserts that the RED ANSI constant
     * is always returned.
     *
     * @param event       the event object passed to the method (may be null)
     * @param description a short description used as the assertion message
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsRedConstant_forVariousEvents(Object event, String description) {
        // When
        String result = converter.getForegroundColorCode(event);
        // Then
        assertEquals(ANSIConstants.RED_FG, result, "Failed: " + description);
    }
}
