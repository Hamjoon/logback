package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* -------------------------------------------------
     *  Factory method tests – typical usage (non‑null data)
     * ------------------------------------------------- */

    @Test
    public void newConfigurationChangeDetectorRunningEvent_shouldCreateEventWithCorrectTypeAndData() {
        String payload = "running payload";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        assertNotNull("Factory must not return null", ev);
        assertSame("Event type must be CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame("Data object must be the same instance passed to the factory", payload, ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectorRegisteredEvent_shouldCreateEventWithCorrectTypeAndData() {
        Integer payload = 42;
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(payload);

        assertNotNull(ev);
        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void newConfigurationChangeDetectedEvent_shouldCreateEventWithCorrectTypeAndData() {
        Object payload = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);

        assertNotNull(ev);
        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void newConfigurationStartedEvent_shouldCreateEventWithCorrectTypeAndData() {
        String payload = "started";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(payload);

        assertNotNull(ev);
        assertSame(ConfigurationEvent.EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    @Test
    public void newConfigurationEndedEvent_shouldCreateEventWithCorrectTypeAndData() {
        String payload = "ended";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(payload);

        assertNotNull(ev);
        assertSame(ConfigurationEvent.EventType.CONFIGURATION_ENDED, ev.getEventType());
        assertSame(payload, ev.getData());
    }

    /* -------------------------------------------------
     *  Factory method tests – edge case: null data
     * ------------------------------------------------- */

    @Test
    public void factoryMethods_shouldAcceptNullData() {
        ConfigurationEvent running = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null);
        ConfigurationEvent registered = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null);
        ConfigurationEvent detected = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        ConfigurationEvent started = ConfigurationEvent.newConfigurationStartedEvent(null);
        ConfigurationEvent ended = ConfigurationEvent.newConfigurationEndedEvent(null);

        assertNull(running.getData());
        assertNull(registered.getData());
        assertNull(detected.getData());
        assertNull(started.getData());
        assertNull(ended.getData());

        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, running.getEventType());
        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, registered.getEventType());
        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTED, detected.getEventType());
        assertSame(ConfigurationEvent.EventType.CONFIGURATION_STARTED, started.getEventType());
        assertSame(ConfigurationEvent.EventType.CONFIGURATION_ENDED, ended.getEventType());
    }

    /* -------------------------------------------------
     *  Distinct instance test
     * ------------------------------------------------- */

    @Test
    public void eachFactoryCall_shouldReturnDistinctInstances() {
        ConfigurationEvent ev1 = ConfigurationEvent.newConfigurationStartedEvent("first");
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationStartedEvent("second");

        assertNotSame("Two calls must not return the same object", ev1, ev2);
        assertNotEquals("Data payloads differ, objects must be different", ev1.getData(), ev2.getData());
    }

    /* -------------------------------------------------
     *  Getter tests – verify immutability of returned values
     * ------------------------------------------------- */

    @Test
    public void getters_shouldReturnExactlyWhatWasProvided() {
        Object custom = new Object();
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationChangeDetectedEvent(custom);

        // The getters must return the exact references we supplied
        assertSame(custom, ev.getData());
        assertSame(ConfigurationEvent.EventType.CHANGE_DETECTED, ev.getEventType());
    }

    /* -------------------------------------------------
     *  toString tests – format and content verification
     * ------------------------------------------------- */

    @Test
    public void toString_shouldContainEventTypeAndData_whenDataIsNonNull() {
        String data = "sample";
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationEndedEvent(data);
        String str = ev.toString();

        assertThat(str, allOf(
                containsString("ConfigurationEvent{"),
                containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_ENDED),
                containsString(", data=" + data),
                endsWith("}")));
    }

    @Test
    public void toString_shouldShowNullData_whenDataIsNull() {
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(null);
        String str = ev.toString();

        assertThat(str, allOf(
                containsString("eventType=" + ConfigurationEvent.EventType.CONFIGURATION_STARTED),
                containsString(", data=null"),
                endsWith("}")));
    }

    /* -------------------------------------------------
     *  Comprehensive sanity test – all enum values are reachable
     * ------------------------------------------------- */

    @Test
    public void eachEventType_isRepresentedByExactlyOneFactoryMethod() {
        // Map each factory method to its expected EventType
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING,
                ConfigurationEvent.newConfigurationChangeDetectorRunningEvent("x").getEventType());

        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED,
                ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent("x").getEventType());

        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED,
                ConfigurationEvent.newConfigurationChangeDetectedEvent("x").getEventType());

        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                ConfigurationEvent.newConfigurationStartedEvent("x").getEventType());

        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED,
                ConfigurationEvent.newConfigurationEndedEvent("x").getEventType());
    }

    /* -------------------------------------------------
     *  Defensive test – ensure class cannot be instantiated via reflection
     *  (private constructor). This is not a functional requirement but
     *  confirms encapsulation.
     * ------------------------------------------------- */

    @Test(expected = IllegalAccessException.class)
    public void privateConstructor_shouldNotBeAccessibleViaReflection() throws Exception {
        java.lang.reflect.Constructor<ConfigurationEvent> ctor =
                ConfigurationEvent.class.getDeclaredConstructor(ConfigurationEvent.EventType.class, Object.class);
        ctor.setAccessible(true);
        // Attempt to invoke the private constructor – should throw IllegalAccessException
        ctor.newInstance(ConfigurationEvent.EventType.CONFIGURATION_STARTED, "data");
    }
}
