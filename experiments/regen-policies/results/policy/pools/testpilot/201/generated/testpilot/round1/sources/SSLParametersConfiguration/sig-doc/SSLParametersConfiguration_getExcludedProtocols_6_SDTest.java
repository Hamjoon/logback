package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no excluded protocols are defined.
        assertNull("Expected null when no excluded protocols have been set", config.getExcludedProtocols());

        // Set a comma‑separated list of protocols and verify the getter returns exactly that string.
        String protocols = "TLSv1,TLSv1.2";
        config.setExcludedProtocols(protocols);
        assertEquals("Getter should return the value set via setter", protocols, config.getExcludedProtocols());

        // Setting the property to null should clear the value.
        config.setExcludedProtocols(null);
        assertNull("Getter should return null after the property is cleared", config.getExcludedProtocols());
    }
}
