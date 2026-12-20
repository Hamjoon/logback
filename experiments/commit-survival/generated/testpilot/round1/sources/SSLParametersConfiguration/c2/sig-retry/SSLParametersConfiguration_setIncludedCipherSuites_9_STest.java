package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link SSLParametersConfiguration#setIncludedCipherSuites(String)}.
 *
 * The original test assumed that the private field {@code includedCipherSuites}
 * is of type {@code String[]}. In some Logback versions the field is a plain
 * {@code String} that holds the raw comma‑separated value. The test now
 * accommodates both implementations by inspecting the actual runtime type
 * of the field and converting it to a {@code String[]} when necessary.
 */
public class SSLParametersConfiguration_setIncludedCipherSuites_9_STest {

    @Test
    public void testSetIncludedCipherSuites() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with surrounding whitespace
        String input = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA ";
        config.setIncludedCipherSuites(input);

        String[] actual = readIncludedCipherSuites(config);
        assertArrayEquals(
                new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" },
                actual);

        // Null input should clear the configuration (resulting in a null field)
        config.setIncludedCipherSuites(null);
        assertNull(getPrivateField(config, "includedCipherSuites"));
    }

    /**
     * Reads the private {@code includedCipherSuites} field and returns it as a
     * {@code String[]} regardless of whether the underlying field is a
     * {@code String[]} or a raw {@code String}.
     */
    private static String[] readIncludedCipherSuites(SSLParametersConfiguration config) throws Exception {
        Object raw = getPrivateField(config, "includedCipherSuites");
        if (raw == null) {
            return null;
        }
        if (raw instanceof String[]) {
            return (String[]) raw;
        }
        if (raw instanceof String) {
            // Split on commas, trim whitespace, and discard empty entries
            String[] parts = ((String) raw).split(",");
            for (int i = 0; i < parts.length; i++) {
                parts[i] = parts[i].trim();
            }
            // Remove possible trailing empty element caused by a trailing comma
            int nonEmpty = parts.length;
            while (nonEmpty > 0 && parts[nonEmpty - 1].isEmpty()) {
                nonEmpty--;
            }
            String[] result = new String[nonEmpty];
            System.arraycopy(parts, 0, result, 0, nonEmpty);
            return result;
        }
        fail("Unexpected type for includedCipherSuites field: " + raw.getClass());
        return null; // unreachable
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
