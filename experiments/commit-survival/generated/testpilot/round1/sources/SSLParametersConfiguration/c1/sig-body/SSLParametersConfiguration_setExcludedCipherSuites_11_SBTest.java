package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state – nothing set
        assertNull("Excluded cipher suites string should be null before setting", config.getExcludedCipherSuites());
        assertNull("Excluded cipher suites array should be null before setting", config.getExcludedCipherSuitesArray());

        // normal comma‑separated list
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherList);
        assertEquals("The raw string should be stored unchanged", cipherList, config.getExcludedCipherSuites());

        String[] expectedArray = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals("The parsed array should contain the two cipher suites", expectedArray,
                config.getExcludedCipherSuitesArray());

        // list with whitespace and empty entries – OptionHelper should trim and ignore empties
        String cipherListWithSpaces = "  TLS_RSA_WITH_AES_128_CBC_SHA  , ,TLS_RSA_WITH_AES_256_CBC_SHA  ";
        config.setExcludedCipherSuites(cipherListWithSpaces);
        assertEquals("The raw string should be stored unchanged even with spaces", cipherListWithSpaces,
                config.getExcludedCipherSuites());

        String[] expectedArrayTrimmed = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals("The parsed array should trim whitespace and skip empty entries",
                expectedArrayTrimmed, config.getExcludedCipherSuitesArray());

        // null input – should reset to null
        config.setExcludedCipherSuites(null);
        assertNull("Setting null should clear the string", config.getExcludedCipherSuites());
        assertNull("Setting null should clear the parsed array", config.getExcludedCipherSuitesArray());
    }
}
