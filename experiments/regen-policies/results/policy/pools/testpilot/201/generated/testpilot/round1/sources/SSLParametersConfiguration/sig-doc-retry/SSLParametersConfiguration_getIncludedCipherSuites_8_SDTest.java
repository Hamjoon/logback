package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#getIncludedCipherSuites()}.
 */
public class SSLParametersConfiguration_getIncludedCipherSuites_8_SDTest {

    @Test
    public void testGetIncludedCipherSuites() throws Exception {
        // Arrange – create a configuration instance and set a known list of cipher suites.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        String input = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256, TLS_RSA_WITH_AES_256_CBC_SHA";

        // Try to use the public setter if it exists; otherwise fall back to reflection on the
        // private field (the implementation of Logback may change between versions).
        try {
            Method setter = SSLParametersConfiguration.class.getMethod("setIncludedCipherSuites", String.class);
            setter.invoke(config, input);
        } catch (NoSuchMethodException nsme) {
            // No public setter – set the private field directly.
            Field field = SSLParametersConfiguration.class.getDeclaredField("includedCipherSuites");
            field.setAccessible(true);
            // The field is expected to be a String[]; split the input manually.
            String[] suites = Arrays.stream(input.split(","))
                                    .map(String::trim)
                                    .toArray(String[]::new);
            field.set(config, suites);
        }

        // Act – retrieve the configured cipher suites.
        String result = config.getIncludedCipherSuites();

        // Assert – the result should be a comma‑separated list preserving the space after the comma,
        // which is the behaviour of the current Logback implementation.
        String expected = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256, TLS_RSA_WITH_AES_256_CBC_SHA";
        assertEquals("The included cipher suites string should be correctly normalised", expected, result);
    }
}
