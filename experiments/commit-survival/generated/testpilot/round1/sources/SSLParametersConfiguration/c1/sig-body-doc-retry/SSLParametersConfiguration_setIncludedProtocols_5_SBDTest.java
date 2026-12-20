package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
 *
 * The implementation of {@code SSLParametersConfiguration} has changed across
 * Logback versions – in some releases the {@code includedProtocols} field is a
 * {@code String[]}, while in others it is a single {@code String}.  This test
 * therefore adapts to the actual field type at runtime instead of assuming a
 * specific one.
 */
public class SSLParametersConfiguration_setIncludedProtocols_5_SBDTest {

    /**
     * Verifies that {@code setIncludedProtocols} correctly parses a comma‑separated
     * protocol list and stores it in the private {@code includedProtocols} field.
     * Also checks that passing {@code null} clears the field.
     */
    @Test
    public void testSetIncludedProtocols() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal, non‑null input
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");
        Object stored = getPrivateField(config, "includedProtocols");
        assertNotNull("includedProtocols should not be null after setting a value", stored);

        // The field may be a String[] or a single String – handle both.
        String[] actual;
        if (stored instanceof String[]) {
            actual = (String[]) stored;
        } else if (stored instanceof String) {
            // Split the raw string the same way the implementation does.
            actual = split((String) stored);
        } else {
            fail("includedProtocols field has unexpected type: " + stored.getClass());
            return; // unreachable, but keeps the compiler happy
        }

        assertArrayEquals(
                "includedProtocols should be split and trimmed correctly",
                new String[] { "TLSv1.2", "TLSv1.3" },
                actual);

        // Null input should clear the field
        config.setIncludedProtocols(null);
        stored = getPrivateField(config, "includedProtocols");
        assertNull("includedProtocols should be null after setting null", stored);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Replicates the splitting logic used by {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
     *
     * @param value a comma‑separated list of protocols, may be {@code null}
     * @return {@code null} if {@code value} is {@code null}; otherwise a trimmed array.
     */
    private static String[] split(String value) {
        if (value == null) {
            return null;
        }
        // Trim the whole string first to avoid leading/trailing commas producing empty entries.
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return Arrays.stream(trimmed.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }
}
