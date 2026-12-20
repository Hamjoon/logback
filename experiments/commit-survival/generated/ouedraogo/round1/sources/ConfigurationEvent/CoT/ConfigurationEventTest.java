package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /*** 1. List of public methods (including signatures) ***/
    // static public ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data)
    // static public ConfigurationEvent newConfigurationChangeDetectorRegisteredEvent(Object data)
    // static public ConfigurationEvent newConfigurationChangeDetectedEvent(Object data)
    // static public ConfigurationEvent newConfigurationStartedEvent(Object data)
    // static public ConfigurationEvent newConfigurationEndedEvent(Object data)
    // public ConfigurationEvent.EventType getEventType()
    // public Object getData()
    // public String toString()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        String payload = "running-payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(payload, ev.getData());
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
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertNull(ev.getData());
    }

    @Test
    public void testNewConfigurationEndedEvent() {
        String payload = "";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(payload);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void testToStringContainsEventTypeAndData() {
        String data = "sample";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        String str = ev.toString();

        assertThat(str, containsString("eventType=" + ConfigurationEvent.EventType.CHANGE_DETECTED));
        assertThat(str, containsString("data=" + data));
        assertThat(str, startsWith("ConfigurationEvent{"));
        assertThat(str, endsWith("}"));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testFactoryMethodsAcceptNullData() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        ConfigurationEvent ev3 = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        ConfigurationEvent ev4 = ConfigurationEvent.newConfigurationStartedEvent(null);
        ConfigurationEvent ev5 = ConfigurationEvent.newConfigurationEndedEvent(null);

        assertNull(ev1.getData());
        assertNull(ev2.getData());
        assertNull(ev3.getData());
        assertNull(ev4.getData());
        assertNull(ev5.getData());
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String str = ev.toString();

        assertThat(str, containsString("data=null"));
        // Ensure the string is still well‑formed
        assertEquals(
                "ConfigurationEvent{eventType=" + ev.getEventType() + ", data=null}",
                str);
    }

    @Test
    public void testDataObjectIdentityIsPreserved() {
        // Use a mutable object to verify the reference is stored, not a copy.
        StringBuilder mutable = new StringBuilder("initial");
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(mutable);
        assertSame(mutable, ev.getData());

        // Mutate after creation and verify the event reflects the change (reference semantics)
        mutable.append("-modified");
        assertEquals("initial-modified", ev.getData().toString());
    }

    @Test
    public void testToStringWithComplexDataObject() {
        // An object whose toString returns a complex representation
        Object complexData = new Object() {
            @Override
            public String toString() {
                return "Complex[42]";
            }
        };
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(complexData);
        String str = ev.toString();

        assertThat(str, containsString("data=Complex[42]"));
    }

    @Test
    public void testEventTypeEnumValuesAreDistinct() {
        // Ensure each factory method returns a distinct enum constant
        assertNotEquals(
                ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null).getEventType(),
                ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null).getEventType());

        assertNotEquals(
                ConfigurationEvent.newConfigurationChangeDetectedEvent(null).getEventType(),
                ConfigurationEvent.newConfigurationStartedEvent(null).getEventType());

        assertNotEquals(
                ConfigurationEvent.newConfigurationEndedEvent(null).getEventType(),
                ConfigurationEvent.newConfigurationStartedEvent(null).getEventType());
    }

    /*** 4. Additional sanity checks ***/

    @Test
    public void testAllFactoryMethodsProduceNonNullConfigurationEvent() {
        assertNotNull(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent("x"));
        assertNotNull(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent("x"));
        assertNotNull(ConfigurationEvent.newConfigurationChangeDetectedEvent("x"));
        assertNotNull(ConfigurationEvent.newConfigurationStartedEvent("x"));
        assertNotNull(ConfigurationEvent.newConfigurationEndedEvent("x"));
    }
}
