package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBTest {

    @Test
    public void testGetExcludedCipherSuites() throws Exception {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default the excludedCipherSuites property should be null.
        assertNull("The default value of excludedCipherSuites must be null", config.getExcludedCipherSuites());

        // 2. Set a known value using the public setter if it exists,
        //    otherwise fall back to direct field injection via reflection.
        String expected = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";

        try {
            // Preferred: use the public setter.
            config.getClass()
                  .getMethod("setExcludedCipherSuites", String.class)
                  .invoke(config, expected);
        } catch (NoSuchMethodException nsme) {
            // No public setter – manipulate the private field directly.
            java.lang.reflect.Field field = SSLParametersConfiguration.class
                    .getDeclaredField("excludedCipherSuites");
            field.setAccessible(true);
            field.set(config, expected);
        }

        // 3. Verify that the getter returns exactly the value we set.
        assertEquals("Getter should return the value that was set", expected, config.getExcludedCipherSuites());
    }
}
