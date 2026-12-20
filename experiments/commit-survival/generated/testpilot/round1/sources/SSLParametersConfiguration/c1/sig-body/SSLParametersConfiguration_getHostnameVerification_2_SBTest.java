package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_SBTest {

    @Test
    public void testGetHostnameVerification() {
        // Create a fresh configuration – the internal Boolean should be null.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // When the internal flag is null the method must return false.
        assertFalse("Hostname verification should be false when not configured", config.getHostnameVerification());

        // Configure the flag to true via the public setter (accepts a String).
        config.setHostnameVerification("true");
        assertTrue("Hostname verification should be true after setting to \"true\"", config.getHostnameVerification());

        // Configure the flag to false via the public setter.
        config.setHostnameVerification("false");
        assertFalse("Hostname verification should be false after setting to \"false\"", config.getHostnameVerification());
    }
}
