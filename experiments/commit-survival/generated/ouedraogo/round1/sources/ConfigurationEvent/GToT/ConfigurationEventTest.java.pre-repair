package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* -------------------------------------------------------------
     * Helper class used in the exception‑propagation test
     * ------------------------------------------------------------- */
    private static class BadToString {
        @Override
        public String toString() {
            throw new IllegalStateException("Bad toString");
        }
    }

    /* -------------------------------------------------------------
     * 1. Basic factory‑method tests with a non‑null payload
     * ------------------------------------------------------------- */
    @Test
    public void testFactoryMethodsWithNonNullData() {
        String payload = "sample";

        ConfigurationEvent evRunning = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, evRunning.getEventType());
        assertSame(payload, evRunning.getData());

        ConfigurationEvent evRegistered = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, evRegistered.getEventType());
        assertSame(payload, evRegistered.getData());

        ConfigurationEvent evDetected = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);
        assertEquals(EventType.CHANGE_DETECTED, evDetected.getEventType());
        assertSame(payload, evDetected.getData());

        ConfigurationEvent evStarted = ConfigurationEvent.newConfigurationStartedEvent(payload);
        assertEquals(EventType.CONFIGURATION_STARTED, evStarted.getEventType());
        assertSame(payload, evStarted.getData());

        ConfigurationEvent evEnded = ConfigurationEvent.newConfigurationEndedEvent(payload);
        assertEquals(EventType.CONFIGURATION_ENDED, evEnded.getEventType());
        assertSame(payload, evEnded.getData());
    }

    /* -------------------------------------------------------------
     * 2. Factory‑method tests with null data
     * ------------------------------------------------------------- */
    @Test
    public void testFactoryMethodsWithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertNull(ev.getData());

        // repeat for the other factory methods to be thorough
        assertNull(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null).getData());
        assertNull(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null).getData());
        assertNull(ConfigurationEvent.newConfigurationStartedEvent(null).getData());
        assertNull(ConfigurationEvent.newConfigurationEndedEvent(null).getData());
    }

    /* -------------------------------------------------------------
     * 3. Verify that each call returns a distinct instance
     * ------------------------------------------------------------- */
    @Test
    public void testFactoryMethodsReturnNewInstances() {
        ConfigurationEvent first = ConfigurationEvent.newConfigurationStartedEvent("a");
        ConfigurationEvent second = ConfigurationEvent.newConfigurationStartedEvent("a");
        assertNotSame(first, second);
    }

    /* -------------------------------------------------------------
     * 4. toString() formatting – normal payload
     * ------------------------------------------------------------- */
    @Test
    public void testToStringFormatting() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(payload);
        String s = ev.toString();

        // Expected pattern: ConfigurationEvent{eventType=CONFIGURATION_ENDED, data=42}
        assertThat(s, startsWith("ConfigurationEvent{"));
        assertThat(s, containsString("eventType=" + EventType.CONFIGURATION_ENDED));
        assertThat(s, containsString("data=" + payload));
        assertThat(s, endsWith("}"));
    }

    /* -------------------------------------------------------------
     * 5. toString() when data == null
     * ------------------------------------------------------------- */
    @Test
    public void testToStringWithNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String s = ev.toString();
        assertThat(s, containsString("data=null"));
    }

    /* -------------------------------------------------------------
     * 6. Propagation of exception thrown by data.toString()
     * ------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testToStringPropagatesException() {
        BadToString bad = new BadToString();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(bad);
        // The following call must throw the IllegalStateException from BadToString.toString()
        ev.toString();
    }

    /* -------------------------------------------------------------
     * 7. Verify getters return exactly what was supplied
     * ------------------------------------------------------------- */
    @Test
    public void testGettersReturnSuppliedValues() {
        Object custom = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(custom);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(custom, ev.getData());
    }
}
