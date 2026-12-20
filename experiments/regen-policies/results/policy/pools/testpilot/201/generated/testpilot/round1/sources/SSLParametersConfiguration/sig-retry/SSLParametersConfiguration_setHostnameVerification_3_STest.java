package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLParametersConfiguration#setHostnameVerification(boolean)}.
 */
public class SSLParametersConfiguration_setHostnameVerification_3_STest {

    @Test
    public void testSetHostnameVerification() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Verify the default behaviour (no hostname verification).
        SSLParameters defaultParams = new SSLParameters();
        config.configure(defaultParams);
        assertNull("Endpoint identification algorithm should be null by default",
                defaultParams.getEndpointIdentificationAlgorithm());

        // 2. Enable hostname verification and verify that the algorithm is set to \"HTTPS\".
        config.setHostnameVerification(true);
        SSLParameters enabledParams = new SSLParameters();
        config.configure(enabledParams);
        assertEquals("Endpoint identification algorithm should be 'HTTPS' when hostname verification is enabled",
                "HTTPS", enabledParams.getEndpointIdentificationAlgorithm());

        // 3. Disable hostname verification again and verify that the algorithm is cleared.
        config.setHostnameVerification(false);
        SSLParameters disabledParams = new SSLParameters();
        config.configure(disabledParams);
        assertNull("Endpoint identification algorithm should be null when hostname verification is disabled",
                disabledParams.getEndpointIdentificationAlgorithm());
    }
}
