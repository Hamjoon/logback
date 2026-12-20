package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_STest {

    @Test
    public void testGetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initially no excluded protocols
        assertNull("Expected null when no protocols have been set", config.getExcludedProtocols());

        // set a comma‑separated list with spaces
        config.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String[] protocols = config.getExcludedProtocols();

        // verify parsing and trimming
        assertNotNull("Returned array should not be null after setting value", protocols);
        assertEquals("Expected three protocols after split", 3, protocols.length);
        assertArrayEquals(
                "Parsed protocols do not match expected values",
                new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" },
                protocols
        );

        // ensure the returned array is a defensive copy
        protocols[0] = "MODIFIED";
        String[] protocolsAfterModification = config.getExcludedProtocols();
        assertEquals(
                "Internal state must not be affected by external array modification",
                "TLSv1",
                protocolsAfterModification[0]
        );

        // setting null should reset the property to null
        config.setExcludedProtocols(null);
        assertNull("Expected null after resetting with null", config.getExcludedProtocols());
    }
}
