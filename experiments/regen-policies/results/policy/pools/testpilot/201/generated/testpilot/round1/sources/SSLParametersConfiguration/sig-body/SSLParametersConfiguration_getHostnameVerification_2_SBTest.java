package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_SBTest {

    @Test
    public void testGetHostnameVerification() {
        // Create a fresh configuration – hostnameVerification is initially null
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // When the internal flag is null the method must return false
        assertFalse("Default hostname verification should be false", config.getHostnameVerification());

        // Set the flag to true via the public setter and verify the getter reflects it
        config.setHostnameVerification("true");
        assertTrue("Hostname verification should be true after setting \"true\"", config.getHostnameVerification());

        // Set the flag to false and verify again
        config.setHostnameVerification("false");
        assertFalse("Hostname verification should be false after setting \"false\"", config.getHostnameVerification());

        // Verify that the setter is case‑insensitive (e.g., \"TrUe\")
        config.setHostnameVerification("TrUe");
        assertTrue("Hostname verification should be true for mixed‑case \"TrUe\"", config.getHostnameVerification());
    }
}
