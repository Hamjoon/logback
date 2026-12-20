package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_addConfigurationEventListener_29_STest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);

        // Act: add the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        ConfigurationEvent event = new ConfigurationEvent(this, "sampleProperty", ConfigurationEvent.Type.ADDITION);
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly one event with the same instance
        verify(listener, times(1)).onConfigurationEvent(event);
        // No other interactions should have occurred
        verifyNoMoreInteractions(listener);
    }
}
