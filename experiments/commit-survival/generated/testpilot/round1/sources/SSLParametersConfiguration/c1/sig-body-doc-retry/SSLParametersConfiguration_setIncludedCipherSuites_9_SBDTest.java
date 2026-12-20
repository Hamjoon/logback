package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedCipherSuites(String)}.
 */
public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBDTest {

    @Test
    public void testSetIncludedCipherSuites() throws Exception {
        // Arrange: create the configuration object.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of cipher suite names (including spaces).
        String cipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherSuites);

        // Assert: the private field 'includedCipherSuites' must contain the trimmed values.
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedCipherSuites");
        field.setAccessible(true);
        Object rawValue = field.get(config);

        // The implementation may store the value as a String or as a String[].
        // Normalise it to a String[] for the assertions.
        String[] actual;
        if (rawValue instanceof String) {
            // Split on commas and trim each element.
            actual = ((String) rawValue).split("\\s*,\\s*");
        } else if (rawValue instanceof String[]) {
            actual = (String[]) rawValue;
        } else {
            fail("Unexpected type for includedCipherSuites: " + 
                 (rawValue == null ? "null" : rawValue.getClass()));
            return; // unreachable, but keeps the compiler happy
        }

        // Verify that the array has the expected length and contents.
        assertNotNull("includedCipherSuites should not be null after setting a value", actual);
        assertEquals("There should be exactly two cipher suites parsed", 2, actual.length);
        assertThat("Parsed cipher suites should be trimmed and in the original order",
                actual, Matchers.arrayContaining(
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA"));
    }
}
