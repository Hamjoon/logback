package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RedCompositeConverter_getForegroundColorCode_Test {

    private RedCompositeConverter<Object> converter;

    /**
     * Minimal stub representing a framework‑specific mock event.
     */
    private static class MockEvent {
        // No behaviour required for this test
    }

    /**
     * Example of a user‑defined log event class.
     */
    private static class CustomLogEvent {

        private final String message;

        private final int code;

        CustomLogEvent(String message, int code) {
            this.message = message;
            this.code = code;
        }
        // Getters, equals, hashCode, etc., are unnecessary for this test
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new RedCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        converter = null;
    }

    /**
     * Supplies the diverse set of event objects described in the JSON test cases.
     */
    private static Stream<Arguments> eventProvider() {
        // Simple values
        Object nullEvent = null;
        String stringEvent = "simple string event";
        Date dateEvent = new Date();
        MockEvent mockEvent = new MockEvent();
        Integer intEvent = 42;
        Boolean boolEvent = true;
        int[] intArrayEvent = new int[] { 1, 2, 3 };
        List<?> emptyList = Collections.emptyList();
        Map<?, ?> emptyMap = Collections.emptyMap();
        DayOfWeek enumEvent = DayOfWeek.MONDAY;
        Object genericObject = new Object();
        Callable<String> callableEvent = new Callable<String>() {

            @Override
            public String call() {
                return "test";
            }
        };
        Optional<?> emptyOptional = Optional.empty();
        CustomLogEvent customLogEvent = new CustomLogEvent("msg", 123);
        return Stream.of(Arguments.of(nullEvent, "null event"), Arguments.of(stringEvent, "plain String event"), Arguments.of(dateEvent, "java.util.Date event"), Arguments.of(mockEvent, "custom MockEvent instance"), Arguments.of(intEvent, "Integer (autoboxed) event"), Arguments.of(boolEvent, "Boolean event"), Arguments.of(intArrayEvent, "int[] primitive array event"), Arguments.of(emptyList, "empty List event"), Arguments.of(emptyMap, "empty Map event"), Arguments.of(enumEvent, "DayOfWeek enum event"), Arguments.of(genericObject, "generic Object event"), Arguments.of(callableEvent, "anonymous Callable event"), Arguments.of(emptyOptional, "Optional.empty() event"), Arguments.of(customLogEvent, "user‑defined CustomLogEvent instance"));
    }

    @Test
    void getForegroundColorCode_returnsRedConstant_forNonNullEvent() {
        // given
        Object event = new Object();
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "The foreground color code should be the RED ANSI constant");
    }

    @Test
    void getForegroundColorCode_returnsRedConstant_forNullEvent() {
        // given
        Object event = null;
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "The foreground color code should be the RED ANSI constant even when the event is null");
    }

    /**
     * Parameterized test that feeds a large collection of different event objects.
     * Every case must still yield the same RED ANSI code.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsRedConstant_forVariousEvents(Object event, String description) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "Expected RED constant for event: " + description);
    }
}