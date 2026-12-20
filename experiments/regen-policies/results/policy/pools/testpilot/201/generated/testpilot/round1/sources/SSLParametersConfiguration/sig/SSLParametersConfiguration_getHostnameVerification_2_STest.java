package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_STest {

    @Test
    public void testGetHostnameVerification() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default value should be false
        assertFalse("Default hostname verification should be false", config.getHostnameVerification());

        // explicit true (lower‑case)
        config.setHostnameVerification("true");
        assertTrue("Hostname verification should be true for \"true\"", config.getHostnameVerification());

        // explicit false (upper‑case)
        config.setHostnameVerification("FALSE");
        assertFalse("Hostname verification should be false for \"FALSE\"", config.getHostnameVerification());

        // mixed case true
        config.setHostnameVerification("TrUe");
        assertTrue("Hostname verification should be true for mixed‑case \"TrUe\"", config.getHostnameVerification());

        // an invalid value should be interpreted as false
        config.setHostnameVerification("invalid");
        assertFalse("Hostname verification should be false for an unrecognised value", config.getHostnameVerification());
    }
}
