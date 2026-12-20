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
 * Tests for {@link ContextBase#removeConfigurationEventListener(ConfigurationEventListener)}.
 */
public class ContextBase_removeConfigurationEventListener_30_STest {

    @Test
    public void testRemoveConfigurationEventListener() {
        // Arrange: create a ContextBase and two mock listeners
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener1 = Mockito.mock(ConfigurationEventListener.class);
        ConfigurationEventListener listener2 = Mockito.mock(ConfigurationEventListener.class);

        // Add both listeners
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);

        // Build a configuration event (the constructor expects an EventType and an origin)
        ConfigurationEvent event = new ConfigurationEvent(ConfigurationEvent.EventType.ADD_PROPERTY, "test-origin");
        event.setPropertyName("someKey");
        event.setPropertyValue("someValue");
        event.setError(false);

        // Act: remove the first listener
        context.removeConfigurationEventListener(listener1);

        // Fire the configuration event
        context.fireConfigurationEvent(event);

        // Assert: the removed listener never receives the event
        Mockito.verify(listener1, Mockito.never())
               .onConfigurationEvent(Mockito.any());

        // The remaining listener should receive exactly one event with the same instance
        Mockito.verify(listener2, Mockito.times(1)).onConfigurationEvent(event);

        // Additionally, removing a listener that is not registered should be a no‑op and not affect the remaining listener
        ConfigurationEventListener unknownListener = Mockito.mock(ConfigurationEventListener.class);
        context.removeConfigurationEventListener(unknownListener); // should not throw

        // Fire another event to ensure listener2 is still active
        ConfigurationEvent secondEvent = new ConfigurationEvent(ConfigurationEvent.EventType.ADD_PROPERTY, "test-origin");
        secondEvent.setPropertyName("otherKey");
        secondEvent.setPropertyValue("otherValue");
        secondEvent.setError(true);
        context.fireConfigurationEvent(secondEvent);

        // listener2 should have received the second event exactly once (in addition to the first)
        Mockito.verify(listener2, Mockito.times(1)).onConfigurationEvent(secondEvent);
    }
}
