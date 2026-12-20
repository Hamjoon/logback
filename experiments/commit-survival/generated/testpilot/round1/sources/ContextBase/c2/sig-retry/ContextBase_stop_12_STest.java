package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_12_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener);

        // The context must be started before it can be stopped
        assertFalse("Context should not be started initially", context.isStarted());
        ((LifeCycle) context).start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Act: stop the context
        ((LifeCycle) context).stop();

        // Assert: the context reports not started
        assertFalse("Context should report not started after stop()", context.isStarted());

        // Verify that a STOP ConfigurationEvent was fired to the listener
        ArgumentCaptor<ConfigurationEvent> eventCaptor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(eventCaptor.capture());

        ConfigurationEvent capturedEvent = eventCaptor.getValue();
        assertNotNull("Captured event should not be null", capturedEvent);

        // -----------------------------------------------------------------
        // The public API of ConfigurationEvent may differ between Logback versions.
        // To keep the test robust we use reflection to inspect the event's type
        // and source context instead of calling non‑existent getters.
        // -----------------------------------------------------------------

        // Verify the event type is STOP
        Field typeField = capturedEvent.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(capturedEvent);
        assertNotNull("Event type field should not be null", typeValue);
        // The enum constant name should be "STOP"
        assertEquals("Event type should be STOP", "STOP", typeValue.toString());

        // Verify the event source (context) is the same instance we stopped
        Field contextField = capturedEvent.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object contextValue = contextField.get(capturedEvent);
        assertSame("Event source should be the context", context, contextValue);

        // Verify that no further interactions occurred with the listener
        Mockito.verifyNoMoreInteractions(listener);
    }
}
