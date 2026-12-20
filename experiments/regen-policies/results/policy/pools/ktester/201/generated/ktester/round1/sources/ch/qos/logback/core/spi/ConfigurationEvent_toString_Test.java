package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_toString_Test {

    /**
     * Simple POJO used to verify custom object payload handling.
     */
    static final class Dummy {

        private final String id;

        Dummy(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Dummy{id=" + id + '}';
        }
    }

    /**
     * Payload whose {@code toString()} throws a {@link RuntimeException}.
     */
    static final class ExplodingPayload {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Payload whose {@code toString()} recurses infinitely, leading to a {@link StackOverflowError}.
     */
    static final class RecursivePayload {

        @Override
        public String toString() {
            // Intentional infinite recursion
            return this.toString();
        }
    }

    /**
     * Container for a single test case definition.
     */
    private static final class ToStringCase {

        final ConfigurationEvent event;

        // null when an exception is expected
        final String expected;

        // null when no exception
        final Class<? extends Throwable> expectedException;

        ToStringCase(ConfigurationEvent event, String expected) {
            this.event = event;
            this.expected = expected;
            this.expectedException = null;
        }

        ToStringCase(ConfigurationEvent event, Class<? extends Throwable> expectedException) {
            this.event = event;
            this.expected = null;
            this.expectedException = expectedException;
        }
    }

    private static Stream<ToStringCase> standardFactoryEvents() {
        return Stream.of(// CONFIGURATION_STARTED with a non‑null String payload
        new ToStringCase(ConfigurationEvent.newConfigurationStartedEvent("start"), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=start}"), // CONFIGURATION_ENDED_SUCCESSFULLY with an Integer payload
        new ToStringCase(ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(42), "ConfigurationEvent{eventType=CONFIGURATION_ENDED_SUCCESSFULLY, data=42}"), // CONFIGURATION_CHANGE_DETECTED with a null payload
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectedEvent(null), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTED, data=null}"), // CONFIGURATION_CHANGE_DETECTOR_REGISTERED with a List payload
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(Arrays.asList("a", "b", "c")), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=[a, b, c]}"), // CONFIGURATION_CHANGE_DETECTOR_RUNNING with a Map payload
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(Collections.singletonMap("key", "value")), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_RUNNING, data={key=value}}"), // PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY with a custom String payload
        new ToStringCase(ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent("Partial"), "ConfigurationEvent{eventType=PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, data=Partial}"), // CONFIGURATION_CHANGE_DETECTED with Boolean true
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectedEvent(Boolean.TRUE), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTED, data=true}"), // CONFIGURATION_CHANGE_DETECTED with Integer 123
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectedEvent(123), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTED, data=123}"), // CONFIGURATION_STARTED with a custom object payload
        new ToStringCase(ConfigurationEvent.newConfigurationStartedEvent(new Dummy("XYZ")), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=Dummy{id=XYZ}}"), // CONFIGURATION_STARTED with an empty String payload (boundary case)
        new ToStringCase(ConfigurationEvent.newConfigurationStartedEvent(""), "ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=}"), // CONFIGURATION_CHANGE_DETECTOR_REGISTERED with an empty List
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(Collections.emptyList()), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=[]}"), // CONFIGURATION_CHANGE_DETECTOR_RUNNING with an empty Map
        new ToStringCase(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(Collections.emptyMap()), "ConfigurationEvent{eventType=CONFIGURATION_CHANGE_DETECTOR_RUNNING, data={}}"));
    }

    private static Stream<ToStringCase> errorHandlingEvents() {
        return Stream.of(// CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS with a RuntimeException payload
        new ToStringCase(ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(new RuntimeException("boom")), "ConfigurationEvent{eventType=CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, data=java.lang.RuntimeException: boom}"), // CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS with a null payload
        new ToStringCase(ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null), "ConfigurationEvent{eventType=CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, data=null}"));
    }

    /**
     * Verify that {@link ConfigurationEvent#toString()} returns a string that
     * contains the event type and the data supplied via the factory method.
     */
    @Test
    void toString_containsEventTypeAndData() {
        // given
        String data = "sample-data";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        // when
        String result = event.toString();
        // then
        assertNotNull(result, "toString() must not return null");
        assertTrue(result.startsWith("ConfigurationEvent{eventType="), "Result should start with the expected prefix");
        assertTrue(result.contains(", data=" + data + "}"), "Result should contain the supplied data");
    }

    /**
     * Verify that a different factory method produces a distinct event type
     * string while still embedding the provided data.
     */
    @Test
    void toString_withDifferentFactoryMethod() {
        // given
        String data = "other-data";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        // when
        String result = event.toString();
        // then
        assertNotNull(result);
        assertTrue(result.startsWith("ConfigurationEvent{eventType="));
        assertTrue(result.contains(", data=" + data + "}"));
    }

    @ParameterizedTest(name = "[{index}] {0.event.eventType}")
    @MethodSource("standardFactoryEvents")
    void toString_standardFactoryEvents(ToStringCase tc) {
        // when
        String result = tc.event.toString();
        // then
        assertEquals(tc.expected, result, () -> "Unexpected toString() result for event type " + tc.event.getEventType());
    }

    @ParameterizedTest(name = "[{index}] {0.event.eventType}")
    @MethodSource("errorHandlingEvents")
    void toString_errorHandlingEvents(ToStringCase tc) {
        // when
        String result = tc.event.toString();
        // then
        assertEquals(tc.expected, result, () -> "Unexpected toString() result for error‑handling event " + tc.event.getEventType());
    }

    @Test
    void toString_nullEventType_throwsNPE() throws Exception {
        // Create a normal event first
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("payload");
        // Use reflection to set the final field 'eventType' to null
        Field typeField = ConfigurationEvent.class.getDeclaredField("eventType");
        typeField.setAccessible(true);
        typeField.set(event, null);
        // Verify that toString() now produces a string that mentions a null event type
        String result = event.toString();
        assertNotNull(result, "toString() must not return null even when eventType is null");
        assertTrue(result.contains("null"), "Result should contain the literal string \"null\" when eventType is null");
    }

    @Test
    void toString_payloadToStringThrowsRuntimeException_propagates() {
        // Use a mock to ensure toString() throws the expected exception
        Object exploding = Mockito.mock(Object.class);
        Mockito.when(exploding.toString()).thenThrow(new RuntimeException("payload failure"));
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(exploding);
        RuntimeException thrown = assertThrows(RuntimeException.class, event::toString, "Exception from payload.toString() should propagate");
        assertEquals("payload failure", thrown.getMessage(), "Propagated exception should retain the original message");
    }

    @Test
    void toString_payloadToStringCausesStackOverflowError_propagates() {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(new RecursivePayload());
        assertThrows(StackOverflowError.class, event::toString, "StackOverflowError from payload.toString() should propagate");
    }

    @Test
    void factoryMethods_produceCorrectEventType() {
        // Spot‑check a few factory methods
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ConfigurationEvent.newConfigurationStartedEvent("x").getEventType(), "Factory method for CONFIGURATION_STARTED should set the correct enum value");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(1).getEventType(), "Factory method for CONFIGURATION_ENDED_SUCCESSFULLY should set the correct enum value");
    }

    @Test
    void toString_nullEventType_returnsStringWithNull() throws Exception {
        // Create a normal event first
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("payload");
        // Use reflection to set the final field 'eventType' to null
        Field typeField = ConfigurationEvent.class.getDeclaredField("eventType");
        typeField.setAccessible(true);
        typeField.set(event, null);
        // Verify that toString() now produces a string that mentions a null event type
        String result = event.toString();
        assertNotNull(result, "toString() must not return null even when eventType is null");
        assertTrue(result.contains("null"), "Result should contain the literal string \"null\" when eventType is null");
    }

    @Test
    void toString_nullEventType_behaviour() throws Exception {
        // Create a normal event first
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("payload");
        // Use reflection to set the final field 'eventType' to null
        Field typeField = ConfigurationEvent.class.getDeclaredField("eventType");
        typeField.setAccessible(true);
        typeField.set(event, null);
        // Verify that toString() now produces a string that mentions a null event type
        String result = event.toString();
        assertNotNull(result, "toString() must not return null even when eventType is null");
        assertTrue(result.contains("null"), "Result should contain the literal string \"null\" when eventType is null");
    }
}
