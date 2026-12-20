package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link ContextUtil#addProperties(java.util.Properties)}.
 */
public class ContextUtil_addProperties_1_STest {

    @Test
    public void testAddProperties() {
        // Arrange: an empty Properties instance
        Properties props = new Properties();

        // Act: invoke the method under test
        ContextUtil.addProperties(props);

        // Assert: a known system property must be present
        assertNotNull("System property java.version should be added",
                props.getProperty("java.version"));

        // Assert: HOSTNAME and PID keys defined in CoreConstants must be present
        String hostname = props.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("HOSTNAME property should be added", hostname);
        assertFalse("HOSTNAME property should not be empty", hostname.trim().isEmpty());

        String pid = props.getProperty(CoreConstants.PID_KEY);
        assertNotNull("PID property should be added", pid);
        assertFalse("PID property should not be empty", pid.trim().isEmpty());
    }
}
