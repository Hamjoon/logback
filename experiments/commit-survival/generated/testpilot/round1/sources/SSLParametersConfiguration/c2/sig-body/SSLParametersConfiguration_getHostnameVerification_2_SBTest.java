package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_getHostnameVerification_2_SBTest {

    @Test
    public void testGetHostnameVerification() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. When the internal field is null the method should return false
        // (the field is null by default, but we set it explicitly for clarity)
        setHostnameVerificationField(config, null);
        assertFalse("Expected false when hostnameVerification is null", config.getHostnameVerification());

        // 2. When the field is Boolean.TRUE the method should return true
        setHostnameVerificationField(config, Boolean.TRUE);
        assertTrue("Expected true when hostnameVerification is true", config.getHostnameVerification());

        // 3. When the field is Boolean.FALSE the method should return false
        setHostnameVerificationField(config, Boolean.FALSE);
        assertFalse("Expected false when hostnameVerification is false", config.getHostnameVerification());
    }

    /**
     * Utility method that uses reflection to set the private {@code hostnameVerification}
     * field of {@link SSLParametersConfiguration}.
     */
    private static void setHostnameVerificationField(SSLParametersConfiguration config, Boolean value) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("hostnameVerification");
        field.setAccessible(true);
        field.set(config, value);
    }
}
