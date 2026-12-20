package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_addConfigurationEventListener_29_STest {

    @Test
    public void testAddConfigurationEventListener() throws Exception {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);

        // Act: add the listener
        context.addConfigurationEventListener(listener);

        // Verify that the listener was actually stored inside ContextBase
        Field listenersField = ContextBase.class.getDeclaredField("configurationEventListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigurationEventListener> storedListeners = (List<ConfigurationEventListener>) listenersField.get(context);
        assertTrue("Listener should be stored in ContextBase", storedListeners.contains(listener));

        // Create a mock ConfigurationEvent (the concrete type is not important for this test)
        ConfigurationEvent event = mock(ConfigurationEvent.class);

        // Fire the event
        context.fireConfigurationEvent(event);

        // Assert: the listener should have been invoked exactly once with the same event instance
        assertEquals("Listener should have been invoked once", 1,
                mockingDetails(listener).getInvocations().size());

        Invocation invocation = mockingDetails(listener).getInvocations().get(0);
        assertSame("The event passed to the listener must be the same instance", event,
                invocation.getArgument(0));
    }
}
