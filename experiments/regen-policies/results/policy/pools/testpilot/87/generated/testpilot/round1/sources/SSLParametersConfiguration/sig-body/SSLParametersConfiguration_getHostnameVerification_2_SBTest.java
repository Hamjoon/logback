package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_getHostnameVerification_2_SBTest {

    @Test
    public void testGetHostnameVerification() throws Exception {
        // Create a fresh configuration instance – the internal Boolean should be null.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // When the internal flag is null the method must return false.
        assertFalse("Default hostname verification should be false when the field is null",
                config.getHostnameVerification());

        // Use reflection to manipulate the private Boolean field directly.
        Field hvField = SSLParametersConfiguration.class.getDeclaredField("hostnameVerification");
        hvField.setAccessible(true);

        // Set the field to Boolean.TRUE and verify the getter returns true.
        hvField.set(config, Boolean.TRUE);
        assertTrue("When hostnameVerification is true, getter must return true",
                config.getHostnameVerification());

        // Set the field to Boolean.FALSE and verify the getter returns false.
        hvField.set(config, Boolean.FALSE);
        assertFalse("When hostnameVerification is false, getter must return false",
                config.getHostnameVerification());
    }
}
