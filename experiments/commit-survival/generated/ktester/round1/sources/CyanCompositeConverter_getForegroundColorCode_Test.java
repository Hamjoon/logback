package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CyanCompositeConverter_getForegroundColorCode_Test {

    /**
     * Simple user‑defined class used in one of the test cases to represent a
     * custom event type.
     */
    private static class CustomEvent {
        // No fields or methods required – the test only cares about the instance type.
    }

    /**
     * Minimal placeholder for Logback's {@code ILoggingEvent} to keep the test
     * self‑contained when the Logback classic library is not on the classpath.
     */
    private interface ILoggingEvent {
        // No methods needed for the mock used in the test.
    }

    /**
     * Supplies a stream of arguments covering all test cases described in the
     * JSON specification. Each argument consists of an event instance and a
     * human‑readable description.
     *
     * @return stream of {@link Arguments}
     */
    private static Stream<Arguments> provideEvents() {
        return Stream.of(// regular non‑null String
        arguments("sample log event", "Verify that a regular non‑null event (String) returns the cyan foreground ANSI code."), // null event
        arguments(null, "Verify that a null event does not cause an exception and still returns the cyan foreground ANSI code."), // Integer event
        arguments(12345, "Verify that an event of type Integer is ignored and the method still returns the cyan foreground ANSI code."), // generic Object
        arguments(new Object(), "Verify that a generic Object event does not affect the returned cyan foreground ANSI code."), // Boolean event
        arguments(true, "Verify that a Boolean event does not affect the result and the method still returns the cyan foreground ANSI code."), // int array
        arguments(new int[] { 1, 2, 3 }, "Verify that an int array event is ignored and the method returns the cyan foreground ANSI code."), // List event
        arguments(Arrays.asList("a", "b"), "Verify that a List event (java.util.List) does not change the returned cyan foreground ANSI code."), // custom user‑defined event
        arguments(new CustomEvent(), "Verify that a user‑defined custom event class is ignored and the method still returns the cyan foreground ANSI code."), // Double.NaN
        arguments(Double.NaN, "Verify that a Double NaN event does not cause an exception and the cyan foreground ANSI code is returned."), // StringBuilder
        arguments(new StringBuilder("builder"), "Verify that a StringBuilder event is treated like any other object and the method returns the cyan foreground ANSI code."), // mock of Logback's ILoggingEvent
        arguments(Mockito.mock(ILoggingEvent.class), "Verify that a mock of Logback's ILoggingEvent does not affect the result and the cyan foreground ANSI code is returned."), // lambda (Runnable)
        arguments((Runnable) () -> {
        }, "Verify that a lambda (Runnable) event is ignored and the method still returns the cyan foreground ANSI code."));
    }

    @Test
    void getForegroundColorCode_returnsCyanConstant() throws Exception {
        // Arrange: create the converter instance.
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        // Act: invoke the protected method via reflection.
        Method method = CyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String actual = (String) method.invoke(converter, new Object());
        // Assert: the returned ANSI code must be the cyan foreground constant.
        assertEquals(ANSIConstants.CYAN_FG, actual, "The foreground color code should be the cyan ANSI constant.");
    }

    @ParameterizedTest
    @MethodSource("provideEvents")
    void getForegroundColorCode_variousEvents(Object event, String description) throws Exception {
        // Arrange
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        Method method = CyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        // Act
        String result = (String) method.invoke(converter, event);
        // Assert
        assertEquals(ANSIConstants.CYAN_FG, result, "For event [" + event + "], expected cyan foreground ANSI code. Description: " + description);
    }
}
