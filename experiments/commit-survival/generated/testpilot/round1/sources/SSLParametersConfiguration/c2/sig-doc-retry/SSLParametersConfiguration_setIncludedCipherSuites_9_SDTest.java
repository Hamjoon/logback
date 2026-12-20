package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with surrounding whitespace
        config.setIncludedCipherSuites(" TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA  ");
        String stored = config.getIncludedCipherSuites();

        // The implementation should trim whitespace and join the values with a single comma
        assertEquals(
                "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA",
                stored);

        // Empty string should result in a null value (clears the setting)
        config.setIncludedCipherSuites("");
        assertNull("Empty string should clear includedCipherSuites", config.getIncludedCipherSuites());

        // Null input should also result in a null value (clears the setting)
        config.setIncludedCipherSuites(null);
        assertNull("Null input should clear includedCipherSuites", config.getIncludedCipherSuites());
    }
}
