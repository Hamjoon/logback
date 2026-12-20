package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setHostnameVerification(boolean)}.
 */
public class SSLParametersConfiguration_setHostnameVerification_3_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Use reflection to obtain the private field that stores the flag.
        // The field is declared as {@code java.lang.Boolean}, not primitive boolean.
        Field hostnameVerificationField = SSLParametersConfiguration.class
                .getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // Act & Assert: set to true and verify the internal state
        config.setHostnameVerification(true);
        Boolean storedTrue = (Boolean) hostnameVerificationField.get(config);
        assertNotNull("hostnameVerification should not be null after setting true", storedTrue);
        assertTrue("hostnameVerification should be true after setting true", storedTrue);

        // Act & Assert: set to false and verify the internal state
        config.setHostnameVerification(false);
        Boolean storedFalse = (Boolean) hostnameVerificationField.get(config);
        assertNotNull("hostnameVerification should not be null after setting false", storedFalse);
        assertFalse("hostnameVerification should be false after setting false", storedFalse);
    }
}
