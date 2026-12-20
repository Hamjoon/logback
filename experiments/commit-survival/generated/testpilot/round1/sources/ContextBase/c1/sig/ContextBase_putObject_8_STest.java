package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBase_putObject_8_STest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener);

        String key = "testKey";
        Object value = new Object();

        // Act – put a non‑null value
        context.putObject(key, value);

        // Assert – the object is stored
        assertSame("Stored object should be the same instance that was put", value, context.getObject(key));

        // Assert – a configuration event was fired with the correct key/value
        ArgumentCaptor<ConfigurationEvent> captor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(listener).onConfigurationEvent(captor.capture());
        ConfigurationEvent firstEvent = captor.getValue();
        assertThat(firstEvent.getKey(), is(key));
        assertThat(firstEvent.getValue(), sameInstance(value));

        // Act – put a null value (should remove the entry)
        context.putObject(key, null);

        // Assert – the object is no longer present
        assertNull("Object should be removed after putting null", context.getObject(key));

        // Assert – a second configuration event was fired with a null value
        Mockito.verify(listener, Mockito.times(2)).onConfigurationEvent(captor.capture());
        ConfigurationEvent secondEvent = captor.getAllValues().get(1);
        assertThat(secondEvent.getKey(), is(key));
        assertThat(secondEvent.getValue(), nullValue());
    }
}
