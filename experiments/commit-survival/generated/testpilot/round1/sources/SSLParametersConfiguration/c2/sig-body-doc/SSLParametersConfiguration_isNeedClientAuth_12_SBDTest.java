package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Setting the flag to true via the string setter
        config.setNeedClientAuth("true");
        assertTrue("needClientAuth should be true after setting \"true\"", config.isNeedClientAuth());

        // Setting the flag to false via the string setter
        config.setNeedClientAuth("false");
        assertFalse("needClientAuth should be false after setting \"false\"", config.isNeedClientAuth());
    }
}
