package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_Test {

    /**
     * Supplies the different payloads required by the JSON test cases.
     */
    private static Stream<Arguments> provideDataForConfigurationEndedSuccessfully() {
        // Empty string
        String emptyString = "";
        // Regular non‑empty string
        String regularString = "Configuration completed";
        // Long string (> 100 characters)
        String longString = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.";
        // Integer payload
        Integer integerPayload = 12345;
        // Generic map payload
        Map<String, String> mapPayload = new HashMap<>();
        mapPayload.put("customKey", "customValue");
        // List payload
        List<String> listPayload = Arrays.asList("alpha", "beta", "gamma");
        return Stream.of(arguments(null, "Pass null as data; expect null payload"), arguments(emptyString, "Pass an empty string; expect empty string retained"), arguments(regularString, "Pass a regular non‑empty string"), arguments(integerPayload, "Pass an Integer object"), arguments(mapPayload, "Pass a generic map instance"), arguments(listPayload, "Pass a list of strings"), arguments(longString, "Pass a long string (>100 characters)"));
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_returnsEventWithCorrectTypeAndData() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should never return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be CONFIGURATION_ENDED_SUCCESSFULLY");
        assertSame(expectedData, event.getData(), "Event data should be the same instance that was passed to the factory method");
    }

    @Test
    void newConfigurationEndedSuccessfullyEvent_handlesNullDataGracefully() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should never return null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type should be CONFIGURATION_ENDED_SUCCESSFULLY");
        assertNull(event.getData(), "Event data should be null when null is supplied to the factory method");
    }

    /**
     * Parameterized test that runs the factory method with a variety of payloads.
     * For every case we assert:
     * <ul>
     *   <li>The returned event is not {@code null}.</li>
     *   <li>The {@link ConfigurationEvent.EventType} is {@code CONFIGURATION_ENDED_SUCCESSFULLY}.</li>
     *   <li>The stored data is the exact same instance that was supplied (reference equality).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideDataForConfigurationEndedSuccessfully")
    void newConfigurationEndedSuccessfullyEvent_variousPayloads(Object data, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        // then
        assertNotNull(event, "Factory method must never return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType(), "Event type must be CONFIGURATION_ENDED_SUCCESSFULLY");
        if (data == null) {
            assertNull(event.getData(), "Data should be null when null is supplied");
        } else {
            // reference equality proves that the factory does not copy or transform the payload
            assertSame(data, event.getData(), "The event should store the exact same instance that was passed in");
        }
    }

    /**
     * Ensures that mutable objects are stored by reference and not copied.
     * After the event is created we mutate the inner collection and verify that
     * the event reflects the mutation.
     */
    @Test
    void newConfigurationEndedSuccessfullyEvent_mutableObjectReflectsMutations() {
        // given – a map containing a mutable list
        Map<String, List<Integer>> mutableMap = new HashMap<>();
        mutableMap.put("mutable", new ArrayList<>(Arrays.asList(1, 2, 3)));
        // when – create the event
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(mutableMap);
        // then – the stored data must be the same reference
        assertSame(mutableMap, event.getData(), "The event should store the exact same mutable map instance");
        // mutate the inner list after the event has been created
        mutableMap.get("mutable").add(4);
        // verify that the mutation is visible through the event's data
        @SuppressWarnings("unchecked")
        Map<String, List<Integer>> dataFromEvent = (Map<String, List<Integer>>) event.getData();
        assertEquals(Arrays.asList(1, 2, 3, 4), dataFromEvent.get("mutable"), "Mutations to the original mutable object must be reflected in the event's data");
    }
}
