package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class ContextBase_removeConfigurationEventListener_30_SBTest {

    @Test
    public void testRemoveConfigurationEventListener() {
        // Arrange: create a ContextBase and a proxy listener that counts invocations
        ContextBase context = new ContextBase();

        AtomicInteger invocationCount = new AtomicInteger(0);
        ConfigurationEventListener listener = (ConfigurationEventListener) Proxy.newProxyInstance(
                ConfigurationEventListener.class.getClassLoader(),
                new Class[]{ConfigurationEventListener.class},
                (proxy, method, args) -> {
                    // Count every method call on the listener (the exact method name is irrelevant for the test)
                    invocationCount.incrementAndGet();
                    return null; // void methods
                });

        // Add the listener so that it will receive events
        context.addConfigurationEventListener(listener);

        // Act 1: fire an event and verify the listener receives it
        ConfigurationEvent firstEvent = mock(ConfigurationEvent.class);
        context.fireConfigurationEvent(firstEvent);
        assertEquals("Listener should have been invoked exactly once after first event", 1, invocationCount.get());

        // Remove the listener
        context.removeConfigurationEventListener(listener);

        // Act 2: fire another event – the removed listener must not be invoked
        ConfigurationEvent secondEvent = mock(ConfigurationEvent.class);
        context.fireConfigurationEvent(secondEvent);

        // Assert: the listener was still called only once (the first event)
        assertEquals("Listener should not be invoked after removal", 1, invocationCount.get());
    }

    // Helper method to create a Mockito mock without pulling the static import into the class header
    @SuppressWarnings("unchecked")
    private static <T> T mock(Class<T> classToMock) {
        return (T) org.mockito.Mockito.mock(classToMock);
    }
}
