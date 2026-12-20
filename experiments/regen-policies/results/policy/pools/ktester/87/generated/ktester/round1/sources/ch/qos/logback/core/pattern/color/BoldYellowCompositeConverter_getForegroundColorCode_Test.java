package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.YELLOW_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

class BoldYellowCompositeConverter_getForegroundColorCode_Test {

    private TestableBoldYellowCompositeConverter converter;

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestableBoldYellowCompositeConverter extends BoldYellowCompositeConverter<Object> {

        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * A user‑defined event class used in one of the test cases.
     */
    private static class CustomEvent {
        // No state required – the class merely exists to prove type‑agnostic behaviour.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new TestableBoldYellowCompositeConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    /**
     * Supplies the different event objects required by the parameterized test.
     *
     * @return a stream of {@link Arguments} where each argument consists of the event instance
     *         and a human‑readable description.
     */
//     private static Stream<Arguments> provideEvents() {
//         return Stream.of(// regular non‑null object
//         Arguments.of(new Object(), "regular Object instance"), // null event
//         Arguments.of(null, "null event"), // String event
//         Arguments.of("some string event", "String instance"), // Date event
//         Arguments.of(new Date(), "java.util.Date instance"), // Integer event
//         Arguments.of(Integer.valueOf(42), "Integer instance"), // primitive array event
//         Arguments.of(new int[] { 1, 2, 3 }, "int[] primitive array"), // custom user‑defined class
//         Arguments.of(new CustomEvent(), "CustomEvent instance"), // empty list
//         Arguments.of(Collections.emptyList(), "empty List instance"), // lambda (Runnable)
//         Arguments.of((Runnable) () -> {
//             /* no‑op */
//         }, "Runnable lambda"), // anonymous subclass overriding toString()
//         Arguments.of(new Object() {
// 
//             @Override
//             public String toString() {
//                 return "custom";
//             }
//         }, "anonymous Object subclass"), // generic HashMap
//         Arguments.of(new HashMap<>(), "HashMap instance"), // enum constant
//         Arguments.of(SampleEnum.VALUE, "enum constant SampleEnum.VALUE"), // AtomicInteger
//         Arguments.of(new AtomicInteger(5), "AtomicInteger instance"), // mutable CharSequence
//         Arguments.of(new StringBuilder("test"), "StringBuilder instance"));
//     }

    @Test
    void getForegroundColorCode_returnsBoldYellowCode() {
        // Given
        // the event is not used by the method
        Object dummyEvent = new Object();
        // When
        String result = converter.callGetForegroundColorCode(dummyEvent);
        // Then
        String expected = BOLD + YELLOW_FG;
        assertEquals(expected, result, "The foreground color code should be bold yellow");
    }

    /**
     * Parameterized test that supplies a wide range of event objects (including {@code null})
     * and verifies that the method always returns the same constant ANSI code.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideEvents")
    void getForegroundColorCode_isConstantForAllEventTypes(Object event, String description) {
        // When
        String result = converter.callGetForegroundColorCode(event);
        // Then
        String expected = BOLD + YELLOW_FG;
        assertEquals(expected, result, () -> "Failed for event type: " + description);
    }
}