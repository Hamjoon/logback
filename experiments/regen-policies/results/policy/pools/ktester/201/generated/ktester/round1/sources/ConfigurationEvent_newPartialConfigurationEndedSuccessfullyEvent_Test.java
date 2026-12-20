package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newPartialConfigurationEndedSuccessfullyEvent_Test {

    /**
     * Simple POJO to verify that user‑defined objects are stored without alteration.
     */
    static class MyCustomObject {

        private final String value;

        MyCustomObject(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
        // equals / hashCode are deliberately omitted – the test checks reference equality.
    }

    /**
     * Provides a stream of arguments for the parameterised test.
     * Each argument consists of:
     *   1. The payload to be supplied to the factory method.
     *   2. A human‑readable description (used as the test name).
     */
    static Stream<Arguments> providePartialConfigurationData() {
        return Stream.of(// 1. simple non‑null String
        Arguments.of("simpleString", "String payload \"simpleString\""), // 2. null payload
        Arguments.of(null, "null payload"), // 3. Integer payload
        Arguments.of(12345, "Integer payload 12345"), // 4. Date instance (epoch)
        Arguments.of(new Date(0L), "Date payload (epoch)"), // 5. ArrayList with two elements
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b")), "ArrayList payload [\"a\",\"b\"]"), // 6. Boolean.TRUE
        Arguments.of(Boolean.TRUE, "Boolean.TRUE payload"), // 7. Empty String
        Arguments.of("", "Empty String payload"), // 8. Immutable empty list
        Arguments.of(Collections.emptyList(), "Immutable empty list payload"), // 9. Unmodifiable list ["x","y"]
        Arguments.of(Collections.unmodifiableList(Arrays.asList("x", "y")), "Unmodifiable list payload [\"x\",\"y\"]"), // 10. Custom user‑defined object
        Arguments.of(new MyCustomObject("customValue"), "MyCustomObject payload"), // 11. Primitive int array
        Arguments.of(new int[] { 1, 2, 3 }, "int[] payload {1,2,3}"), // 12. Very large String (10 000 'a')
        Arguments.of(new String(new char[10_000]).replace('\0', 'a'), "Large String (10 000 'a')"), // 13. Large List of 1000 Integers
        Arguments.of(IntStream.range(0, 1000).boxed().collect(Collectors.toList()), "List of 1000 Integer elements"), // 14. Nested List<List<Integer>>
        Arguments.of(Arrays.asList(Arrays.asList(1, 2), Arrays.asList(3, 4)), "Nested List<List<Integer>> payload"), // 15. Enum constant as payload
        Arguments.of(Thread.State.NEW, "Enum constant Thread.State.NEW payload"));
    }

    @Test
    @DisplayName("newPartialConfigurationEndedSuccessfullyEvent should set correct type and data")
    void shouldCreatePartialConfigurationEndedSuccessfullyEvent() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY");
        assertSame(expectedData, event.getData(), "Event data should be the same instance that was passed to the factory method");
    }

    @Test
    @DisplayName("newPartialConfigurationEndedSuccessfullyEvent should handle null data")
    void shouldAllowNullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY even when data is null");
        assertNull(event.getData(), "Event data should be null when null is passed to the factory method");
    }

    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("providePartialConfigurationData")
    @DisplayName("newPartialConfigurationEndedSuccessfullyEvent stores payload correctly")
    void shouldCreateEventWithVariousPayloads(Object payload, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(payload);
        // then – verify the event type
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), () -> "Event type must be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY for payload: " + description);
        // then – verify the stored data
        Object actualData = event.getData();
        if (payload == null) {
            assertNull(actualData, "Data should be null for null payload");
        } else if (payload.getClass().isArray()) {
            // handle primitive and object arrays separately
            if (payload instanceof int[]) {
                assertArrayEquals((int[]) payload, (int[]) actualData, "int[] payload must be stored unchanged");
            } else if (payload instanceof byte[]) {
                assertArrayEquals((byte[]) payload, (byte[]) actualData);
            } else if (payload instanceof short[]) {
                assertArrayEquals((short[]) payload, (short[]) actualData);
            } else if (payload instanceof long[]) {
                assertArrayEquals((long[]) payload, (long[]) actualData);
            } else if (payload instanceof char[]) {
                assertArrayEquals((char[]) payload, (char[]) actualData);
            } else if (payload instanceof float[]) {
                assertArrayEquals((float[]) payload, (float[]) actualData);
            } else if (payload instanceof double[]) {
                assertArrayEquals((double[]) payload, (double[]) actualData);
            } else if (payload instanceof boolean[]) {
                assertArrayEquals((boolean[]) payload, (boolean[]) actualData);
            } else {
                // Object[] (including String[], Integer[], etc.)
                assertArrayEquals((Object[]) payload, (Object[]) actualData, "Object array payload must be stored unchanged");
            }
        } else {
            // For all non‑array objects we can safely use assertSame to ensure reference equality
            assertSame(payload, actualData, () -> "Payload should be stored by reference unchanged: " + description);
        }
    }
}
