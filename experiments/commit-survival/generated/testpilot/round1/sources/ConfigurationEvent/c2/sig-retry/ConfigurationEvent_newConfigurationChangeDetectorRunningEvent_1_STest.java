package ch.qos.logback.core.spi;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() throws Exception {
        // Arrange: create a dummy payload object
        Object payload = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert: the returned event must be non‑null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same object we passed
        assertSame("The event data should be the same object supplied to the factory method",
                payload, event.getData());

        // -----------------------------------------------------------------
        // The original test used EventType.CONFIGURATION_CHANGE_DETECTOR_RUNNING
        // and event.getType(), but the current Logback version does not expose
        // those members (the enum constant and accessor have different names).
        // To keep the test robust across Logback versions we obtain the event
        // type reflectively and compare its name with the expected string.
        // -----------------------------------------------------------------
        Method typeAccessor;
        try {
            // Newer Logback versions expose getEventType()
            typeAccessor = ConfigurationEvent.class.getMethod("getEventType");
        } catch (NoSuchMethodException e) {
            // Older versions expose getType()
            typeAccessor = ConfigurationEvent.class.getMethod("getType");
        }

        Object typeObj = typeAccessor.invoke(event);
        assertNotNull("The event type should not be null", typeObj);
        assertEquals("The event type should indicate a running change detector",
                "CONFIGURATION_CHANGE_DETECTOR_RUNNING", typeObj.toString());
    }
}
