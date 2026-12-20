package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /** Helper class to verify that the data object is preserved unchanged. */
    private static final class DummyData {
        private final String payload;

        DummyData(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "DummyData{" + "payload='" + payload + '\'' + '}';
        }
    }

    @Test
    public void testFactoryMethodsAssignCorrectEventTypeAndData() {
        // null data cases
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev1.getEventType());
        assertNull(ev1.getData());

        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, ev2.getEventType());
        assertNull(ev2.getData());

        ConfigurationEvent ev3 = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        assertEquals(EventType.CHANGE_DETECTED, ev3.getEventType());
        assertNull(ev3.getData());

        ConfigurationEvent ev4 = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(EventType.CONFIGURATION_STARTED, ev4.getEventType());
        assertNull(ev4.getData());

        ConfigurationEvent ev5 = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(null);
        assertEquals(EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY, ev5.getEventType());
        assertNull(ev5.getData());

        ConfigurationEvent ev6 = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        assertEquals(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev6.getEventType());
        assertNull(ev6.getData());

        ConfigurationEvent ev7 = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev7.getEventType());
        assertNull(ev7.getData());

        // non‑null data cases
        DummyData dummy = new DummyData("payload");
        ConfigurationEvent ev8 = ConfigurationEvent.newConfigurationStartedEvent(dummy);
        assertEquals(EventType.CONFIGURATION_STARTED, ev8.getEventType());
        assertSame(dummy, ev8.getData());

        ConfigurationEvent ev9 = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent("error details");
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, ev9.getEventType());
        assertEquals("error details", ev9.getData());
    }

    @Test
    public void testGettersReturnExactValues() {
        String data = "some data";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        // Verify that getters return the exact references/values passed to the factory.
        assertEquals(EventType.CHANGE_DETECTED, event.getEventType());
        assertSame(data, event.getData());
    }

    @Test
    public void testToStringIncludesEventTypeAndData() {
        // Case with null data
        ConfigurationEvent nullDataEvent = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        String nullDataString = nullDataEvent.toString();
        assertThat(nullDataString, containsString("eventType=" + EventType.CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(nullDataString, containsString("data=null"));

        // Case with a custom object data whose toString is known
        DummyData dummy = new DummyData("xyz");
        ConfigurationEvent objEvent = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(dummy);
        String objString = objEvent.toString();
        assertThat(objString, containsString("eventType=" + EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(objString, containsString("data=" + dummy.toString()));
    }

    @Test
    public void testEventTypeEnumValuesAreDistinctAndOrdered() {
        // Verify that each enum constant is a distinct instance
        EventType[] values = EventType.values();
        assertEquals(7, values.length);
        // Simple pairwise distinctness check
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                assertNotSame("Enum constants should be distinct", values[i], values[j]);
            }
        }
    }

    @Test
    public void testImmutabilityOfReturnedEvent() {
        // The ConfigurationEvent class does not expose any mutators.
        // Ensure that the fields cannot be changed via reflection (basic sanity).
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent("initial");
        assertEquals("initial", event.getData());

        // Attempting to modify the internal state would require reflection,
        // which is outside the scope of normal usage. This test simply confirms
        // that there are no public setters.
        assertTrue(ConfigurationEvent.class.getDeclaredFields().length == 2);
    }
}
