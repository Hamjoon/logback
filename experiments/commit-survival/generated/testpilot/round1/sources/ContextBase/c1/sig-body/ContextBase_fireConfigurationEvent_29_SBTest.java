package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_29_SBTest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange: create a context and two mock listeners
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener1 = Mockito.mock(ConfigurationEventListener.class);
        ConfigurationEventListener listener2 = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);

        // Act: fire an ADD event
        ConfigurationEvent event = new ConfigurationEvent(
                context,
                ConfigurationEvent.Type.ADD,
                "testKey",
                "testValue");
        context.fireConfigurationEvent(event);

        // Assert: both listeners received exactly the same event
        Mockito.verify(listener1).listen(event);
        Mockito.verify(listener2).listen(event);
        Mockito.verifyNoMoreInteractions(listener1, listener2);

        // Act: remove the listeners and fire another event
        context.removeConfigurationEventListener(listener1);
        context.removeConfigurationEventListener(listener2);
        ConfigurationEvent event2 = new ConfigurationEvent(
                context,
                ConfigurationEvent.Type.DELETE,
                "testKey",
                null);
        context.fireConfigurationEvent(event2);

        // Assert: no further interactions occurred after removal
        Mockito.verifyNoMoreInteractions(listener1, listener2);
    }
}
