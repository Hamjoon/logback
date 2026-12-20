package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ConfigurationEvent}.
 *
 * <p>All public factory methods, accessors and {@code toString()} are exercised.
 * The tests deliberately avoid any external dependencies except JUnit and Hamcrest,
 * as required by the task description.</p>
 */
public class ConfigurationEventTest {

    // -------------------------------------------------------------------------
    // Helper class used as a non‑trivial data payload
    // -------------------------------------------------------------------------
    private static final class DummyPayload {
        private final String name;
        private final int id;

        DummyPayload(String name, int id) {
            this.name = name;
            this.id = id;
        }

        @Override
        public String toString() {
            return "DummyPayload{name='" + name + "', id=" + id + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DummyPayload)) return false;
            DummyPayload that = (DummyPayload) o;
            return id == that.id && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return 31 * name.hashCode() + id;
        }
    }

    // -------------------------------------------------------------------------
    // Tests for factory methods – each should set the correct EventType
    // -------------------------------------------------------------------------

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        Object data = "running-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        Object data = Integer.valueOf(42);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        DummyPayload payload = new DummyPayload("payload", 7);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent() {
        String data = "partial-end";
        ConfigurationEvent ev = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(data);
        assertEquals(EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        Object data = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        assertEquals(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        String data = "<xml>bad</xml>";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame(data, ev.getData());
    }

    // -------------------------------------------------------------------------
    // Tests for getters – they must return the exact objects given to the factory
    // -------------------------------------------------------------------------

    @Test
    public void testGettersReturnExactValues() {
        DummyPayload payload = new DummyPayload("test", 99);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    // -------------------------------------------------------------------------
    // Tests for toString – verify format and inclusion of both fields
    // -------------------------------------------------------------------------

    @Test
    public void testToStringContainsEventTypeAndData() {
        String data = "some-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(data);
        String str = ev.toString();

        // Expected pattern: ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=some-data}
        assertThat(str, Matchers.startsWith("ConfigurationEvent{"));
        assertThat(str, Matchers.containsString("eventType=" + EventType.CONFIGURATION_STARTED));
        assertThat(str, Matchers.containsString("data=" + data));
        assertThat(str, Matchers.endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String str = ev.toString();
        assertThat(str, Matchers.containsString("data=null"));
    }

    @Test
    public void testToStringReflectsCustomDataToString() {
        DummyPayload payload = new DummyPayload("custom", 123);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        String str = ev.toString();
        // The custom payload's toString should appear verbatim inside the event's toString
        assertThat(str, Matchers.containsString(payload.toString()));
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks on the enum values themselves
    // -------------------------------------------------------------------------

    @Test
    public void testAllEventTypesAreDistinct() {
        EventType[] values = EventType.values();
        assertEquals(7, values.length);
        // Simple distinctness check – each enum constant's name should be unique
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                assertNotEquals("Enum constants must be distinct", values[i], values[j]);
            }
        }
    }

    @Test
    public void testEnumNamesMatchFactoryMethods() {
        // Verify that the enum constant names correspond to the factory method naming conventions
        assertEquals("CHANGE_DETECTOR_RUNNING", EventType.CHANGE_DETECTOR_RUNNING.name());
        assertEquals("CHANGE_DETECTOR_REGISTERED", EventType.CHANGE_DETECTOR_REGISTERED.name());
        assertEquals("CHANGE_DETECTED", EventType.CHANGE_DETECTED.name());
        assertEquals("CONFIGURATION_STARTED", EventType.CONFIGURATION_STARTED.name());
        assertEquals("PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY", EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY.name());
        assertEquals("CONFIGURATION_ENDED_SUCCESSFULLY", EventType.CONFIGURATION_ENDED_SUCCESSFULLY.name());
        assertEquals("CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS", EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS.name());
    }
}
