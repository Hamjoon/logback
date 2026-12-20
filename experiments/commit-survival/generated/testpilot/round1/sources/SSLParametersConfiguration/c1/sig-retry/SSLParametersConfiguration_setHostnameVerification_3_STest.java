package ch.qos.logback.core.net.ssl;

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

        // By default the flag should be false (the field is a Boolean and may be null)
        Boolean defaultValue = (Boolean) hvField.get(cfg);
        assertTrue("Default hostnameVerification should be false (null treated as false)",
                defaultValue == null || Boolean.FALSE.equals(defaultValue));

        // Set to true and verify the internal state changes accordingly
        cfg.setHostnameVerification(true);
        Boolean afterTrue = (Boolean) hvField.get(cfg);
        assertEquals("hostnameVerification should be true after setting true", Boolean.TRUE, afterTrue);

        // Set back to false and verify again
        cfg.setHostnameVerification(false);
        Boolean afterFalse = (Boolean) hvField.get(cfg);
        assertEquals("hostnameVerification should be false after setting false", Boolean.FALSE, afterFalse);
    }
}
