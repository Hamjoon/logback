package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no client‑auth requirement is defined → null.
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Configure the instance to *require* client authentication.
        config.setNeedClientAuth("true");
        assertEquals("needClientAuth should be TRUE after setting \"true\"",
                Boolean.TRUE, config.isNeedClientAuth());

        // Re‑configure the instance to *not* require client authentication.
        config.setNeedClientAuth("false");
        assertEquals("needClientAuth should be FALSE after setting \"false\"",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
