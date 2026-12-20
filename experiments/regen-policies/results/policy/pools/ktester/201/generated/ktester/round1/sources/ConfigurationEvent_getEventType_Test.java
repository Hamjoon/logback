package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_getEventType_Test {

    /**
     * Supplies all test cases extracted from the JSON specification.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>Factory method name (String)</li>
     *   <li>Data payload (Object – may be {@code null})</li>
     *   <li>Expected {@link ConfigurationEvent.EventType}</li>
     *   <li>Description (String) – used as the test name</li>
     * </ul>
     */
    private static Stream<Arguments> eventTypeProvider() {
        return Stream.of(// -----------------------------------------------------------------
        // Group: ConfigurationEvent.getEventType
        // -----------------------------------------------------------------
        // 1. newConfigurationChangeDetectedEvent(null)
        Arguments.of("newConfigurationChangeDetectedEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTED"), "When a configuration change is detected, the factory method should create an event whose type is CONFIGURATION_CHANGE_DETECTED. The data payload is null."), // 2. newConfigurationChangeDetectorRegisteredEvent("detector-1")
        Arguments.of("newConfigurationChangeDetectorRegisteredEvent", "detector-1", ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTOR_REGISTERED"), "Factory method newConfigurationChangeDetectorRegisteredEvent should produce an event with type CONFIGURATION_CHANGE_DETECTOR_REGISTERED and store the supplied identifier as data."), // 3. newConfigurationChangeDetectorRunningEvent("running")
        Arguments.of("newConfigurationChangeDetectorRunningEvent", "running", ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTOR_RUNNING"), "Factory method newConfigurationChangeDetectorRunningEvent must return an event whose type is CONFIGURATION_CHANGE_DETECTOR_RUNNING."), // 4. newConfigurationEndedSuccessfullyEvent("ok")
        Arguments.of("newConfigurationEndedSuccessfullyEvent", "ok", ConfigurationEvent.EventType.valueOf("CONFIGURATION_ENDED_SUCCESSFULLY"), "When configuration ends successfully, newConfigurationEndedSuccessfullyEvent should create an event with type CONFIGURATION_ENDED_SUCCESSFULLY."), // 5. newConfigurationEndedWithXMLParsingErrorsEvent("error details")
        Arguments.of("newConfigurationEndedWithXMLParsingErrorsEvent", "error details", ConfigurationEvent.EventType.valueOf("CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS"), "If XML parsing errors occur, newConfigurationEndedWithXMLParsingErrorsEvent must return an event with type CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS."), // 6. newConfigurationStartedEvent("start")
        Arguments.of("newConfigurationStartedEvent", "start", ConfigurationEvent.EventType.valueOf("CONFIGURATION_STARTED"), "The start of a configuration should be represented by an event whose type is CONFIGURATION_STARTED."), // 7. newPartialConfigurationEndedSuccessfullyEvent("partial-ok")
        Arguments.of("newPartialConfigurationEndedSuccessfullyEvent", "partial-ok", ConfigurationEvent.EventType.valueOf("PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY"), "A partial configuration that ends successfully must yield an event with type PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY."), // -----------------------------------------------------------------
        // Group: ConfigurationEvent.getEventType - null data for all event types
        // -----------------------------------------------------------------
        // 8. newConfigurationChangeDetectedEvent(null) – repeat for completeness
        Arguments.of("newConfigurationChangeDetectedEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTED"), "Calling newConfigurationChangeDetectedEvent(null) should produce an event whose type is CONFIGURATION_CHANGE_DETECTED even when the payload is null."), // 9. newConfigurationChangeDetectorRegisteredEvent(null)
        Arguments.of("newConfigurationChangeDetectorRegisteredEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTOR_REGISTERED"), "Calling newConfigurationChangeDetectorRegisteredEvent(null) must return an event with type CONFIGURATION_CHANGE_DETECTOR_REGISTERED; the data being null must not affect the event type."), // 10. newConfigurationChangeDetectorRunningEvent(null)
        Arguments.of("newConfigurationChangeDetectorRunningEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_CHANGE_DETECTOR_RUNNING"), "Calling newConfigurationChangeDetectorRunningEvent(null) should yield an event whose type is CONFIGURATION_CHANGE_DETECTOR_RUNNING regardless of a null payload."), // 11. newConfigurationEndedSuccessfullyEvent(null)
        Arguments.of("newConfigurationEndedSuccessfullyEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_ENDED_SUCCESSFULLY"), "Calling newConfigurationEndedSuccessfullyEvent(null) must produce an event of type CONFIGURATION_ENDED_SUCCESSFULLY; null data does not change the type."), // 12. newConfigurationEndedWithXMLParsingErrorsEvent(null)
        Arguments.of("newConfigurationEndedWithXMLParsingErrorsEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS"), "Calling newConfigurationEndedWithXMLParsingErrorsEvent(null) should return an event with type CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS even when no error details are supplied."), // 13. newConfigurationStartedEvent(null)
        Arguments.of("newConfigurationStartedEvent", null, ConfigurationEvent.EventType.valueOf("CONFIGURATION_STARTED"), "Calling newConfigurationStartedEvent(null) must create an event whose type is CONFIGURATION_STARTED irrespective of a null payload."), // 14. newPartialConfigurationEndedSuccessfullyEvent(null)
        Arguments.of("newPartialConfigurationEndedSuccessfullyEvent", null, ConfigurationEvent.EventType.valueOf("PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY"), "Calling newPartialConfigurationEndedSuccessfullyEvent(null) should yield an event of type PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY; the absence of data does not affect the type."));
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationChangeDetectedEvent")
    void getEventType_changeDetected() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationChangeDetectedEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationChangeDetectorRegisteredEvent")
    void getEventType_changeDetectorRegistered() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationChangeDetectorRegisteredEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationChangeDetectorRunningEvent")
    void getEventType_changeDetectorRunning() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationChangeDetectorRunningEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationEndedSuccessfullyEvent")
    void getEventType_endedSuccessfully() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationEndedSuccessfullyEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationEndedWithXMLParsingErrorsEvent")
    void getEventType_endedWithXmlParsingErrors() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationEndedWithXMLParsingErrorsEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newConfigurationStartedEvent")
    void getEventType_started() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newConfigurationStartedEvent");
    }

    @Test
    @DisplayName("getEventType() returns a non‑null value for newPartialConfigurationEndedSuccessfullyEvent")
    void getEventType_partialEndedSuccessfully() {
        Object dummyData = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(dummyData);
        assertNotNull(ev.getEventType(), "Event type should not be null for newPartialConfigurationEndedSuccessfullyEvent");
    }

    /**
     * Parameterized test that invokes each static factory method with the supplied
     * data payload and asserts that the resulting {@link ConfigurationEvent}
     * reports the expected {@link ConfigurationEvent.EventType}.
     *
     * @param factoryMethodName name of the static factory method to invoke
     * @param data               payload passed to the factory method (may be {@code null})
     * @param expected           the {@link ConfigurationEvent.EventType} we expect
     * @param description        human‑readable description of the test case
     */
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("eventTypeProvider")
    void getEventType_returnsExpected(String factoryMethodName, Object data, ConfigurationEvent.EventType expected, String description) throws Exception {
        // Obtain the static factory method via reflection.
        Method factory = ConfigurationEvent.class.getMethod(factoryMethodName, Object.class);
        // Invoke it (static method, hence null as the target instance) with the supplied data.
        ConfigurationEvent event = (ConfigurationEvent) factory.invoke(null, data);
        // Verify that the event type matches the expectation.
        assertEquals(expected, event.getEventType(), () -> String.format("Factory %s with data %s: %s", factoryMethodName, data == null ? "null" : "'" + data + "'", description));
    }
}
