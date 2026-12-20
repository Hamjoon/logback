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
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Use reflection to obtain the private field that stores the flag
        Field hostnameVerificationField = SSLParametersConfiguration.class
                .getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // Act: set the flag to true, then to false
        config.setHostnameVerification(true);
        boolean afterTrue = (boolean) hostnameVerificationField.get(config);
        config.setHostnameVerification(false);
        boolean afterFalse = (boolean) hostnameVerificationField.get(config);

        // Assert: the field reflects the values we set
        assertTrue("Hostname verification should be true after setting true", afterTrue);
        assertFalse("Hostname verification should be false after setting false", afterFalse);
    }
}
