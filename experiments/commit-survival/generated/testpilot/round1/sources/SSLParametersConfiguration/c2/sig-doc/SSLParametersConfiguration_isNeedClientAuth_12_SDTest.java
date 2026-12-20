package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null (no explicit configuration)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // 2. Setting the flag to true via the string setter
        config.setNeedClientAuth("true");
        assertEquals("needClientAuth should be TRUE after setting \"true\"", Boolean.TRUE, config.isNeedClientAuth());

        // 3. Setting the flag to false via the string setter
        config.setNeedClientAuth("false");
        assertEquals("needClientAuth should be FALSE after setting \"false\"", Boolean.FALSE, config.isNeedClientAuth());

        // 4. Verify case‑insensitivity of the setter
        config.setNeedClientAuth("TrUe");
        assertEquals("needClientAuth should be TRUE for case‑insensitive \"TrUe\"", Boolean.TRUE, config.isNeedClientAuth());

        // 5. An unrecognised value is interpreted as FALSE by OptionHelper.toBoolean
        config.setNeedClientAuth("invalid");
        assertEquals("needClientAuth should be FALSE for an unrecognised value", Boolean.FALSE, config.isNeedClientAuth());
    }
}
