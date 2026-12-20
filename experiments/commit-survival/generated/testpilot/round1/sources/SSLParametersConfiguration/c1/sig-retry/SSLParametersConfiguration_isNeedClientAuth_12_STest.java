package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertTrue("needClientAuth should be true after setting Boolean.TRUE", config.isNeedClientAuth());

        // set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertFalse("needClientAuth should be false after setting Boolean.FALSE", config.isNeedClientAuth());

        // set to null and verify it resets to null
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", config.isNeedClientAuth());
    }
}
