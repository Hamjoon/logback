package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    @Test
    public void testFactoryMethodsAssignCorrectEventTypeAndData() {
        // non‑null data payload
        String payload = "payload";

        ConfigurationEvent running = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, running.getEventType());
        assertSame(payload, running.getData());

        ConfigurationEvent registered = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, registered.getEventType());
        assertSame(payload, registered.getData());

        ConfigurationEvent detected = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, detected.getEventType());
        assertSame(payload, detected.getData());

        ConfigurationEvent started = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, started.getEventType());
        assertSame(payload, started.getData());

        ConfigurationEvent ended = ConfigurationEvent.newConfigurationEndedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, ended.getEventType());
        assertSame(payload, ended.getData());
    }

    @Test
    public void testFactoryMethodsAcceptNullData() {
        ConfigurationEvent running = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, running.getEventType());
        assertNull(running.getData());

        ConfigurationEvent registered = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, registered.getEventType());
        assertNull(registered.getData());

        ConfigurationEvent detected = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, detected.getEventType());
        assertNull(detected.getData());

        ConfigurationEvent started = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, started.getEventType());
        assertNull(started.getData());

        ConfigurationEvent ended = ConfigurationEvent.newConfigurationEndedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, ended.getEventType());
        assertNull(ended.getData());
    }

    @Test
    public void testToStringContainsEventTypeAndData() {
        String data = "someData";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        String str = ev.toString();

        // Basic structure check
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + ev.getEventType()));
        assertThat(str, containsString("data=" + data));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String str = ev.toString();

        assertThat(str, containsString("eventType=" + ev.getEventType()));
        assertThat(str, containsString("data=null"));
    }

    @Test
    public void testEventTypeEnumValuesAreDistinctAndOrdered() {
        ConfigurationEvent.EventType[] expectedOrder = {
                ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED,
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING,
                ConfigurationEvent.EventType.CHANGE_DETECTED,
                ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                ConfigurationEvent.EventType.CONFIGURATION_ENDED
        };

        ConfigurationEvent.EventType[] actual = ConfigurationEvent.EventType.values();
        assertArrayEquals(expectedOrder, actual);

        // Distinctness check – each constant must not be equal to any other
        for (int i = 0; i < actual.length; i++) {
            for (int j = i + 1; j < actual.length; j++) {
                assertNotEquals("Enum constants should be distinct", actual[i], actual[j]);
            }
        }
    }

    @Test
    public void testEventTypeEnumToStringMatchesConstantName() {
        for (ConfigurationEvent.EventType type : ConfigurationEvent.EventType.values()) {
            assertEquals(type.name(), type.toString());
        }
    }
}
