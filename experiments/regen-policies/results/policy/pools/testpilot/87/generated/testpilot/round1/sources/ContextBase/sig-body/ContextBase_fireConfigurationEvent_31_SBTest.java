package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_31_SBTest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange: create a ContextBase and two mock listeners
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener1 = Mockito.mock(ConfigurationEventListener.class);
        ConfigurationEventListener listener2 = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);

        // Create a sample configuration event
        ConfigurationEvent event = new ConfigurationEvent(
                this,
                ConfigurationEvent.Type.ADD,
                "sampleKey",
                "sampleValue"
        );

        // Act: fire the event
        context.fireConfigurationEvent(event);

        // Assert: each listener received exactly one call with the same event instance
        Mockito.verify(listener1).listen(event);
        Mockito.verify(listener2).listen(event);
        Mockito.verifyNoMoreInteractions(listener1, listener2);
    }
}
