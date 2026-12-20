package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Setting the flag to true via the Boolean setter
        config.setNeedClientAuth(Boolean.TRUE);
        assertTrue("needClientAuth should be true after setting Boolean.TRUE", config.isNeedClientAuth());

        // Setting the flag to false via the Boolean setter
        config.setNeedClientAuth(Boolean.FALSE);
        assertFalse("needClientAuth should be false after setting Boolean.FALSE", config.isNeedClientAuth());
    }
}
