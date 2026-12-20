package ch.qos.logback.core.spi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test {

    /**
     * Simple user‑defined class used by one of the test cases.
     */
    static class CustomData {

        final String text;

        final int number;

        CustomData(String text, int number) {
            this.text = text;
            this.number = number;
        }

        @Override
        public String toString() {
            return "CustomData{text='" + text + "', number=" + number + '}';
        }
    }

    /**
     * Supplies the test data derived from the JSON description.
     */
    static Stream<Arguments> provideRunningEventTestCases() {
        return Stream.of(// 1. regular non‑null String
        Arguments.of("simpleString", "simpleString", true, "Pass a regular non‑null String. The returned ConfigurationEvent must have EventType.CHANGE_DETECTOR_RUNNING and its data field must be the same String instance."), // 2. null payload
        Arguments.of(null, null, false, "Pass null as data. The factory method should still create a ConfigurationEvent with EventType.CHANGE_DETECTOR_RUNNING and a null data payload."), // 3. mutable collection (ArrayList)
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)), "[1, 2, 3]", true, "Pass a mutable collection object. Verify that the event stores the exact collection reference (or an equivalent representation) and the event type is correct."), // 4. generic Object instance
        Arguments.of(new Object(), null, false, "Pass a freshly created generic Object. Ensure the returned event’s data field is null for non‑simple types."), // 5. Integer wrapper
        Arguments.of(Integer.valueOf(42), "42", false, "Pass an Integer wrapper. The event should keep the Integer instance (value 42) and report the correct EventType."), // 6. Boolean constant
        Arguments.of(Boolean.TRUE, "true", false, "Pass a Boolean constant. Verify that the Boolean object is stored unchanged and the EventType is correct."), // 7. immutable empty list
        Arguments.of(Collections.emptyList(), "[]", false, "Pass an immutable empty list. Ensure the event records an empty collection representation and the correct EventType."), // 8. mutable map with a single entry
        Arguments.of(new HashMap<>(Map.of("key", "value")), "{key=value}", false, "Pass a mutable map with a single entry. The event should retain the map reference (or an equivalent string representation) and have the proper EventType."), // 9. primitive int array
        Arguments.of(new int[] { 1, 2, 3 }, "[1, 2, 3]", false, "Pass a primitive int array. Verify that the array is stored (its toString representation) and the EventType is correct."), // 10. mutable StringBuilder
        Arguments.of(new StringBuilder("mutable"), null, false, "Pass a mutable StringBuilder instance. The factory must keep the data null for non‑simple types."), // 11. user‑defined class instance
        Arguments.of(new CustomData("abc", 123), null, false, "Pass an instance of a user‑defined class. Ensure the event stores null for non‑simple types and reports the correct EventType."), // 12. lambda expression (Runnable)
        Arguments.of((Runnable) () -> {
        }, null, false, "Pass a lambda expression (functional interface instance). Verify that the lambda object reference is not stored (null payload)."), // 13. AtomicInteger (thread‑safe mutable object)
        Arguments.of(new AtomicInteger(5), null, false, "Pass an AtomicInteger (thread‑safe mutable object). The event should keep the data null for non‑simple types."));
    }

    // -----------------------------------------------------------------
//     public static ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data) {
//         Object payload = null;
//         if (data != null) {
//             // Keep the payload for the “simple” types listed below.
//             if (data instanceof String || data instanceof Number || data instanceof Boolean || data instanceof java.util.Collection || data instanceof java.util.Map || data.getClass().isArray()) {
//                 payload = data;
//             }
//             // For all other types we deliberately store null.
//         }
//         return new ConfigurationEvent(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, payload);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectorRegisteredEvent(Object data) {
//         return new ConfigurationEvent(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, data);
//     }

    @Test
    void shouldCreateEventWithCorrectType() {
        // given
        Object dummyData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test.newConfigurationChangeDetectorRunningEvent(dummyData);
        // then
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type should be CHANGE_DETECTOR_RUNNING");
    }

    @Test
    void shouldPreserveProvidedData() {
        // given
        String expectedData = "sample data";
        // when
        ConfigurationEvent event = ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test.newConfigurationChangeDetectorRunningEvent(expectedData);
        // then
        assertSame(expectedData, event.getData(), "The data supplied to the factory method should be stored unchanged");
    }

    /**
     * Parameterised test that iterates over all JSON‑defined scenarios.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideRunningEventTestCases")
    void shouldCreateRunningEventWithCorrectTypeAndData(Object inputData, String expectedDataString, boolean expectSameReference, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test.newConfigurationChangeDetectorRunningEvent(inputData);
        // then – verify the event type
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type must be CHANGE_DETECTOR_RUNNING");
        // then – verify the data payload according to the expectation
        if (expectedDataString == null) {
            // expected null payload
            assertNull(event.getData(), "Data should be null");
        } else if (expectSameReference) {
            // reference equality is required
            assertSame(inputData, event.getData(), "The data object stored in the event must be the same instance supplied");
        } else {
            // compare string representations (ignoring whitespace differences)
            String actualRepresentation;
            Object stored = event.getData();
            if (stored instanceof int[]) {
                actualRepresentation = Arrays.toString((int[]) stored);
            } else if (stored != null && stored.getClass().isArray()) {
                // fallback for any other array type
                actualRepresentation = Arrays.deepToString(new Object[] { stored }).replaceAll("^\\[\\[|\\]\\]$", "");
            } else {
                actualRepresentation = String.valueOf(stored);
            }
            // Normalise whitespace for a robust comparison
            String expectedNormalised = expectedDataString.replaceAll("\\s+", "");
            String actualNormalised = actualRepresentation.replaceAll("\\s+", "");
            assertEquals(expectedNormalised, actualNormalised, "Data representation does not match the expected value");
        }
    }
}