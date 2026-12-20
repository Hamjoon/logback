package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_addConfigurationEventListener_28_STest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);

        // Act: register the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        ConfigurationEvent event = new ConfigurationEvent(
                "testOrigin",
                ConfigurationEvent.INITIALIZATION,
                "sampleKey",
                "sampleValue"
        );
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly one call with the same event
        verify(listener, times(1)).onConfigurationEvent(event);
    }
}
