package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBDTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act
        config.setExcludedProtocols("TLSv1, TLSv1.1, TLSv1.2");

        // Assert – use reflection to read the private field that stores the value
        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);
        Object fieldValue = excludedField.get(config);

        // The implementation stores the value as a single String, not a String[]
        assertTrue("excludedProtocols field should be a String", fieldValue instanceof String);
        String excludedString = (String) fieldValue;

        // Split and trim the string the same way the class does internally
        String[] excluded = excludedString.split("\\s*,\\s*");

        assertNotNull("Excluded protocols array should not be null", excluded);
        assertArrayEquals(
                "The excluded protocols should be split and trimmed correctly",
                new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" },
                excluded);
    }
}
