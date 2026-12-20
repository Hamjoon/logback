package ch.qos.logback.core.spi;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /** Simple POJO used to verify that arbitrary objects can be stored as data. */
    private static class DummyData {
        private final String value;

        DummyData(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "DummyData[" + value + "]";
        }
    }

    /* -------------------------------------------------------------
     *  Factory method tests
     * ------------------------------------------------------------- */

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_withNonNullData() {
        String payload = "running payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent_withNullData() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);

        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        DummyData dummy = new DummyData("registered");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(dummy);

        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(dummy, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        Integer number = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(number);

        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(number, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("start");

        assertEquals(EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertEquals("start", ev.getData());
    }

    @Test
    public void testNewConfigurationEndedEvent() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(null);

        assertEquals(EventType.CONFIGURATION_ENDED, ev.getEventType());
        assertNull(ev.getData());
    }

    /* -------------------------------------------------------------
     *  Getter tests (redundant but explicit)
     * ------------------------------------------------------------- */

    @Test
    public void testGettersReturnExactValues() {
        DummyData dummy = new DummyData("test");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(dummy);

        // Verify that the getters return the exact instances supplied to the factory.
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(dummy, ev.getData());
    }

    /* -------------------------------------------------------------
     *  toString() tests
     * ------------------------------------------------------------- */

    @Test
    public void testToStringContainsEventTypeAndData_whenDataIsNonNull() {
        DummyData dummy = new DummyData("foo");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(dummy);

        String str = ev.toString();

        // Expected pattern: ConfigurationEvent{eventType=CONFIGURATION_STARTED, data=DummyData[foo]}
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, containsString("eventType=" + EventType.CONFIGURATION_STARTED));
        assertThat(str, containsString("data=" + dummy.toString()));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(null);
        String str = ev.toString();

        assertThat(str, containsString("eventType=" + EventType.CONFIGURATION_ENDED));
        assertThat(str, containsString("data=null"));
    }

    /* -------------------------------------------------------------
     *  Enum distinctness sanity check
     * ------------------------------------------------------------- */

    @Test
    public void testEventTypeEnumValuesAreDistinct() {
        EventType[] values = EventType.values();

        // Ensure we have exactly five distinct constants as declared.
        assertEquals(5, values.length);
        assertThat(values, arrayContainingInAnyOrder(
                EventType.CHANGE_DETECTOR_REGISTERED,
                EventType.CHANGE_DETECTOR_RUNNING,
                EventType.CHANGE_DETECTED,
                EventType.CONFIGURATION_STARTED,
                EventType.CONFIGURATION_ENDED
        ));
    }
}
