package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_removeObject_10_STest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener);

        String key = "testKey";
        String value = "testValue";

        // Put an object so that it can be removed later
        context.putObject(key, value);
        assertEquals("Object should be stored", value, context.getObject(key));

        // Act: remove the object (method returns void in this Logback version)
        context.removeObject(key);

        // Assert: the key should no longer be present in the context
        assertNull("Object should be removed from the context", context.getObject(key));

        // Verify that a REMOVE ConfigurationEvent was fired to the listener
        ArgumentCaptor<ConfigurationEvent> eventCaptor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        verify(listener, times(1)).onConfigurationEvent(eventCaptor.capture());

        ConfigurationEvent capturedEvent = eventCaptor.getValue();

        // In this Logback version the fields are public, not accessed via getters
        assertEquals("Event type should be REMOVE", ConfigurationEvent.Type.REMOVE, capturedEvent.type);
        assertEquals("Event key should match", key, capturedEvent.key);
        assertEquals("Event value should be the removed object", value, capturedEvent.value);
    }
}
