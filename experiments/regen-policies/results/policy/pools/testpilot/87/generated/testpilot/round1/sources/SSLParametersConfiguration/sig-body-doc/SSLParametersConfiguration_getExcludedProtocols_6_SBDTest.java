package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBDTest {

    @Test
    public void testGetExcludedProtocols() throws Exception {
        // Arrange: create the configuration instance and inject a known value
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The field name in the actual Logback source is "excludedProtocols"
        // (a String that holds a comma‑separated list). Use reflection to set it.
        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);
        String expected = "TLSv1,TLSv1.1";
        excludedField.set(config, expected);

        // Act: retrieve the value via the public getter
        String actual = config.getExcludedProtocols();

        // Assert: the getter must return exactly the value we injected
        assertEquals("The getter should return the value set in the private field",
                     expected, actual);
    }
}
