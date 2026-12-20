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
 * Tests for {@link ContextBase#putProperty(String, String)}.
 */
public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "testKey";
        String firstValue = "firstValue";
        String secondValue = "secondValue";

        // No property initially
        assertNull("Property should be absent before any put", context.getProperty(key));

        // Add a listener to capture configuration events
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addListener(listener);

        // Act – first put
        context.putProperty(key, firstValue);

        // Assert – property stored
        assertEquals("Property should be stored after first put", firstValue, context.getProperty(key));

        // Verify listener received a PROPERTY_CHANGE event with correct data
        Mockito.verify(listener).onConfigurationEvent(Mockito.argThat(event ->
                event.getType() == ConfigurationEvent.Type.PROPERTY_CHANGE &&
                key.equals(event.getPropertyName()) &&
                firstValue.equals(event.getPropertyValue())
        ));

        // Act – second put (override existing value)
        context.putProperty(key, secondValue);

        // Assert – property overridden
        assertEquals("Property should be overridden by second put", secondValue, context.getProperty(key));

        // Verify listener received a second PROPERTY_CHANGE event with the new value
        Mockito.verify(listener, Mockito.times(2)).onConfigurationEvent(Mockito.argThat(event ->
                event.getType() == ConfigurationEvent.Type.PROPERTY_CHANGE &&
                key.equals(event.getPropertyName()) &&
                secondValue.equals(event.getPropertyValue())
        ));

        // Act – remove property by putting null
        context.putProperty(key, null);

        // Assert – property removed
        assertNull("Property should be removed after putting null", context.getProperty(key));

        // Verify listener received a PROPERTY_CHANGE event with a null value
        Mockito.verify(listener, Mockito.times(3)).onConfigurationEvent(Mockito.argThat(event ->
                event.getType() == ConfigurationEvent.Type.PROPERTY_CHANGE &&
                key.equals(event.getPropertyName()) &&
                event.getPropertyValue() == null
        ));
    }
}
