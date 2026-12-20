package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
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
        String[] stored = (String[]) getPrivateField(config, "includedProtocols");
        assertNotNull("includedProtocols should not be null after setting a value", stored);
        assertArrayEquals("includedProtocols should be split and trimmed correctly",
                new String[] { "TLSv1.2", "TLSv1.3" }, stored);

        // Null input should clear the field
        config.setIncludedProtocols(null);
        stored = (String[]) getPrivateField(config, "includedProtocols");
        assertNull("includedProtocols should be null after setting null", stored);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
