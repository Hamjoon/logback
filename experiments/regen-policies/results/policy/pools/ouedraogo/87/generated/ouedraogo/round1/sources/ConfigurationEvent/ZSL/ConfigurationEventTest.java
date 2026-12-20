package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* --------------------------------------------------------------------- *
     *  Factory method tests – each factory should create an instance with
     *  the correct EventType and preserve the supplied data (including null).
     * --------------------------------------------------------------------- */

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_WithNonNullData() {
        String payload = "running-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertNotNull(ev);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_WithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        Object payload = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        String payload = "started";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        Double payload = 3.14;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        String payload = "<xml>error</xml>";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testFactoryMethodsReturnDistinctInstances() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent("data");
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent("data");
        assertNotSame(ev1, ev2);
        // Even though the payload is equal, the objects themselves are different.
        assertEquals(ev1.getEventType(), ev2.getEventType());
        assertEquals(ev1.getData(), ev2.getData());
    }

    /* --------------------------------------------------------------------- *
     *  Accessor tests – verify that getters return exactly the values set
     *  via the factories.
     * --------------------------------------------------------------------- */

    @Test
    public void testGettersReflectConstructorValues() {
        Object data = new java.util.Date();
        ConfigurationEvent ev = new ConfigurationEvent(ConfigurationEvent.EventType.CHANGE_DETECTED, data);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(data, ev.getData());
    }

    /* --------------------------------------------------------------------- *
     *  toString() tests – the string must contain the class name, the
     *  enum name and the data's toString() (or "null").
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsEventTypeAndData() {
        String data = "sample";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        String str = ev.toString();

        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(str, containsString("data=" + data));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        String str = ev.toString();

        // Should contain the enum name and the literal "null" for data.
        assertThat(str, containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS));
        assertThat(str, containsString("data=null"));
    }

    @Test
    public void testToStringWithComplexDataObject() {
        java.util.List<Integer> list = java.util.Arrays.asList(1, 2, 3);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(list);
        String str = ev.toString();

        // Verify that the list's toString representation appears.
        assertThat(str, containsString("data=" + list.toString()));
    }
}
