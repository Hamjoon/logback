package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no excluded protocols are defined → should return null
        assertNull("Expected null when no excluded protocols have been set", config.getExcludedProtocols());

        // 2. Set a simple comma‑separated list and verify the getter returns exactly what was set
        String simpleList = "TLSv1,TLSv1.1";
        config.setExcludedProtocols(simpleList);
        assertEquals("Getter should return the exact string that was set", simpleList, config.getExcludedProtocols());

        // 3. Set a list containing whitespace around entries – the getter should preserve the original string
        //    (SSLParametersConfiguration does not trim the value; it stores it verbatim)
        String whitespaceList = " TLSv1 , TLSv1.2 ";
        config.setExcludedProtocols(whitespaceList);
        assertEquals("Getter should preserve whitespace as stored", whitespaceList, config.getExcludedProtocols());
    }
}
