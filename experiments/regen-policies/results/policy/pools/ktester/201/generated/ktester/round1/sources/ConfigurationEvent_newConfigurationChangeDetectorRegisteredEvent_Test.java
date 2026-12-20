package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_Test {

    /**
     * Simple immutable POJO used to verify reference handling.
     */
    private static final class CustomPojo {

        private final String name;

        private final int value;

        CustomPojo(String name, int value) {
            this.name = name;
            this.value = value;
        }

        // equals / hashCode are overridden to make assertions clearer
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomPojo))
                return false;
            CustomPojo that = (CustomPojo) o;
            return value == that.value && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value);
        }

        @Override
        public String toString() {
            return "CustomPojo{name='" + name + "', value=" + value + '}';
        }
    }

    /**
     * Mutable holder used to demonstrate that the event stores the object reference, not a copy.
     */
    private static final class MutableHolder {

        private final List<Integer> list;

        MutableHolder(List<Integer> list) {
            this.list = list;
        }

        List<Integer> getList() {
            return list;
        }

        @Override
        public String toString() {
            return "MutableHolder{list=" + list + '}';
        }
    }

    /**
     * Supplies a stream of test arguments covering the immutable cases described in the JSON.
     */
    private static Stream<Arguments> payloadProvider() {
        return Stream.of(Arguments.of("null payload", null), Arguments.of("empty string payload", ""), Arguments.of("non‑empty string payload", "simple string"), Arguments.of("integer payload", Integer.valueOf(12345)), Arguments.of("boolean payload", Boolean.TRUE), Arguments.of("list payload", Arrays.asList("a", "b", "c")), Arguments.of("map payload", new HashMap<String, Object>() {

            {
                put("key1", "value1");
                put("key2", 2);
            }
        }));
    }

    @Test
    @DisplayName("newConfigurationChangeDetectorRegisteredEvent creates event with correct type and data")
    void testNewConfigurationChangeDetectorRegisteredEvent() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(expectedData);
        // then
        assertNotNull(event, "The returned ConfigurationEvent should not be null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type must be CHANGE_DETECTOR_REGISTERED");
        assertSame(expectedData, event.getData(), "Event data must be the same object that was passed to the factory method");
    }

    @Test
    @DisplayName("newConfigurationChangeDetectorRegisteredEvent handles null data")
    void testNewConfigurationChangeDetectorRegisteredEventWithNullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(expectedData);
        // then
        assertNotNull(event, "The returned ConfigurationEvent should not be null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type must be CHANGE_DETECTOR_REGISTERED");
        assertNull(event.getData(), "Event data should be null when null is supplied");
    }

    @Test
    @DisplayName("Custom POJO payload is retained by reference")
    void testCustomPojoPayloadReference() {
        // given
        CustomPojo pojo = new CustomPojo("Test", 99);
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(pojo);
        // then
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type must be CHANGE_DETECTOR_REGISTERED");
        assertSame(pojo, event.getData(), "The POJO instance should be stored by reference");
        // also verify equals works (not required but useful)
        assertEquals(pojo, event.getData(), "Stored POJO should be equal to the original");
    }

    @Test
    @DisplayName("MutableHolder payload reflects mutations after event creation")
    void testMutableHolderPayloadMutation() {
        // given
        MutableHolder holder = new MutableHolder(new ArrayList<>(Arrays.asList(1, 2, 3)));
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(holder);
        // mutate the original holder after the event has been created
        holder.getList().add(4);
        holder.getList().remove(Integer.valueOf(2));
        // then
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type must be CHANGE_DETECTOR_REGISTERED");
        // The event should still hold the same holder instance, thus reflecting the mutation.
        MutableHolder dataFromEvent = (MutableHolder) event.getData();
        assertSame(holder, dataFromEvent, "Event should store the holder by reference");
        assertEquals(Arrays.asList(1, 3, 4), dataFromEvent.getList(), "Mutations on the original holder must be visible through the event data");
    }

    @Test
    @DisplayName("Two invocations produce distinct ConfigurationEvent objects")
    void testDistinctEventInstancesForSamePayload() {
        // given
        String sharedString = "reused string";
        // when
        ConfigurationEvent first = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(sharedString);
        ConfigurationEvent second = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(sharedString);
        // then
        assertNotSame(first, second, "Each call must return a new ConfigurationEvent instance");
        assertSame(sharedString, first.getData(), "First event should hold the supplied string by reference");
        assertSame(sharedString, second.getData(), "Second event should hold the same string instance by reference");
    }
}
