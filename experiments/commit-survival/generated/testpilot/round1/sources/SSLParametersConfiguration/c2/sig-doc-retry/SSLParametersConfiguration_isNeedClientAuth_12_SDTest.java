package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null (no explicit configuration)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // 2. Setting the flag to true via the Boolean setter (using Boolean.valueOf for string‑like input)
        config.setNeedClientAuth(Boolean.valueOf("true"));
        assertEquals("needClientAuth should be TRUE after setting \"true\"",
                     Boolean.TRUE, config.isNeedClientAuth());

        // 3. Setting the flag to false via the Boolean setter
        config.setNeedClientAuth(Boolean.valueOf("false"));
        assertEquals("needClientAuth should be FALSE after setting \"false\"",
                     Boolean.FALSE, config.isNeedClientAuth());

        // 4. Verify case‑insensitivity of the Boolean conversion
        config.setNeedClientAuth(Boolean.valueOf("TrUe"));
        assertEquals("needClientAuth should be TRUE for case‑insensitive \"TrUe\"",
                     Boolean.TRUE, config.isNeedClientAuth());

        // 5. An unrecognised value is interpreted as FALSE by Boolean.valueOf
        config.setNeedClientAuth(Boolean.valueOf("invalid"));
        assertEquals("needClientAuth should be FALSE for an unrecognised value",
                     Boolean.FALSE, config.isNeedClientAuth());
    }
}
