package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#setSystemProperties(ContextAware, Properties)}.
 * The test verifies that each entry in the supplied {@link Properties}
 * instance is copied to the JVM system properties.
 */
public class OptionHelper_setSystemProperties_11_SBTest {

    @Test
    public void testSetSystemProperties() {
        // Arrange: create a mock ContextAware (no behaviour needed for this test)
        ContextAware mockContextAware = org.mockito.Mockito.mock(ContextAware.class);

        // Prepare properties to be set
        Properties props = new Properties();
        props.setProperty("optHelper.test.key1", "value1");
        props.setProperty("optHelper.test.key2", "value2");

        // Preserve any existing system properties with the same keys so we can restore them later
        String originalValue1 = System.getProperty("optHelper.test.key1");
        String originalValue2 = System.getProperty("optHelper.test.key2");

        try {
            // Act: invoke the method under test
            OptionHelper.setSystemProperties(mockContextAware, props);

            // Assert: the system properties have been set to the expected values
            assertEquals("value1", System.getProperty("optHelper.test.key1"));
            assertEquals("value2", System.getProperty("optHelper.test.key2"));
        } finally {
            // Clean‑up: restore original system property values (or clear them if they were absent)
            if (originalValue1 != null) {
                System.setProperty("optHelper.test.key1", originalValue1);
            } else {
                System.clearProperty("optHelper.test.key1");
            }
            if (originalValue2 != null) {
                System.setProperty("optHelper.test.key2", originalValue2);
            } else {
                System.clearProperty("optHelper.test.key2");
            }
        }
    }
}
