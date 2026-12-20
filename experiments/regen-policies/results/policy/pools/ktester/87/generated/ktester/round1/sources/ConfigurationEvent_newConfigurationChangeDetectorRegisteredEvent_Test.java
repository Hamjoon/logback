package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_Test {

    /**
     * Simple POJO mimicking a user‑defined object that might be passed as the
     * event data. Equality is not required for the test – we only check reference
     * identity – but a proper {@code toString()} aids debugging.
     */
    static class DummyObject {

        final int id;

        final String name;

        DummyObject(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyObject{id=" + id + ", name='" + name + "'}";
        }
    }

    /**
     * Represents a large payload (e.g., 1 MiB) to verify that the factory method
     * does not attempt to copy or modify the object.
     */
    static class LargeObject {

        final int sizeInBytes;

        final byte[] payload;

        LargeObject(int sizeInBytes) {
            this.sizeInBytes = sizeInBytes;
            // allocate but leave empty
            this.payload = new byte[sizeInBytes];
        }

        @Override
        public String toString() {
            return "LargeObject{sizeInBytes=" + sizeInBytes + '}';
        }
    }

    /**
     * Supplies all payload variants required by the test suite.
     *
     * @return a {@code Stream} of {@link Arguments}, each containing the payload and a description
     */
    private static Stream<Arguments> providePayloads() {
        // Simple scalar values
        Object nullPayload = null;
        Integer zero = Integer.valueOf(0);
        Integer positive = Integer.valueOf(12345);
        String sample = "sample string";
        String empty = "";
        // Custom objects
        DummyObject dummy = new DummyObject(1, "dummy");
        // 1 MiB
        LargeObject large = new LargeObject(1_048_576);
        // Array and collection
        int[] intArray = new int[] { 1, 2, 3, 4, 5 };
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        // Boolean
        Boolean boolTrue = Boolean.TRUE;
        return Stream.of(Arguments.of(nullPayload, "null payload"), Arguments.of(zero, "Integer zero"), Arguments.of(positive, "Integer positive value"), Arguments.of(sample, "String payload"), Arguments.of(empty, "Empty string payload"), Arguments.of(dummy, "Custom DummyObject payload"), Arguments.of(intArray, "int[] payload"), Arguments.of(stringList, "List<String> payload"), Arguments.of(large, "LargeObject payload (1 MiB)"), Arguments.of(boolTrue, "Boolean.TRUE payload"));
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
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type should be CHANGE_DETECTOR_REGISTERED");
        assertSame(expectedData, event.getData(), "Event data should be the same instance that was passed to the factory method");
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
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(), "Event type should still be CHANGE_DETECTOR_REGISTERED");
        assertNull(event.getData(), "Event data should be null when null is passed to the factory method");
    }
}
