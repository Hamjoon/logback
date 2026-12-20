package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_Test {

    /**
     * Simple user‑defined class used to verify that the factory method
     * does not alter or copy custom objects.
     */
    static class MyData {

        private final String value;

        MyData(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }

    /**
     * Supplies a stream of simple payloads together with a short description.
     */
    private static Stream<Arguments> simplePayloadProvider() {
        return Stream.of(Arguments.of("sampleString", "normal non‑null String"), Arguments.of(null, "null payload"), Arguments.of(42, "Integer payload"), Arguments.of("", "empty String"), Arguments.of(Boolean.TRUE, "Boolean.TRUE payload"), Arguments.of(Double.valueOf(3.14), "Double payload"));
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_returnsEventWithCorrectTypeAndData() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should not return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be CONFIGURATION_ENDED_SUCCESSFULLY");
        assertSame(expectedData, event.getData(), "Event data should be the same instance that was passed to the factory");
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_handlesNullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should not return null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be CONFIGURATION_ENDED_SUCCESSFULLY");
        assertNull(event.getData(), "Event data should be null when null is passed to the factory");
    }

    /**
     * Verify that the factory method returns a non‑null {@link ConfigurationEvent}
     * with the correct {@link ConfigurationEvent.EventType} and that the
     * supplied payload is stored unchanged (reference equality where applicable).
     */
    @ParameterizedTest(name = "{index}: data={0} ({1})")
    @MethodSource("simplePayloadProvider")
    void newConfigurationEndedSuccessfullyEvent_simplePayloads(Object input, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(input);
        // then
        assertNotNull(event, "Factory method should never return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type must be CONFIGURATION_ENDED_SUCCESSFULLY");
        // For primitive wrappers and strings we can safely use assertSame / assertEquals
        if (input == null) {
            assertNull(event.getData(), "Data should be null when null is passed");
        } else {
            assertSame(input, event.getData(), "The event must keep the exact reference of the supplied data");
        }
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_mutableListReferenceIsPreserved() {
        // given: a mutable list
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        // when: create the event
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(original);
        // then: event stores the same reference
        assertSame(original, event.getData(), "Event should store the exact List reference supplied");
        // mutate the original list after event creation
        original.add("d");
        // the change must be observable through the event
        @SuppressWarnings("unchecked")
        List<String> dataFromEvent = (List<String>) event.getData();
        assertEquals(Arrays.asList("a", "b", "c", "d"), dataFromEvent, "Mutations on the original list must be reflected in the event data");
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_primitiveArrayReferenceIsPreserved() {
        // given: a primitive int array
        int[] original = new int[] { 1, 2, 3 };
        // when: create the event
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(original);
        // then: the stored data must be the same array instance
        assertSame(original, event.getData(), "Event should keep the exact int[] reference supplied");
        // modify the array and verify the event sees the change
        original[0] = 99;
        int[] dataFromEvent = (int[]) event.getData();
        assertArrayEquals(new int[] { 99, 2, 3 }, dataFromEvent, "Changes to the original array must be visible through the event");
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_customObjectReferenceIsPreserved() {
        // given: a custom object instance
        MyData myData = new MyData("test");
        // when: create the event
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(myData);
        // then: the event must hold the exact same instance
        assertSame(myData, event.getData(), "Event should store the exact MyData instance supplied");
        // additionally verify the object's state is unchanged
        MyData dataFromEvent = (MyData) event.getData();
        assertEquals("test", dataFromEvent.getValue(), "The payload's internal state must remain unchanged");
    }
}
