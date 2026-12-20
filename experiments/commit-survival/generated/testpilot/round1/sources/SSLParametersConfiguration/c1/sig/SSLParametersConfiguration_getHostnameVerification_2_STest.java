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

        // explicit true
        config.setHostnameVerification("true");
        assertTrue("Hostname verification should be true after setting \"true\"", config.getHostnameVerification());

        // explicit false
        config.setHostnameVerification("false");
        assertFalse("Hostname verification should be false after setting \"false\"", config.getHostnameVerification());

        // case‑insensitive true
        config.setHostnameVerification("TrUe");
        assertTrue("Hostname verification should be true for case‑insensitive \"TrUe\"", config.getHostnameVerification());

        // invalid value should be interpreted as false
        config.setHostnameVerification("invalid");
        assertFalse("Hostname verification should be false for an unrecognised value", config.getHostnameVerification());
    }
}
