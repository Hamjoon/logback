package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.Mockito;

public class ContextBase_addConfigurationEventListener_29_SBTest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        // Act: add the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        ConfigurationEvent event = new ConfigurationEvent(context, "test", ConfigurationEvent.Type.START);
        context.fireConfigurationEvent(event);

        // Assert: the mock listener should have received exactly one call with the event
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
