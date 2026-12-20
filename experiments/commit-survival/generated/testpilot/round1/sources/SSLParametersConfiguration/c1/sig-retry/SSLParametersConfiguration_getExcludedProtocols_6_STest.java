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
        String protocols = config.getExcludedProtocols();

        // verify that the value is stored and trimmed correctly
        assertNotNull("Returned value should not be null after setting", protocols);
        // the implementation is expected to trim each token and join them with commas
        assertEquals(
                "Parsed protocols do not match expected trimmed, comma‑separated value",
                "TLSv1,TLSv1.1,TLSv1.2",
                protocols
        );

        // setting null should reset the property to null
        config.setExcludedProtocols(null);
        assertNull("Expected null after resetting with null", config.getExcludedProtocols());
    }
}
