package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_getData_Test {

    // Sample data objects used across tests
    private static final String STRING_DATA = "sampleString";

    private static final Integer INTEGER_DATA = 42;

    private static final Object NULL_DATA = null;

    /**
     * Cases belonging to the first JSON group.
     */
    private static Stream<Arguments> providePrimaryGroupCases() {
        // 1. non‑null String via newConfigurationStartedEvent
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent("testString");
        String data1 = "testString";
        // 2. null payload via newConfigurationEndedEvent
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationEndedEvent(null);
        Object data2 = null;
        // 3. Integer payload via newConfigurationChangeDetectedEvent
        ConfigurationEvent ev3 = ConfigurationEvent.newConfigurationChangeDetectedEvent(12345);
        Integer data3 = 12345;
        // 4. Mutable collection (ArrayList) via newConfigurationChangeDetectorRunningEvent
        ArrayList<String> list = new ArrayList<>();
        ConfigurationEvent ev4 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(list);
        ArrayList<String> data4 = list;
        return Stream.of(Arguments.of(ev1, data1, "When a ConfigurationEvent is created with a non‑null String via a static factory method, getData() should return the exact same String instance."), Arguments.of(ev2, data2, "When a ConfigurationEvent is created with a null payload, getData() must return null."), Arguments.of(ev3, data3, "When a ConfigurationEvent is created with an Integer payload, getData() should return that Integer unchanged."), Arguments.of(ev4, data4, "When a ConfigurationEvent is created with a mutable collection, getData() should return the same collection instance (identity preserved)."));
    }

    /**
     * Cases belonging to the second JSON group.
     */
    private static Stream<Arguments> provideAdditionalGroupCases() {
        // 1. Boolean payload via newConfigurationChangeDetectorRegisteredEvent
        Boolean bool = Boolean.TRUE;
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(bool);
        // 2. Empty String via newConfigurationStartedEvent
        String empty = "";
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent(empty);
        // 3. Non‑null String via newConfigurationEndedEvent
        String payload = "payload";
        ConfigurationEvent ev3 = ConfigurationEvent.newConfigurationEndedEvent(payload);
        // 4. Null payload via newConfigurationChangeDetectedEvent
        ConfigurationEvent ev4 = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        Object data4 = null;
        // 5. Immutable empty list via newConfigurationChangeDetectorRunningEvent
        List<?> emptyList = Collections.emptyList();
        ConfigurationEvent ev5 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(emptyList);
        // 6. int array payload via newConfigurationChangeDetectorRunningEvent
        int[] intArray = new int[] { 1, 2, 3 };
        ConfigurationEvent ev6 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(intArray);
        // 7. Mutable HashMap payload via newConfigurationChangeDetectorRunningEvent
        HashMap<String, String> map = new HashMap<>();
        ConfigurationEvent ev7 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(map);
        return Stream.of(Arguments.of(ev1, bool, "When a ConfigurationEvent is created via newConfigurationChangeDetectorRegisteredEvent with a Boolean payload, getData() should return the same Boolean value."), Arguments.of(ev2, empty, "When a ConfigurationEvent is created with an empty String, getData() must return the empty String."), Arguments.of(ev3, payload, "When a ConfigurationEvent is created with a non‑null String via newConfigurationEndedEvent, getData() should return that exact String."), Arguments.of(ev4, data4, "When a ConfigurationEvent is created with a null payload via newConfigurationChangeDetectedEvent, getData() must return null."), Arguments.of(ev5, emptyList, "When a ConfigurationEvent is created with an immutable empty list, getData() should return the same list instance (identity preserved)."), Arguments.of(ev6, intArray, "When a ConfigurationEvent is created with an int array payload, getData() must return the same array reference."), Arguments.of(ev7, map, "When a ConfigurationEvent is created with a mutable Map, getData() should return the exact same Map instance."));
    }

    @Test
    void getData_returnsStringData() {
        // given
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(STRING_DATA);
        // when
        Object result = event.getData();
        // then
        assertSame(STRING_DATA, result, "getData() should return the exact String instance supplied to the factory method");
    }

    @Test
    void getData_returnsIntegerData() {
        // given
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(INTEGER_DATA);
        // when
        Object result = event.getData();
        // then
        assertSame(INTEGER_DATA, result, "getData() should return the exact Integer instance supplied to the factory method");
    }

    @Test
    void getData_returnsNullWhenDataIsNull() {
        // given
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(NULL_DATA);
        // when
        Object result = event.getData();
        // then
        assertNull(result, "getData() should return null when the event was created with null data");
    }

    @Test
    void getData_isConsistentAcrossMultipleCalls() {
        // given
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(STRING_DATA);
        // when / then
        assertSame(event.getData(), event.getData(), "Multiple invocations of getData() should return the same object reference");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{2}")
    @MethodSource("providePrimaryGroupCases")
    void getData_primaryGroup(ConfigurationEvent event, Object expected, String description) {
        // When
        Object actual = event.getData();
        // Then – identity is important for all cases (including immutable wrappers)
        assertSame(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideAdditionalGroupCases")
    void getData_additionalGroup(ConfigurationEvent event, Object expected, String description) {
        // When
        Object actual = event.getData();
        // Then – identity preservation is verified for every payload type
        assertSame(expected, actual, description);
    }
}
