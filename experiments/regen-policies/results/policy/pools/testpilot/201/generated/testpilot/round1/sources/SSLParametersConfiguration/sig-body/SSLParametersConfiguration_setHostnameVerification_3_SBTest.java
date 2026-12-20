package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setHostnameVerification_3_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Verify default (if any) by reading the field directly
        Field hostnameVerificationField = SSLParametersConfiguration.class
                .getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // First set to true and verify
        config.setHostnameVerification(true);
        boolean valueAfterTrue = (Boolean) hostnameVerificationField.get(config);
        assertTrue("hostnameVerification should be true after setting true", valueAfterTrue);

        // Then set to false and verify
        config.setHostnameVerification(false);
        boolean valueAfterFalse = (Boolean) hostnameVerificationField.get(config);
        assertFalse("hostnameVerification should be false after setting false", valueAfterFalse);
    }
}
