package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;
import java.util.stream.Stream;
import java.util.function.Function;

class ConfigurationEvent_getEventType_Test {

    /**
     * Supplies all combinations of factory method, payload and expected enum constant
     * required by the test cases.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(// configuration‑started with a normal payload
        Arguments.of((Function<Object, ConfigurationEvent>) ConfigurationEvent::newConfigurationStartedEvent, "dummy", ConfigurationEvent.EventType.CONFIGURATION_STARTED, "When a configuration‑started event is created via newConfigurationStartedEvent, getEventType() must return CONFIGURATION_STARTED."), // configuration‑started with a null payload
        Arguments.of((Function<Object, ConfigurationEvent>) ConfigurationEvent::newConfigurationStartedEvent, null, ConfigurationEvent.EventType.CONFIGURATION_STARTED, "Even if the payload (data) is null, the factory method newConfigurationStartedEvent must still set the correct EventType."), // configuration‑started with a Date payload
        Arguments.of((Function<Object, ConfigurationEvent>) ConfigurationEvent::newConfigurationStartedEvent, new Date(), ConfigurationEvent.EventType.CONFIGURATION_STARTED, "Using a non‑String, non‑null payload (Date instance) for newConfigurationStartedEvent must still return CONFIGURATION_STARTED."), // configuration‑ended with a normal payload
        Arguments.of((Function<Object, ConfigurationEvent>) ConfigurationEvent::newConfigurationEndedEvent, "dummy", ConfigurationEvent.EventType.CONFIGURATION_ENDED, "When a configuration‑ended event is created via newConfigurationEndedEvent, getEventType() must return CONFIGURATION_ENDED."));
    }

//     @Test
//     void getEventType_returnsConfigurationChangeDetected() {
//         // given
//         Object data = new Object();
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
//         // when
//         ConfigurationEvent.EventType result = event.getEventType();
//         // then
//         assertEquals(ConfigurationEvent.EventType.CONFIGURATION_CHANGE_DETECTED, result, "Event type should be CONFIGURATION_CHANGE_DETECTED");
//     }

//     @Test
//     void getEventType_returnsConfigurationChangeDetectorRegistered() {
//         // given
//         Object data = new Object();
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
//         // when
//         ConfigurationEvent.EventType result = event.getEventType();
//         // then
//         assertEquals(ConfigurationEvent.EventType.CONFIGURATION_CHANGE_DETECTOR_REGISTERED, result, "Event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED");
//     }

//     @Test
//     void getEventType_returnsConfigurationChangeDetectorRunning() {
//         // given
//         Object data = new Object();
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
//         // when
//         ConfigurationEvent.EventType result = event.getEventType();
//         // then
//         assertEquals(ConfigurationEvent.EventType.CONFIGURATION_CHANGE_DETECTOR_RUNNING, result, "Event type should be CONFIGURATION_CHANGE_DETECTOR_RUNNING");
//     }

    @Test
    void getEventType_returnsConfigurationEnded() {
        // given
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(data);
        // when
        ConfigurationEvent.EventType result = event.getEventType();
        // then
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, result, "Event type should be CONFIGURATION_ENDED");
    }

    @Test
    void getEventType_returnsConfigurationStarted() {
        // given
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        // when
        ConfigurationEvent.EventType result = event.getEventType();
        // then
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, result, "Event type should be CONFIGURATION_STARTED");
    }

    /**
     * Parameterized test that creates a {@link ConfigurationEvent} using the supplied factory
     * function, then asserts that {@link ConfigurationEvent#getEventType()} returns the
     * expected {@link ConfigurationEvent.EventType}.
     *
     * @param factory      a lambda that invokes one of the static factory methods
     * @param data         the payload passed to the factory method
     * @param expectedType the enum constant we expect {@code getEventType()} to return
     * @param description  a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("eventProvider")
    void getEventType_returnsExpectedType(Function<Object, ConfigurationEvent> factory, Object data, ConfigurationEvent.EventType expectedType, String description) {
        // given
        ConfigurationEvent event = factory.apply(data);
        // when
        ConfigurationEvent.EventType result = event.getEventType();
        // then
        assertEquals(expectedType, result, () -> "Event type should be " + expectedType + " for payload: " + data);
    }

    /**
     * Verifies that invoking {@link ConfigurationEvent#getEventType()} on a {@code null}
     * reference throws a {@link NullPointerException}.
     */
    @Test
    void getEventType_nullReference_throwsNPE() {
        ConfigurationEvent nullEvent = null;
        assertThrows(NullPointerException.class, () -> nullEvent.getEventType(), "Calling getEventType() on a null reference should throw NullPointerException");
    }
}