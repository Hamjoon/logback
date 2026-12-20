package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ssl.SSLParameters;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_setHostnameVerification_3_STest {

    @Test
    public void testSetHostnameVerification() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // -----------------------------------------------------------------
        // 1. Verify the default behaviour (hostname verification disabled)
        // -----------------------------------------------------------------
        SSLParameters defaultParams = new SSLParameters();
        config.configure(defaultParams);
        // When hostname verification is off, the endpoint identification algorithm must be null
        assertNull("Endpoint identification algorithm should be null by default",
                defaultParams.getEndpointIdentificationAlgorithm());

        // ---------------------------------------------------------------
        // 2. Enable hostname verification and verify the applied configuration
        // ---------------------------------------------------------------
        config.setHostnameVerification(true);
        SSLParameters enabledParams = new SSLParameters();
        config.configure(enabledParams);
        // Enabling hostname verification should set the algorithm to "HTTPS"
        assertEquals("Endpoint identification algorithm should be 'HTTPS' when hostname verification is enabled",
                "HTTPS", enabledParams.getEndpointIdentificationAlgorithm());

        // ---------------------------------------------------------------
        // 3. Disable hostname verification again and verify the change
        // ---------------------------------------------------------------
        config.setHostnameVerification(false);
        SSLParameters disabledParams = new SSLParameters();
        config.configure(disabledParams);
        // Disabling hostname verification should clear the algorithm (null)
        assertNull("Endpoint identification algorithm should be null after disabling hostname verification",
                disabledParams.getEndpointIdentificationAlgorithm());
    }
}
