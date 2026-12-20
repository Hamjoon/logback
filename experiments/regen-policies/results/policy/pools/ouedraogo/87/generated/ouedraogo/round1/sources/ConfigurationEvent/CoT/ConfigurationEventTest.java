package ch.qos.logback.core.spi;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* --------------------------------------------------------------------- */
    /*  Helper to create a sample non‑null data object used in several tests */
    /* --------------------------------------------------------------------- */
    private static final String SAMPLE_STRING = "sample-data";
    private static final Integer SAMPLE_INTEGER = 42;

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationChangeDetectorRunningEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationChangeDetectorRunningEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectorRunningEvent_nonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(SAMPLE_STRING);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(SAMPLE_STRING, ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationChangeDetectorRegisteredEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationChangeDetectorRegisteredEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectorRegisteredEvent_nonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(SAMPLE_INTEGER);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(SAMPLE_INTEGER, ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationChangeDetectedEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationChangeDetectedEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectedEvent_nonNullData() {
        Object custom = new Object() {
            @Override public String toString() { return "CustomObject"; }
        };
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(custom);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(custom, ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationStartedEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationStartedEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationStartedEvent_nonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(SAMPLE_STRING);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(SAMPLE_STRING, ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationEndedSuccessfullyEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationEndedSuccessfullyEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationEndedSuccessfullyEvent_nonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(SAMPLE_INTEGER);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(SAMPLE_INTEGER, ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for factory method: newConfigurationEndedWithXMLParsingErrorsEvent */
    /* --------------------------------------------------------------------- */
    @Test
    public void newConfigurationEndedWithXMLParsingErrorsEvent_nullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void newConfigurationEndedWithXMLParsingErrorsEvent_nonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent("XML error details");
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame("XML error details", ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toString() – null data */
    /* --------------------------------------------------------------------- */
    @Test
    public void toString_includesEventTypeAndNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String s = ev.toString();
        assertThat(s, startsWith("ConfigurationEvent{"));
        assertThat(s, containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_STARTED));
        assertThat(s, containsString("data=null"));
        assertThat(s, endsWith("}"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toString() – non‑null data */
    /* --------------------------------------------------------------------- */
    @Test
    public void toString_includesEventTypeAndNonNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(SAMPLE_STRING);
        String s = ev.toString();
        assertThat(s, startsWith("ConfigurationEvent{"));
        assertThat(s, containsString("eventType=" + ConfigurationEvent.EventType.CHANGE_DETECTED));
        // The data part should contain the exact result of SAMPLE_STRING.toString()
        assertThat(s, containsString("data=" + SAMPLE_STRING));
        assertThat(s, endsWith("}"));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity test – ensure enum constants are accessible */
    /* --------------------------------------------------------------------- */
    @Test
    public void allEventTypes_areDefinedAndDistinct() {
        EventType[] types = ConfigurationEvent.EventType.values();
        assertEquals(6, types.length);
        // Simple distinctness check
        assertThat(types, containsInAnyOrder(
                ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED,
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING,
                ConfigurationEvent.EventType.CHANGE_DETECTED,
                ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY,
                ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS));
    }
}
