package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YellowCompositeConverter_getForegroundColorCode_Test {

    private YellowCompositeConverter<Object> converter;

    /**
     * Simple custom class used in one of the test cases.
     */
    private static final class CustomEvent {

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
        // Instantiate a fresh converter for each test case.
        converter = new YellowCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (optional).
        converter = null;
    }

    /**
     * Supplies all test cases described in the JSON specification.
     */
//     private static Stream<Arguments> eventProvider() {
//         return Stream.of(// null event
//         Arguments.of(null, "When the event argument is null, the method should still return the yellow foreground ANSI code."), // generic Object
//         Arguments.of(new Object(), "When a generic Object instance is passed, the method must return the yellow foreground ANSI code."), // String
//         Arguments.of("sample log message", "When a String representing a log message is passed, the method must still return the yellow foreground ANSI code."), // Integer
//         Arguments.of(Integer.valueOf(12345), "When an Integer is passed as the event, the method should ignore the type and return the yellow foreground ANSI code."), // Logback LoggingEvent (using the concrete class from logback-classic)
//         Arguments.of(createLoggingEvent(), "When a real Logback LoggingEvent instance is passed, the converter must still return the constant yellow color code."), // Boolean
//         Arguments.of(Boolean.TRUE, "When a Boolean true value is supplied, the method should still return the yellow foreground ANSI code."), // Double
//         Arguments.of(Double.valueOf(3.14159), "When a Double instance is passed, the converter must ignore the numeric type and return the constant yellow color code."), // Long
//         Arguments.of(Long.valueOf(1234567890123L), "When a Long value is provided, the method should still produce the yellow ANSI code."), // Custom user‑defined class instance
//         Arguments.of(new CustomEvent("custom"), "When an instance of a user‑defined class (CustomEvent) is passed, the method must return the yellow foreground code."), // Enum constant
//         Arguments.of(TestEnum.VALUE_A, "When an enum constant is supplied as the event, the method should still return the yellow ANSI code."), // Primitive int array
//         Arguments.of(new int[] { 1, 2, 3 }, "When an array of primitive ints is passed, the method must ignore the array nature and return the yellow color code."), // List of strings
//         Arguments.of(Arrays.asList("a", "b", "c"), "When a List of strings is supplied, the converter should still output the yellow foreground ANSI code."), // Map instance
//         Arguments.of(Collections.singletonMap("key", "value"), "When a Map instance is passed, the method must return the constant yellow ANSI code."), // Supplier functional interface
//         Arguments.of((Supplier<String>) () -> "supplied", "When a functional interface implementation (Supplier) is provided, the method should still return the yellow foreground code."), // java.util.Date
//         Arguments.of(new Date(), "When a java.util.Date object is passed, the method must ignore the type and return the yellow ANSI code."));
//     }

    /**
     * Helper to create a minimal Logback {@code LoggingEvent}.
     * The concrete class resides in {@code ch.qos.logback.classic.spi.LoggingEvent}.
     */
    private static Object createLoggingEvent() {
        try {
            // Load required Logback classes via reflection.
            Class<?> loggingEventClass = Class.forName("ch.qos.logback.classic.spi.LoggingEvent");
            Class<?> loggerClass = Class.forName("ch.qos.logback.classic.Logger");
            Class<?> levelClass = Class.forName("ch.qos.logback.classic.Level");
            // Obtain the constructor:
            // LoggingEvent(String fqnOfLoggerClass,
            //              Logger logger,
            //              Level level,
            //              String message,
            //              Throwable throwable,
            //              Object[] argArray)
            java.lang.reflect.Constructor<?> ctor = loggingEventClass.getDeclaredConstructor(String.class, loggerClass, levelClass, String.class, Throwable.class, Object[].class);
            // Obtain a dummy logger via LoggerFactory (also via reflection).
            Class<?> loggerFactoryClass = Class.forName("org.slf4j.LoggerFactory");
            java.lang.reflect.Method getLoggerMethod = loggerFactoryClass.getMethod("getLogger", String.class);
            Object logger = getLoggerMethod.invoke(null, "dummy");
            // Obtain Level.DEBUG via reflection.
            java.lang.reflect.Field debugField = levelClass.getField("DEBUG");
            Object debugLevel = debugField.get(null);
            // Create and return the LoggingEvent instance.
            return ctor.newInstance("dummy.FQN", logger, debugLevel, "test message", null, null);
        } catch (Exception e) {
            // If Logback (or any of its dependencies) is not on the classpath,
            // fall back to a simple placeholder object.
            return new Object();
        }
    }

    @Test
    void getForegroundColorCode_returnsYellowAnsiCode() {
        // GIVEN
        Object dummyEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        assertEquals(ANSIConstants.YELLOW_FG, result, "YellowCompositeConverter should return the ANSI code for yellow foreground");
    }

    /**
     * Parameterized test that supplies a broad range of event objects.
     * Each argument consists of the event instance and a textual description
     * (used only for readability in test reports).
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsYellowAnsiCode_forVariousEvents(Object event, String description) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(ANSIConstants.YELLOW_FG, result, "YellowCompositeConverter should always return the ANSI code for yellow foreground");
    }
}