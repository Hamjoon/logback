package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange: create a ContextBase and register a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addListener(listener);

        // Act: put a property
        context.putProperty("testKey", "testValue");

        // Assert: property is stored
        assertEquals("testValue", context.getProperty("testKey"));

        // Verify: listener received a ConfigurationEvent with the correct key/value
        ArgumentCaptor<ConfigurationEvent> captor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(listener).onConfigurationEvent(captor.capture());
        ConfigurationEvent event = captor.getValue();
        assertEquals("testKey", event.getKey());
        assertEquals("testValue", event.getValue());

        // Reset mock to capture the next event cleanly
        Mockito.reset(listener);

        // Act: remove the property by passing null as the value
        context.putProperty("testKey", null);

        // Assert: property is no longer present
        assertNull(context.getProperty("testKey"));

        // Verify: listener received a ConfigurationEvent indicating removal (null value)
        Mockito.verify(listener).onConfigurationEvent(captor.capture());
        ConfigurationEvent removalEvent = captor.getValue();
        assertEquals("testKey", removalEvent.getKey());
        assertNull(removalEvent.getValue());
    }
}
