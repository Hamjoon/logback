package ch.qos.logback.core.spi;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationStartedEvent_Test {

    /* --------------------------------------------------------------------- */
    private static class Dummy {
        // No behaviour needed – existence of the class is sufficient.
    }

    /**
     * Supplies the test data for {@link #newConfigurationStartedEvent_shouldCreateEventWithCorrectTypeAndData(Object, String, String)}.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the input object for the factory method,</li>
     *   <li>a textual description of the expectation (used only for readability),</li>
     *   <li>a display name for the parameterised test.</li>
     * </ul>
     */
    private static Stream<Arguments> provideConfigurationStartedEventData() {
        // Simple objects
        Object nullData = null;
        String sampleString = "sampleString";
        List<Integer> emptyList = new ArrayList<>();
        Integer int42 = Integer.valueOf(42);
        List<Integer> list123 = new ArrayList<>(Arrays.asList(1, 2, 3));
        // Map with normal initialisation
        Map<String, Integer> mapAB = new HashMap<>();
        mapAB.put("a", 1);
        mapAB.put("b", 2);
        // Custom dummy class instance
        Dummy dummy = new Dummy();
        // Boolean constant
        Boolean boolTrue = Boolean.TRUE;
        // Longer string
        String boundaryString = "boundaryString";
        return Stream.of(Arguments.of(nullData, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data null", "null data"), Arguments.of(sampleString, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data \"sampleString\"", "non‑null String"), Arguments.of(emptyList, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data empty List", "empty ArrayList"), Arguments.of(int42, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data Integer 42", "Integer 42"), Arguments.of(list123, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data List containing [1,2,3]", "non‑empty List"), Arguments.of(mapAB, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data Map {a=1, b=2}", "Map with two entries"), Arguments.of(dummy, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data instance of Dummy", "custom Dummy instance"), Arguments.of(boolTrue, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data Boolean.TRUE", "Boolean.TRUE"), Arguments.of(boundaryString, "ConfigurationEvent with eventType CONFIGURATION_STARTED and data \"boundaryString\"", "longer String"));
    }

//     @Test
//     void newConfigurationStartedEvent_shouldCreateEventWithCorrectTypeAndData() {
//         // when
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(inputData);
//         // then – basic sanity checks
//         assertNotNull(event, "The returned ConfigurationEvent must not be null");
//         assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, event.getEventType(), "Event type should be CONFIGURATION_STARTED");
//         // data‑specific assertions
//         if (inputData == null) {
//             assertNull(event.getData(), "Data should be null when null is passed");
//         } else {
//             assertSame(inputData, event.getData(), "The data stored in the event must be the same instance that was passed");
//         }
//         // optional sanity check for toString()
//         assertNotNull(event.toString(), "toString() should return a non‑null string");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void newConfigurationStartedEvent_twoSuccessiveCallsProduceDistinctInstances() {
        // given
        // the payload does not matter for this test
        Object data = null;
        // when
        ConfigurationEvent first = ConfigurationEvent.newConfigurationStartedEvent(data);
        ConfigurationEvent second = ConfigurationEvent.newConfigurationStartedEvent(data);
        // then
        assertNotNull(first, "First event must not be null");
        assertNotNull(second, "Second event must not be null");
        assertNotSame(first, second, "Two successive calls must return distinct ConfigurationEvent instances");
        // also verify that both still have the correct type and data
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, first.getEventType());
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, second.getEventType());
        assertNull(first.getData());
        assertNull(second.getData());
    }
}