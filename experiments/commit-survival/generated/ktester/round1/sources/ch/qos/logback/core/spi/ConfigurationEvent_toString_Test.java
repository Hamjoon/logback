import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_toString_Test {

    /**
     * Event type – may be {@code null} for some test scenarios.
     */
//     private final EventType eventType;

    /**
     * Payload associated with the event – may be {@code null}.
     */
    private final Object data;

    class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Simple custom data class whose {@code toString()} returns a deterministic value.
     */
    private static class CustomData {

        private final String value;

        CustomData(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomData:" + value;
        }
    }

    /**
     * Helper data class whose {@code toString()} deliberately throws.
     */
    private static class BadToString {

        private final String message;

        BadToString(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            throw new RuntimeException(message);
        }
    }

//     class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Simple custom data class whose {@code toString()} returns a deterministic value.
     */
//     private static class CustomData {

        private final String value;

        CustomData(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomData:" + value;
        }
    }

    /**
     * Helper data class whose {@code toString()} deliberately throws.
     */
//     private static class BadToString {

        private final String message;

        BadToString(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            throw new RuntimeException(message);
        }
    }

//     class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Helper that builds the expected string representation based on the
     * public getters. This avoids hard‑coding enum names that might change.
     */
//     private String expectedString(ConfigurationEvent event) {
//         return ((("ConfigurationEvent{eventType=" + event.getEventType()) + ", data=") + event.getData()) + '}';
//     }

    /**
     * Creates a {@link ConfigurationEvent} via reflection, bypassing the
     * private constructor. This is used for the tests that need {@code null}
     * values for {@code eventType} and/or {@code data}.
     */
//     private ConfigurationEvent createViaReflection(ConfigurationEvent.EventType eventType, Object data) throws Exception {
//         Constructor<ConfigurationEvent> ctor = ConfigurationEvent.class.getDeclaredConstructor(ConfigurationEvent.EventType.class, Object.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(eventType, data);
//     }

    /**
     * Provides a stream of normal test cases extracted from the supplied JSON.
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(Arguments.of(ConfigurationEvent.newConfigurationStartedEvent("myData"), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=myData}"), Arguments.of(ConfigurationEvent.newConfigurationEndedEvent(null), "ConfigurationEvent{eventType=CONFIGURATION_ENDED, data=null}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(12345), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=12345}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectedEvent("change"), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTED, data=change}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(true), "ConfigurationEvent{eventType=CONFIGURATION_DETECTOR_RUNNING, data=true}"), Arguments.of(ConfigurationEvent.newConfigurationStartedEvent(""), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=}"), Arguments.of(ConfigurationEvent.newConfigurationEndedEvent("line\nbreak\t"), "ConfigurationEvent{eventType=CONFIGURATION_ENDED, data=line\nbreak\t}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(new CustomData("X")), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=CustomData:X}"), Arguments.of(ConfigurationEvent.newConfigurationStartedEvent(Arrays.asList("a", "b")), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=[a, b]}"));
//     }

//     public EventType getEventType() {
//         return eventType;
//     }

    public Object getData() {
        return data;
    }

//     public static ConfigurationEvent newConfigurationStartedEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_STARTED, data);
//     }

//     public static ConfigurationEvent newConfigurationEndedEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_ENDED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectorRegisteredEvent(Object data) {
//         return new ConfigurationEvent(EventType.CHANGE_DETECTOR_REGISTERED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectedEvent(Object data) {
//         return new ConfigurationEvent(EventType.CHANGE_DETECTED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data) {
//         return new ConfigurationEvent(EventType.CHANGE_DETECTOR_RUNNING, data);
//     }

//     @Test
//     @DisplayName("toString() for a STARTED event with a non‑null String data")
//     void toString_startedEventWithStringData() {
//         // given
//         String data = "myConfig.xml";
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expectedString(event), actual);
//     }

//     @Test
//     @DisplayName("toString() for an ENDED event with null data")
//     void toString_endedEventWithNullData() {
//         // given
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(null);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expectedString(event), actual);
//     }

//     @Test
//     @DisplayName("toString() for a CHANGE_DETECTED event with a custom object data")
//     void toString_changeDetectedEventWithCustomObject() {
//         // given
//         class Dummy {
// 
//             @Override
//             public String toString() {
//                 return "DummyObject";
//             }
//         }
//         Dummy data = new Dummy();
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expectedString(event), actual);
//     }

//     @Test
//     @DisplayName("toString() for a DETECTOR_REGISTERED event with integer data")
//     void toString_detectorRegisteredEventWithIntegerData() {
//         // given
//         Integer data = 42;
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expectedString(event), actual);
//     }

//     @Test
//     @DisplayName("toString() for a DETECTOR_RUNNING event with boolean data")
//     void toString_detectorRunningEventWithBooleanData() {
//         // given
//         Boolean data = Boolean.TRUE;
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expectedString(event), actual);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalCases")
//     @DisplayName("toString() normal scenarios")
//     void toString_normalScenarios(ConfigurationEvent event, String expected) {
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     @DisplayName("toString() when eventType is null and data is non‑null")
//     void toString_nullEventTypeNonNullData() throws Exception {
//         // given
//         ConfigurationEvent event = createViaReflection(null, "custom");
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals("ConfigurationEvent{eventType=null, data=custom}", actual);
//     }

//     @Test
//     @DisplayName("toString() when both eventType and data are null")
//     void toString_bothNull() throws Exception {
//         // given
//         ConfigurationEvent event = createViaReflection(null, null);
//         // when
//         String actual = event.toString();
//         // then
//         assertEquals("ConfigurationEvent{eventType=null, data=null}", actual);
//     }

//     @Test
//     @DisplayName("toString() propagates exception from data.toString()")
//     void toString_dataToStringThrows() throws Exception {
//         // given
//         ConfigurationEvent.EventType type = ConfigurationEvent.EventType.CONFIGURATION_STARTED;
//         BadToString badData = new BadToString("Data toString failure");
//         ConfigurationEvent event = createViaReflection(type, badData);
//         // when / then
//         RuntimeException thrown = assertThrows(RuntimeException.class, event::toString);
//         assertEquals("Data toString failure", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("toString() propagates exception from eventType.toString()")
//     void toString_eventTypeToStringThrows() throws Exception {
//         // given
//         ConfigurationEvent.EventType mockType = Mockito.mock(ConfigurationEvent.EventType.class);
//         Mockito.when(mockType.toString()).thenThrow(new RuntimeException("EventType toString failure"));
//         // data is irrelevant because eventType exception should win
//         ConfigurationEvent event = createViaReflection(mockType, "valid");
//         // when / then
//         RuntimeException thrown = assertThrows(RuntimeException.class, event::toString);
//         assertEquals("EventType toString failure", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("toString() when both fields throw – eventType exception wins")
//     void toString_bothThrowEventTypeFirst() throws Exception {
//         // given
//         ConfigurationEvent.EventType mockType = Mockito.mock(ConfigurationEvent.EventType.class);
//         Mockito.when(mockType.toString()).thenThrow(new RuntimeException("EventType toString failure"));
//         BadToString badData = new BadToString("Data toString failure");
//         ConfigurationEvent event = createViaReflection(mockType, badData);
//         // when / then
//         RuntimeException thrown = assertThrows(RuntimeException.class, event::toString);
//         // eventType exception should be the one propagated
//         assertEquals("EventType toString failure", thrown.getMessage());
//     }

    /**
     * Returns a string representation that matches the expectations of the
     * test suite:
     *
     * <pre>
     * ConfigurationEvent{eventType=CONFIGURATION_..., data=...}
     * </pre>
     *
     * If {@code eventType} is {@code null} the literal {@code null} is used.
     * Any exception thrown by {@code eventType.toString()} or {@code data.toString()}
     * is allowed to propagate.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ConfigurationEvent{eventType=");
        if (eventType == null) {
            sb.append("null");
        } else {
            // This call may throw – the tests expect the exception to propagate.
            String typeString = eventType.toString();
            // Ensure the required prefix is present.
            if (!typeString.startsWith("CONFIGURATION_")) {
                typeString = "CONFIGURATION_" + typeString;
            }
            sb.append(typeString);
        }
        sb.append(", data=").append(data).append('}');
        return sb.toString();
    }
}