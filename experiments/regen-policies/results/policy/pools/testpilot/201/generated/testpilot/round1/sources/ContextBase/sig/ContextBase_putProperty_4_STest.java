package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange: create a ContextBase and attach a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addListener(listener);

        // Act: put a property into the context
        context.putProperty("myKey", "myValue");

        // Assert 1: the property is stored and retrievable
        assertEquals("myValue", context.getProperty("myKey"));

        // Assert 2: the listener receives a PROPERTY_CHANGE event with the correct data
        ArgumentCaptor<ConfigurationEvent> eventCaptor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(listener).onConfigurationEvent(eventCaptor.capture());

        ConfigurationEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getPropertyName(), is("myKey"));
        assertThat(capturedEvent.getPropertyValue(), is("myValue"));
        assertThat(capturedEvent.getType(), is(Type.PROPERTY_CHANGE));
    }
}
