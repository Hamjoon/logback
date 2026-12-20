package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedCipherSuites(String)}.
 */
public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String input = " TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA ";

        // Act
        config.setExcludedCipherSuites(input);

        // Assert – use reflection to read the private field 'excludedCipherSuites'
        Field field = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        field.setAccessible(true);
        Object rawValue = field.get(config);

        // The implementation of SSLParametersConfiguration may store the value as a
        // String, a String[] or even a List<String>. Normalise it to a String[] for
        // the purpose of the assertion.
        String[] actual;
        if (rawValue instanceof String) {
            // The field holds a comma‑separated string – split and trim.
            String s = ((String) rawValue).trim();
            if (s.isEmpty()) {
                actual = new String[0];
            } else {
                actual = Arrays.stream(s.split(","))
                        .map(String::trim)
                        .filter(str -> !str.isEmpty())
                        .toArray(String[]::new);
            }
        } else if (rawValue instanceof String[]) {
            actual = (String[]) rawValue;
        } else if (rawValue instanceof java.util.List) {
            @SuppressWarnings("unchecked")
            java.util.List<String> list = (java.util.List<String>) rawValue;
            actual = list.toArray(new String[0]);
        } else {
            fail("Unexpected type for excludedCipherSuites field: " + 
                 (rawValue == null ? "null" : rawValue.getClass()));
            return; // unreachable, but keeps the compiler happy
        }

        // Expected array – order should be preserved and whitespace trimmed
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        assertThat(
                "The excludedCipherSuites field should contain the parsed cipher suite names",
                actual,
                Matchers.arrayContaining(expected)
        );
    }
}
