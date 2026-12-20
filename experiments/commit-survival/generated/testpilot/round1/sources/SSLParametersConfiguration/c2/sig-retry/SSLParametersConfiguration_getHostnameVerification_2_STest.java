package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_STest {

    @Test
    public void testGetHostnameVerification() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default hostname verification should be disabled (false).
        assertFalse("Default hostname verification should be false", cfg.getHostnameVerification());

        // Enable hostname verification using the boolean setter.
        cfg.setHostnameVerification(true);
        assertTrue("Hostname verification should be true after setting true", cfg.getHostnameVerification());

        // Disable hostname verification explicitly.
        cfg.setHostnameVerification(false);
        assertFalse("Hostname verification should be false after setting false", cfg.getHostnameVerification());
    }
}
