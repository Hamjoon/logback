package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setHostnameVerification(boolean)}.
 */
public class SSLParametersConfiguration_setHostnameVerification_3_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create the configuration object
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Access the private field that stores the hostname verification flag
        Field hvField = SSLParametersConfiguration.class.getDeclaredField("hostnameVerification");
        hvField.setAccessible(true);

        // By default the flag should be false (the default value in the class)
        assertFalse("Default hostnameVerification should be false", (boolean) hvField.get(cfg));

        // Set to true and verify the internal state changes accordingly
        cfg.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true", (boolean) hvField.get(cfg));

        // Set back to false and verify again
        cfg.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false", (boolean) hvField.get(cfg));
    }
}
