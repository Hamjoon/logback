package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* ----------------------------------------------------------------------
     * Public method signatures extracted from ConfigurationEvent
     * ----------------------------------------------------------------------
     *
     * static public ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data)
     * static public ConfigurationEvent newConfigurationChangeDetectorRegisteredEvent(Object data)
     * static public ConfigurationEvent newConfigurationChangeDetectedEvent(Object data)
     * static public ConfigurationEvent newConfigurationStartedEvent(Object data)
     * static public ConfigurationEvent newPartialConfigurationEndedSuccessfullyEvent(Object data)
     * static public ConfigurationEvent newConfigurationEndedSuccessfullyEvent(Object data)
     * static public ConfigurationEvent newConfigurationEndedWithXMLParsingErrorsEvent(Object data)
     *
     * public ConfigurationEvent.EventType getEventType()
     * public Object getData()
     * public String toString()
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * Basic functionality tests for each factory method (null & non‑null data)
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_NonNullData() {
        String payload = "running payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent_NonNullData() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent_NonNullData() {
        Object payload = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent_NonNullData() {
        String payload = "started";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(null);
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent_NonNullData() {
        String payload = "partial ok";
        ConfigurationEvent ev = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(payload);
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent_NonNullData() {
        String payload = "ended ok";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent_NullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent_NonNullData() {
        String payload = "XML error details";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertEquals(payload, ev.getData());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception‑handling tests
     *
     * - Verify that passing a mutable object does not affect the stored reference.
     * - Ensure toString() correctly represents null data and non‑null data (including custom toString()).
     * ---------------------------------------------------------------------- */

    @Test
    public void testDataReferenceIsPreserved() {
        StringBuilder mutable = new StringBuilder("initial");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(mutable);
        // mutate after construction
        mutable.append("-changed");
        // The event should hold the same mutable instance (reference semantics)
        assertSame(mutable, ev.getData());
        assertEquals("initial-changed", ev.getData().toString());
    }

    @Test
    public void testToStringWithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        String str = ev.toString();
        assertThat(str, containsString("eventType=" + ConfigurationEvent.EventType.CHANGE_DETECTED));
        assertThat(str, containsString("data=null"));
        // Full format check
        assertEquals("ConfigurationEvent{eventType=CHANGE_DETECTED, data=null}", str);
    }

    @Test
    public void testToStringWithNonNullData() {
        // custom object with its own toString()
        class Dummy {
            @Override
            public String toString() {
                return "DummyObject";
            }
        }
        Dummy dummy = new Dummy();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(dummy);
        String str = ev.toString();
        assertThat(str, containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(str, containsString("data=DummyObject"));
        assertEquals("ConfigurationEvent{eventType=CONFIGURATION_ENDED_SUCCESSFULLY, data=DummyObject}", str);
    }

    @Test
    public void testMultipleEventsAreIndependentInstances() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent("first");
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent("first");
        assertNotSame(ev1, ev2);
        // They contain equal data but are distinct objects
        assertEquals(ev1.getEventType(), ev2.getEventType());
        assertEquals(ev1.getData(), ev2.getData());
    }
}
