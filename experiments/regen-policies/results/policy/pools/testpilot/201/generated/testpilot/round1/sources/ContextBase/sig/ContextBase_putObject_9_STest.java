package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_putObject_9_STest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addListener(listener);
        String key = "testKey";
        String value = "testValue";

        // Act
        context.putObject(key, value);

        // Assert – value is stored and retrievable
        assertEquals("The value retrieved from the context must match the one put in.", value, context.getObject(key));

        // Assert – listener receives a SET event with the correct key/value
        Mockito.verify(listener).onConfigurationEvent(Mockito.argThat(event ->
                event.getKey().equals(key) &&
                event.getValue().equals(value) &&
                event.getType() == ConfigurationEvent.Type.SET));

        // Assert – putting a null key should throw IllegalArgumentException
        try {
            context.putObject(null, "anyValue");
            fail("Expected IllegalArgumentException when key is null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
