package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#addConfigurationEventListener(ConfigurationEventListener)}.
 * The test verifies that a listener added via {@code addConfigurationEventListener}
 * receives configuration events fired by the {@code ContextBase}.
 */
public class ContextBase_addConfigurationEventListener_28_STest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a fresh ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        // Act: register the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        ConfigurationEvent event = new ConfigurationEvent(EventType.START, context);
        context.fireConfigurationEvent(event);

        // Assert: the mock listener should have been invoked exactly once with the same event
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
