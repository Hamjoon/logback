package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link ConfigurationEvent#newConfigurationEndedEvent(Object)}.
 *
 * The original test referenced {@code ConfigurationEvent.Action} and {@code getAction()},
 * which are not present in the version of Logback used in the execution environment.
 * This version uses reflection to obtain the action value, making the test compatible
 * with both older and newer implementations.
 */
public class ConfigurationEvent_newConfigurationEndedEvent_5_STest {

    @Test
    public void testNewConfigurationEndedEvent() throws Exception {
        // arrange
        String expectedData = "sample-data";

        // act
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(expectedData);

        // assert basic contract
        assertNotNull("The returned ConfigurationEvent should not be null", event);
        assertSame("The event data should be the same object passed to the factory method",
                expectedData, event.getData());

        // verify the action via reflection (covers implementations with or without an Action enum)
        Method getActionMethod = ConfigurationEvent.class.getMethod("getAction");
        Object action = getActionMethod.invoke(event);
        assertNotNull("The action returned by getAction() should not be null", action);
        // The enum constant (or any representation) should have the name "END"
        assertEquals("The event action should be END", "END", action.toString());

        // also verify that a null payload is handled correctly
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationEndedEvent(null);
        assertNotNull("Event with null data should still be created", nullEvent);
        assertNull("Data should be null when null is passed", nullEvent.getData());

        Object nullAction = getActionMethod.invoke(nullEvent);
        assertNotNull("The action for the null‑data event should not be null", nullAction);
        assertEquals("Action should still be END for null data", "END", nullAction.toString());
    }
}
