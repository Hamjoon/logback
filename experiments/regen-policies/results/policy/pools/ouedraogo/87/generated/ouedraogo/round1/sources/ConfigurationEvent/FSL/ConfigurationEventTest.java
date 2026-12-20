package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    @Test
    public void factoryMethodsShouldAssignCorrectEventTypeAndData() {
        // non‑null data
        String data = "sample data";

        ConfigurationEvent running = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, running.getEventType());
        assertSame(data, running.getData());

        ConfigurationEvent registered = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, registered.getEventType());
        assertSame(data, registered.getData());

        ConfigurationEvent detected = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        assertEquals(EventType.CHANGE_DETECTED, detected.getEventType());
        assertSame(data, detected.getData());

        ConfigurationEvent started = ConfigurationEvent.newConfigurationStartedEvent(data);
        assertEquals(EventType.CONFIGURATION_STARTED, started.getEventType());
        assertSame(data, started.getData());

        ConfigurationEvent endedSuccessfully = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);
        assertEquals(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, endedSuccessfully.getEventType());
        assertSame(data, endedSuccessfully.getData());

        ConfigurationEvent endedWithErrors = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, endedWithErrors.getEventType());
        assertSame(data, endedWithErrors.getData());
    }

    @Test
    public void factoryMethodsShouldHandleNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void toStringShouldContainEventTypeAndDataRepresentation() {
        String data = "myData";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        String str = ev.toString();

        // Basic format check
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + EventType.CHANGE_DETECTED));
        assertThat(str, containsString("data=" + data));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void toStringShouldRepresentNullDataCorrectly() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        String str = ev.toString();
        assertThat(str, containsString("data=null"));
    }

    @Test
    public void eachFactoryMethodReturnsANewInstance() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent("a");
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent("a");
        assertNotSame(ev1, ev2);
        // they are equal in content but not the same object reference
        assertEquals(ev1.getEventType(), ev2.getEventType());
        assertEquals(ev1.getData(), ev2.getData());
    }

    @Test
    public void enumValuesShouldBeDistinctAndOrderedAsDeclared() {
        EventType[] values = EventType.values();
        assertEquals(6, values.length);
        // verify each constant is present exactly once
        assertThat(values, hasItems(
                EventType.CHANGE_DETECTOR_REGISTERED,
                EventType.CHANGE_DETECTOR_RUNNING,
                EventType.CHANGE_DETECTED,
                EventType.CONFIGURATION_STARTED,
                EventType.CONFIGURATION_ENDED_SUCCESSFULLY,
                EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS));

        // optional ordering check (declaration order)
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, values[0]);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, values[1]);
        assertEquals(EventType.CHANGE_DETECTED, values[2]);
        assertEquals(EventType.CONFIGURATION_STARTED, values[3]);
        assertEquals(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, values[4]);
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, values[5]);
    }

    @Test
    public void eventTypeAndDataAreImmutable() {
        // Using an immutable data object (String) – ensure getters return the same reference
        String data = "immutable";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(data);
        assertSame(data, ev.getData());

        // Attempt to modify the returned data reference (no effect on the event)
        String retrieved = (String) ev.getData();
        retrieved = "modified";
        assertEquals("immutable", ev.getData());
    }
}
