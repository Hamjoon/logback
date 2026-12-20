package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // set to true and verify
        config.setNeedClientAuth("true");
        assertTrue("needClientAuth should be true after setting \"true\"", config.isNeedClientAuth());

        // set to false and verify
        config.setNeedClientAuth("false");
        assertFalse("needClientAuth should be false after setting \"false\"", config.isNeedClientAuth());

        // set to null (or empty) and verify it resets to null
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", config.isNeedClientAuth());

        config.setNeedClientAuth("");
        assertNull("needClientAuth should be null after setting empty string", config.isNeedClientAuth());
    }
}
