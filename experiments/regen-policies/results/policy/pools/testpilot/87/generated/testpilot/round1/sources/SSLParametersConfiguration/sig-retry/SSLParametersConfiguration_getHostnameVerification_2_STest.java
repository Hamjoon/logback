package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getHostnameVerification_2_STest {

    @Test
    public void testGetHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default (no value set) should be false
        assertFalse("Hostname verification should be disabled by default", cfg.getHostnameVerification());

        // explicit true should enable verification
        cfg.setHostnameVerification(true);
        assertTrue("Hostname verification should be enabled for true", cfg.getHostnameVerification());

        // explicit false should disable verification
        cfg.setHostnameVerification(false);
        assertFalse("Hostname verification should be disabled for false", cfg.getHostnameVerification());
    }
}
