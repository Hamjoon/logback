package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#addConfigurationEventListener(ConfigurationEventListener)}.
 */
public class ContextBase_addConfigurationEventListener_28_SBTest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a fresh ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        // Act: register the listener
        context.addConfigurationEventListener(listener);

        // Create a simple configuration event (use the correct enum name for the event type)
        ConfigurationEvent event = new ConfigurationEvent(this, ConfigurationEvent.Action.START);

        // Fire the event – the registered listener should receive it
        context.fireConfigurationEvent(event);

        // Assert: verify that the listener's onConfigurationEvent method was invoked exactly once
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
