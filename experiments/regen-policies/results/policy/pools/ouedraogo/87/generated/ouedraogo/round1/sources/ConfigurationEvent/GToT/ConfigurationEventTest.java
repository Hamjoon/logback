package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    // -----------------------------------------------------------------
    // Helper POJO used for edge‑case testing
    // -----------------------------------------------------------------
    static class Dummy {
        private final String value;
        Dummy(String value) { this.value = value; }
        @Override public String toString() { return "Dummy[" + value + "]"; }
    }

    // -----------------------------------------------------------------
    // 1. Basic factory method tests (non‑null data)
    // -----------------------------------------------------------------
    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        String data = "runningData";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        Integer data = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        Dummy data = new Dummy("detected");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        Object data = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        String data = "ok";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(data, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        String data = "<xml>bad</xml>";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame(data, ev.getData());
    }

    // -----------------------------------------------------------------
    // 2. Edge‑case tests – null data
    // -----------------------------------------------------------------
    @Test
    public void testFactoryMethodsAcceptNullData() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        ConfigurationEvent ev3 = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        ConfigurationEvent ev4 = ConfigurationEvent.newConfigurationStartedEvent(null);
        ConfigurationEvent ev5 = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        ConfigurationEvent ev6 = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);

        // All events must have the correct type and a null data payload
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev1.getEventType());
        assertNull(ev1.getData());

        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev2.getEventType());
        assertNull(ev2.getData());

        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev3.getEventType());
        assertNull(ev3.getData());

        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev4.getEventType());
        assertNull(ev4.getData());

        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev5.getEventType());
        assertNull(ev5.getData());

        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev6.getEventType());
        assertNull(ev6.getData());
    }

    // -----------------------------------------------------------------
    // 3. Verify distinct instances are created
    // -----------------------------------------------------------------
    @Test
    public void testDistinctInstancesEvenWithSameData() {
        String data = "same";
        ConfigurationEvent evA = ConfigurationEvent.newConfigurationStartedEvent(data);
        ConfigurationEvent evB = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertNotSame(evA, evB);
        // Both must hold the same data reference
        assertSame(data, evA.getData());
        assertSame(data, evB.getData());
    }

    // -----------------------------------------------------------------
    // 4. toString() representation tests
    // -----------------------------------------------------------------
    @Test
    public void testToStringIncludesEventTypeAndData() {
        Dummy data = new Dummy("info");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        String str = ev.toString();

        // Expected pattern: ConfigurationEvent{eventType=CHANGE_DETECTED, data=Dummy[info]}
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + ev.getEventType()));
        assertThat(str, containsString("data=" + data));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        String str = ev.toString();
        // Should contain "data=null"
        assertThat(str, containsString("data=null"));
    }

    // -----------------------------------------------------------------
    // 5. Direct getter validation (redundant but explicit)
    // -----------------------------------------------------------------
    @Test
    public void testGettersReturnExactValues() {
        Dummy data = new Dummy("getter");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame(data, ev.getData());
    }
}
