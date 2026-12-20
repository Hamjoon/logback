package ch.qos.logback.core.spi;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectedEvent_Test {

    /**
     * Simple POJO used to verify that custom objects are passed through unchanged.
     */
    private static class DummyObject {

        private final String name;

        DummyObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyObject{name='" + name + "'}";
        }
    }

    /**
     * Object that holds a reference to itself – used to simulate a circular
     * payload. The factory must not attempt to traverse or copy it.
     */
    private static class CircularReference {

        private final CircularReference self = this;

        @Override
        public String toString() {
            return "CircularReference{self=this}";
        }
    }

    /**
     * Supplies the different payloads described in the JSON test cases.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> provideVariousData() {
        // Simple String
        String simpleString = "sampleString";
        // Empty String
        String emptyString = "";
        // String containing only a double‑quote character
        String quoteString = "\"";
        // Integer (autoboxed)
        Integer integer = 42;
        // Complex object – represented by a Map
        Map<String, Object> complexMap = new HashMap<>();
        complexMap.put("customField", 42);
        // Dummy user‑defined object
        DummyObject dummyObject = new DummyObject("DummyObject");
        // int[] array
        int[] intArray = new int[] { 1, 2, 3 };
        // List<String> collection
        List<String> stringList = Arrays.asList("alpha", "beta");
        // Self‑referential (circular) object placeholder
        CircularReference circular = new CircularReference();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(simpleString, "Non‑null String"), org.junit.jupiter.params.provider.Arguments.of(emptyString, "Empty String"), org.junit.jupiter.params.provider.Arguments.of(quoteString, "String containing only a double‑quote"), org.junit.jupiter.params.provider.Arguments.of(integer, "Integer (autoboxed)"), org.junit.jupiter.params.provider.Arguments.of(complexMap, "Complex Map object"), org.junit.jupiter.params.provider.Arguments.of(dummyObject, "User‑defined DummyObject"), org.junit.jupiter.params.provider.Arguments.of(intArray, "int[] array"), org.junit.jupiter.params.provider.Arguments.of(stringList, "List<String> collection"), org.junit.jupiter.params.provider.Arguments.of(circular, "Self‑referential circular object"));
    }

    /**
     * GIVEN a non‑null data object,
     * WHEN newConfigurationChangeDetectedEvent is invoked,
     * THEN a ConfigurationEvent with type CHANGE_DETECTED and the same data is returned.
     */
    @Test
    void newConfigurationChangeDetectedEvent_returnsEventWithCorrectTypeAndData() {
        // GIVEN
        String expectedData = "sample data";
        // WHEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // THEN
        assertNotNull(event, "The returned event should not be null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type should be CHANGE_DETECTED");
        // reference equality is important – the factory must not copy the payload
        assertSame(expectedData, event.getData(), "Event data should be the exact same object instance that was supplied");
    }

    /**
     * GIVEN a null data object,
     * WHEN newConfigurationChangeDetectedEvent is invoked,
     * THEN a ConfigurationEvent with type CHANGE_DETECTED and null data is returned.
     */
    @Test
    void newConfigurationChangeDetectedEvent_allowsNullData() {
        // GIVEN
        Object expectedData = null;
        // WHEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // THEN
        assertNotNull(event, "The returned event should not be null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type should still be CHANGE_DETECTED");
        assertNull(event.getData(), "Event data should be null as supplied");
    }

    /**
     * Parameterised test that covers a variety of non‑null payloads:
     * <ul>
     *   <li>String, empty String, String containing a double‑quote</li>
     *   <li>Integer (autoboxed)</li>
     *   <li>Map (as a stand‑in for a complex JSON object)</li>
     *   <li>Custom user‑defined object</li>
     *   <li>int[] array</li>
     *   <li>List<String> collection</li>
     *   <li>Circular reference object (self‑referential)</li>
     * </ul>
     *
     * The test asserts that the returned {@link ConfigurationEvent}
     * carries the same {@link ConfigurationEvent.EventType} and that the
     * {@code data} field is the *exact* same instance that was supplied.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideVariousData")
    void newConfigurationChangeDetectedEvent_variousData(Object data, String description) {
        // WHEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        // THEN
        assertNotNull(event, "Event must never be null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        // For objects we care about reference equality – the factory must not clone or transform the payload
        assertSame(data, event.getData(), () -> "Event data should be the same instance for case: " + description);
    }
}
