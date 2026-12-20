package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_STest {

    @Test
    public void testSetIncludedCipherSuites() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with surrounding whitespace
        String input = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA ";
        config.setIncludedCipherSuites(input);

        String[] actual = (String[]) getPrivateField(config, "includedCipherSuites");
        assertArrayEquals(
                new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" },
                actual);

        // Null input should clear the configuration (resulting in a null field)
        config.setIncludedCipherSuites(null);
        assertNull(getPrivateField(config, "includedCipherSuites"));
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
