package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setHostnameVerification_3_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Use reflection to access the private 'hostnameVerification' field
        Field hostnameVerificationField = SSLParametersConfiguration.class
                .getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // Act & Assert: set to true and verify
        config.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true",
                (Boolean) hostnameVerificationField.get(config));

        // Act & Assert: set to false and verify
        config.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false",
                (Boolean) hostnameVerificationField.get(config));
    }
}
