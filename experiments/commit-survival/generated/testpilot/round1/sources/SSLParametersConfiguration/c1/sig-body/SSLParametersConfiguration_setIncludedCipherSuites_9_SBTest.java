package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBTest {

    @Test
    public void testSetIncludedCipherSuites() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // First, set a non‑null comma‑separated list and verify the private field is updated.
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);

        Field field = SSLParametersConfiguration.class.getDeclaredField("includedCipherSuites");
        field.setAccessible(true);
        Object value = field.get(config);
        assertEquals("The includedCipherSuites field should contain the exact string that was set",
                cipherList, value);

        // Next, set the value to null and verify the field becomes null.
        config.setIncludedCipherSuites(null);
        Object nullValue = field.get(config);
        assertNull("The includedCipherSuites field should be null after setting null", nullValue);
    }
}
