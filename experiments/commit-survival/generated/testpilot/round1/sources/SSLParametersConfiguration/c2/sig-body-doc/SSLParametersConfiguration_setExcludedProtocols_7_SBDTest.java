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

        // Assert – use reflection to read the private field that stores the split values
        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);
        String[] excluded = (String[]) excludedField.get(config);

        assertNotNull("Excluded protocols array should not be null", excluded);
        assertArrayEquals(
                "The excluded protocols should be split and trimmed correctly",
                new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" },
                excluded);
    }
}
