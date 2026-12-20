package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    // -------------------------------------------------------------------------
    //  Factory method tests – one test per public static factory method
    // -------------------------------------------------------------------------

    @Test
    public void newConfigurationChangeDetectorRunningEvent_withNonNullData() {
        String payload = "running-payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertNotNull("Event must not be null", ev);
        assertEquals("Event type must be CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame("Data must be the same instance passed to factory", payload, ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectorRunningEvent_withNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull("Data should be null when null is supplied", ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectorRegisteredEvent() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectedEvent() {
        Object payload = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void newConfigurationStartedEvent() {
        String payload = "";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void newConfigurationEndedSuccessfullyEvent() {
        // Use a custom data object to ensure any Object works
        class Dummy { @Override public String toString() { return "Dummy"; } }
        Dummy payload = new Dummy();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void newConfigurationEndedWithXMLParsingErrorsEvent() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertNull(ev.getData());
    }

    // -------------------------------------------------------------------------
    //  Getter tests (redundant but explicit)
    // -------------------------------------------------------------------------

    @Test
    public void gettersReturnCorrectValues() {
        String data = "some-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertEquals(data, ev.getData());
    }

    // -------------------------------------------------------------------------
    //  toString() contract tests
    // -------------------------------------------------------------------------

    @Test
    public void toStringContainsEventTypeAndData() {
        String data = "my-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        String str = ev.toString();

        // Basic structural check
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, endsWith("}"));

        // Must contain enum name and data's toString()
        assertThat(str, containsString("eventType=" + ev.getEventType().toString()));
        assertThat(str, containsString("data=" + data));
    }

    @Test
    public void toStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        String str = ev.toString();
        assertThat(str, containsString("data=null"));
    }

    // -------------------------------------------------------------------------
    //  Miscellaneous sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void distinctInstancesAreNotEqualEvenIfContentMatches() {
        String payload = "shared";
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent(payload);
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertNotSame("Two factory calls must yield distinct objects", ev1, ev2);
        // No equals() implementation – default identity equality
        assertFalse("Default equals should be identity based", ev1.equals(ev2));
    }

    @Test
    public void eventTypeEnumValuesAreUnique() {
        // Verify that each enum constant is distinct (sanity check for the enum)
        ConfigurationEvent.EventType[] values = ConfigurationEvent.EventType.values();
        assertEquals("There should be exactly 6 enum constants", 6, values.length);
        // Simple uniqueness test using a Set
        java.util.Set<ConfigurationEvent.EventType> set = new java.util.HashSet<>();
        for (ConfigurationEvent.EventType v : values) {
            assertTrue("Enum constant should be unique", set.add(v));
        }
    }
}
