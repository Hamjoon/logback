package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_STest {

    @Test
    public void testGetHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default (no value set) should be false
        assertFalse("Hostname verification should be disabled by default", cfg.getHostnameVerification());

        // explicit true (different capitalisations) should enable verification
        cfg.setHostnameVerification("true");
        assertTrue("Hostname verification should be enabled for \"true\"", cfg.getHostnameVerification());

        cfg.setHostnameVerification("TrUe");
        assertTrue("Hostname verification should be enabled for case‑insensitive \"TrUe\"", cfg.getHostnameVerification());

        // explicit false should disable verification
        cfg.setHostnameVerification("false");
        assertFalse("Hostname verification should be disabled for \"false\"", cfg.getHostnameVerification());

        // empty string should be treated as false
        cfg.setHostnameVerification("");
        assertFalse("Hostname verification should be disabled for empty string", cfg.getHostnameVerification());

        // null should be treated as false
        cfg.setHostnameVerification(null);
        assertFalse("Hostname verification should be disabled for null", cfg.getHostnameVerification());
    }
}
