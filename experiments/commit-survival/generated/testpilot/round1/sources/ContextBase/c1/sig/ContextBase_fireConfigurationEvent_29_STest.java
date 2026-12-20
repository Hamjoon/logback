package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_29_STest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange: create a ContextBase and register a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener mockListener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(mockListener);

        // Create a sample configuration event
        ConfigurationEvent event = new ConfigurationEvent(
                context,               // origin
                "testEvent",           // event name
                "unit-test",           // origin of the event
                "someKey",             // property name (may be null)
                "someValue");          // property value (may be null)

        // Act: fire the event
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly one call with the same event
        Mockito.verify(mockListener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
