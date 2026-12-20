package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // --------------------------------------------------------------------
        // 1) Normal, comma‑separated list (including whitespace)
        // --------------------------------------------------------------------
        String protocols = "TLSv1, TLSv1.1,TLSv1.2";
        config.setExcludedProtocols(protocols);

        // The field that stores the parsed protocols is private; we reach it via reflection.
        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> excluded = (Set<String>) excludedField.get(config);

        Set<String> expected = new HashSet<>(Arrays.asList("TLSv1", "TLSv1.1", "TLSv1.2"));
        assertEquals("The excluded protocols should be parsed and trimmed correctly", expected, excluded);

        // --------------------------------------------------------------------
        // 2) Empty string should clear the configuration (field becomes null)
        // --------------------------------------------------------------------
        config.setExcludedProtocols("");
        excluded = (Set<String>) excludedField.get(config);
        assertNull("An empty string should result in a null excludedProtocols field", excluded);

        // --------------------------------------------------------------------
        // 3) Null argument should also clear the configuration (field becomes null)
        // --------------------------------------------------------------------
        config.setExcludedProtocols(null);
        excluded = (Set<String>) excludedField.get(config);
        assertNull("A null argument should result in a null excludedProtocols field", excluded);
    }
}
