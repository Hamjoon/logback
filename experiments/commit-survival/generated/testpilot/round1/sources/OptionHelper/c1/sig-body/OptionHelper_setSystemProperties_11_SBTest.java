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

        Properties props = new Properties();
        props.setProperty(keySet, valueSet);   // normal property
        props.put(keyClear, null);            // property with null value → should be cleared

        try {
            // Act
            OptionHelper.setSystemProperties(contextAware, props);

            // Assert
            assertEquals("System property should be set to the supplied value", valueSet,
                    System.getProperty(keySet));
            assertNull("System property with null value should be cleared", System.getProperty(keyClear));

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
