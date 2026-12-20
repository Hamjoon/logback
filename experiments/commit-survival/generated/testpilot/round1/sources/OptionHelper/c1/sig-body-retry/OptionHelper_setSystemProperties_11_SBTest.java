package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#setSystemProperties(ContextAware, Properties)}.
 */
public class OptionHelper_setSystemProperties_11_SBTest {

    /**
     * A {@link Properties} implementation that permits {@code null} values.
     * The {@code null} values are stored internally as a private marker object.
     * When {@link #getProperty(String)} is called the marker is translated back
     * to {@code null} so that {@link OptionHelper#setSystemProperties} sees the
     * intended {@code null} value.
     */
    private static final class NullFriendlyProperties extends Properties {
        private static final Object NULL_MARKER = new Object();

        @Override
        public synchronized Object put(Object key, Object value) {
            // Allow null values by substituting a marker object.
            return super.put(key, value == null ? NULL_MARKER : value);
        }

        @Override
        public synchronized String getProperty(String key) {
            Object val = super.get(key);
            return (val == NULL_MARKER) ? null : (String) val;
        }

        @Override
        public synchronized java.util.Set<String> stringPropertyNames() {
            // The default implementation works fine – it just returns the keys.
            return super.stringPropertyNames();
        }
    }

    @Test
    public void testSetSystemProperties() {
        // Arrange
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        String keySet = "optionHelper.test.keySet";
        String valueSet = "someValue";
        String keyClear = "optionHelper.test.keyClear";

        // Ensure a clean environment before the test
        System.clearProperty(keySet);
        System.clearProperty(keyClear);

        Properties props = new NullFriendlyProperties();
        props.setProperty(keySet, valueSet);   // normal property
        props.put(keyClear, null);             // property with null value → should be cleared

        try {
            // Act
            OptionHelper.setSystemProperties(contextAware, props);

            // Assert
            assertEquals("System property should be set to the supplied value",
                    valueSet, System.getProperty(keySet));
            assertNull("System property with null value should be cleared",
                    System.getProperty(keyClear));

            // No errors should have been reported to the ContextAware instance
            Mockito.verify(contextAware, Mockito.never())
                    .addError(Mockito.anyString(), Mockito.any(Throwable.class));
        } finally {
            // Cleanup – restore the original system state
            System.clearProperty(keySet);
            System.clearProperty(keyClear);
        }
    }
}
