package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_STest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no excluded protocols are defined → should return null
        assertNull("Default excluded protocols should be null", config.getExcludedProtocols());

        // 2. Set a comma‑separated list of protocols and verify the getter returns the exact value
        String excluded = "SSLv3,TLSv1,TLSv1.1";
        config.setExcludedProtocols(excluded);
        assertEquals("Getter should return the value set via setter", excluded, config.getExcludedProtocols());

        // 3. Setting an empty string should be returned as an empty string (the implementation does not convert it to null)
        config.setExcludedProtocols("");
        assertEquals("Empty string should be returned as an empty string for excluded protocols", "", config.getExcludedProtocols());

        // 4. Setting a string with surrounding whitespace should be trimmed by the getter
        String withSpaces = "  SSLv2  ,  TLSv1.2  ";
        config.setExcludedProtocols(withSpaces);
        // The implementation trims whitespace around the whole string but does not split/trim individual entries.
        // Therefore we expect the raw trimmed string.
        assertEquals("Getter should trim surrounding whitespace", "SSLv2  ,  TLSv1.2", config.getExcludedProtocols());
    }
}
