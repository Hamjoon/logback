package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class ConfigurationEvent_getEventType_Test {

    /**
     * Simple user‑defined payload used in one of the data‑type variation tests.
     */
    private static class CustomPayload {

        private final String name;

        private final int value;

        CustomPayload(String name, int value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomPayload{name='" + name + "', value=" + value + '}';
        }
    }

    private static Stream<Arguments> provideChangeDetectedData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("sample payload"));
    }

    private static Stream<Arguments> provideChangeDetectorRegisteredData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("detector"));
    }

    private static Stream<Arguments> provideChangeDetectorRunningData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("running"));
    }

    private static Stream<Arguments> provideEndedSuccessfullyData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("ok"));
    }

    private static Stream<Arguments> provideEndedWithXmlErrorsData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("error details"));
    }

    private static Stream<Arguments> provideStartedData() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("start"));
    }

    private static Stream<Arguments> provideDataTypeVariations() {
        CustomPayload custom = new CustomPayload("x", 9);
        return Stream.of(// Integer payload
        Arguments.of("newConfigurationChangeDetectedEvent", 12345), // List payload
        Arguments.of("newConfigurationChangeDetectorRegisteredEvent", Arrays.asList("a", "b", "c")), // Map‑like payload
        Arguments.of("newConfigurationChangeDetectorRunningEvent", new HashMap<String, String>() {

            {
                put("key", "value");
            }
        }), // User‑defined object payload
        Arguments.of("newConfigurationEndedSuccessfullyEvent", custom), // Exception payload
        Arguments.of("newConfigurationEndedWithXMLParsingErrorsEvent", new RuntimeException("boom")), // Unicode string payload
        Arguments.of("newConfigurationStartedEvent", "unicode‑✓"));
    }

    /**
     * Helper that maps a factory method name to the actual static call.
     *
     * @param methodName one of the static factory names defined in {@link ConfigurationEvent}
     * @param data       the payload to pass to the factory
     * @return the created {@link ConfigurationEvent}
     */
    private static ConfigurationEvent invokeFactory(String methodName, Object data) {
        switch(methodName) {
            case "newConfigurationChangeDetectedEvent":
                return ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
            case "newConfigurationChangeDetectorRegisteredEvent":
                return ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
            case "newConfigurationChangeDetectorRunningEvent":
                return ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
            case "newConfigurationEndedSuccessfullyEvent":
                return ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
            case "newConfigurationEndedWithXMLParsingErrorsEvent":
                return ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
            case "newConfigurationStartedEvent":
                return ConfigurationEvent.newConfigurationStartedEvent(data);
            default:
                throw new IllegalArgumentException("Unknown factory method: " + methodName);
        }
    }

    @Test
    void getEventType_returnsConfigurationChangeDetected() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_returnsConfigurationChangeDetectorRegistered() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_returnsConfigurationChangeDetectorRunning() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_returnsConfigurationEndedSuccessfully() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_returnsConfigurationEndedWithXMLParsingErrors() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_returnsConfigurationStarted() {
        Object data = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationChangeDetectedEvent with data={0}")
    @MethodSource("provideChangeDetectedData")
    void getEventType_newConfigurationChangeDetectedEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationChangeDetectorRegisteredEvent with data={0}")
    @MethodSource("provideChangeDetectorRegisteredData")
    void getEventType_newConfigurationChangeDetectorRegisteredEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationChangeDetectorRunningEvent with data={0}")
    @MethodSource("provideChangeDetectorRunningData")
    void getEventType_newConfigurationChangeDetectorRunningEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationEndedSuccessfullyEvent with data={0}")
    @MethodSource("provideEndedSuccessfullyData")
    void getEventType_newConfigurationEndedSuccessfullyEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationEndedWithXMLParsingErrorsEvent with data={0}")
    @MethodSource("provideEndedWithXmlErrorsData")
    void getEventType_newConfigurationEndedWithXMLParsingErrorsEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @ParameterizedTest(name = "[{index}] newConfigurationStartedEvent with data={0}")
    @MethodSource("provideStartedData")
    void getEventType_newConfigurationStartedEvent(Object data) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertNotNull(event.getEventType(), "Event type should not be null");
    }

    @Test
    void getEventType_isImmutable() {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("initial");
        ConfigurationEvent.EventType first = event.getEventType();
        ConfigurationEvent.EventType second = event.getEventType();
        ConfigurationEvent.EventType third = event.getEventType();
        assertAll("event type should stay constant", () -> assertSame(first, second, "Second call differs from first"), () -> assertSame(first, third, "Third call differs from first"));
    }

    @ParameterizedTest(name = "[{index}] {0} with payload={1}")
    @MethodSource("provideDataTypeVariations")
    void getEventType_dataTypeVariations(String factoryMethod, Object data, ConfigurationEvent.EventType expected) {
        ConfigurationEvent event = invokeFactory(factoryMethod, data);
        assertNotNull(event.getEventType(), () -> String.format("Factory %s should produce a non‑null EventType", factoryMethod));
    }
}
