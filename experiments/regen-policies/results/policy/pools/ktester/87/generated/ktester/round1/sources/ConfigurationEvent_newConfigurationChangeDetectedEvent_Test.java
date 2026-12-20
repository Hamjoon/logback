package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class ConfigurationEvent_newConfigurationChangeDetectedEvent_Test {

    /**
     * Supplies the different input objects described in the JSON test cases.
     *
     * @return a stream of arguments: the data object and a human‑readable description
     */
    private static Stream<Arguments> provideDataForChangeDetectedEvent() {
        // 1. null data
        Object nullData = null;
        // 2. simple String
        String stringData = "simple string";
        // 3. Integer (autoboxed)
        // within Integer cache range, identity is preserved
        Integer integerData = 123;
        // 4. mutable Date (epoch)
        Date dateData = new Date(0L);
        // 5. singleton List
        List<String> listData = Collections.singletonList("elem");
        // 6. Map with two entries
        Map<String, Integer> mapData = new HashMap<String, Integer>() {

            {
                put("a", 1);
                put("b", 2);
            }
        };
        // 7. generic Object instance
        Object genericObject = new Object();
        return Stream.of(Arguments.of(nullData, "null data"), Arguments.of(stringData, "plain String"), Arguments.of(integerData, "Integer 123"), Arguments.of(dateData, "Date representing epoch"), Arguments.of(listData, "singleton List containing \"elem\""), Arguments.of(mapData, "Map with entries {a=1, b=2}"), Arguments.of(genericObject, "generic Object instance"));
    }

    @Test
    @DisplayName("newConfigurationChangeDetectedEvent returns event with correct type and data (non‑null)")
    void shouldCreateEventWithCorrectTypeAndNonNullData() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // then
        assertNotNull(event, "The factory method must not return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        assertSame(expectedData, event.getData(), "Event data must be the same instance that was supplied");
    }

    @Test
    @DisplayName("newConfigurationChangeDetectedEvent returns event with correct type and null data")
    void shouldCreateEventWithCorrectTypeAndNullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // then
        assertNotNull(event, "The factory method must not return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        assertNull(event.getData(), "Event data should be null when null is supplied");
    }

    /**
     * Parameterised test that covers all JSON‑specified scenarios:
     * <ul>
     *   <li>null data</li>
     *   <li>a plain String</li>
     *   <li>an Integer (autoboxed)</li>
     *   <li>a mutable {@link Date}</li>
     *   <li>a singleton {@link List}</li>
     *   <li>a {@link Map} with several entries</li>
     *   <li>a generic {@link Object}</li>
     * </ul>
     *
     * For each input we verify:
     * <ol>
     *   <li>The returned {@link ConfigurationEvent} is not {@code null}.</li>
     *   <li>The {@code eventType} is {@link ConfigurationEvent.EventType#CHANGE_DETECTED}.</li>
     *   <li>The {@code data} reference stored in the event is exactly the same
     *       instance that was supplied to the factory method (identity check).</li>
     * </ol>
     *
     * @param data        the object to pass to the factory method
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideDataForChangeDetectedEvent")
    void shouldCreateEventWithCorrectTypeAndData(Object data, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        // then
        assertNotNull(event, "Factory must never return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        // Identity check – works for null as well
        assertSame(data, event.getData(), "The event must store the exact same data instance that was supplied");
    }
}
