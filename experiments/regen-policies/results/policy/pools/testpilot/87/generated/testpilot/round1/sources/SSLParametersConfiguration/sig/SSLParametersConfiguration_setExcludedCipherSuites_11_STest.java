package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list with surrounding spaces
        String input = " TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA  ,  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 ";
        cfg.setExcludedCipherSuites(input);

        // Access the private field that stores the parsed values
        Field field = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        field.setAccessible(true);
        String[] result = (String[]) field.get(cfg);

        // Expected array – trimmed values, order preserved
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        };
        assertArrayEquals("The excluded cipher suites should be parsed and trimmed correctly",
                expected, result);

        // 2. Null input should clear the configuration (field becomes null)
        cfg.setExcludedCipherSuites(null);
        Object cleared = field.get(cfg);
        assertNull("Setting null should clear the excludedCipherSuites field", cleared);
    }
}
