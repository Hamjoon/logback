package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SSLParametersConfiguration#setIncludedCipherSuites(String)} method.
 * The test verifies that the supplied string is stored correctly in the private
 * {@code includedCipherSuites} field and that the public {@code getIncludedCipherSuitesArray()}
 * accessor returns the expected split array. It also checks the handling of a {@code null}
 * argument.
 */
public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBTest {

    @Test
    public void testSetIncludedCipherSuites() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // --------------------------------------------------------------------
        // 1. Normal, comma‑separated list
        // --------------------------------------------------------------------
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setIncludedCipherSuites(cipherList);

        // Verify the private field holds exactly the string we passed.
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedCipherSuites");
        field.setAccessible(true);
        String storedValue = (String) field.get(cfg);
        assertEquals("The private field should contain the original string", cipherList, storedValue);

        // Verify the public getter returns the correctly split array.
        // The public API that returns the array is getIncludedCipherSuitesArray().
        String[] expectedArray = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals("Getter should return a split array",
                expectedArray, cfg.getIncludedCipherSuitesArray());

        // --------------------------------------------------------------------
        // 2. Null argument – should clear the field and the getter should return null
        // --------------------------------------------------------------------
        cfg.setIncludedCipherSuites(null);
        assertNull("Private field should be null after setting null", field.get(cfg));
        assertNull("Getter should return null after setting null", cfg.getIncludedCipherSuitesArray());
    }
}
