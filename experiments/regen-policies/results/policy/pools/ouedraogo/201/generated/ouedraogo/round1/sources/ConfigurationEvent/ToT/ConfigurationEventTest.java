package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* ---------- Factory method tests ---------- */

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_WithNonNullData() {
        String payload = "running-payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        assertSame(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_WithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);

        assertSame(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);

        assertSame(EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        Object payload = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);

        assertSame(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        String payload = "started";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(payload);

        assertSame(EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent() {
        Double payload = 3.14;
        ConfigurationEvent ev = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(payload);

        assertSame(EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        String payload = "ended-success";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);

        assertSame(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        String payload = "xml-error";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(payload);

        assertSame(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    /* ---------- Getter tests ---------- */

    @Test
    public void testGetEventType_ReturnsExactEnum() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(EventType.CONFIGURATION_STARTED, ev.getEventType());
    }

    @Test
    public void testGetData_ReturnsSuppliedObject() {
        Object data = new java.util.Date();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        assertSame(data, ev.getData());
    }

    @Test
    public void testGetData_ReturnsNullWhenNoDataSupplied() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertNull(ev.getData());
    }

    /* ---------- toString tests ---------- */

    @Test
    public void testToString_IncludesEventTypeAndData() {
        String data = "sample-data";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        String str = ev.toString();

        // Basic structure check
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + EventType.CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(str, containsString("data=" + data));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToString_WithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        String str = ev.toString();

        assertThat(str, containsString("eventType=" + EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS));
        assertThat(str, containsString("data=null"));
    }
}
