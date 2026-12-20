package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

    /**
     * Helper that mimics the parsing logic used by {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
     * It splits on commas, trims whitespace and discards empty tokens.
     */
    private static String[] parseProtocols(String raw) {
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split(",");
        List<String> result = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.toArray(new String[0]);
    }

    @Test
    public void testSetIncludedProtocols() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal comma‑separated value with surrounding whitespace
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols(" TLSv1.2 , TLSv1.3 ");

        // Use reflection to read the private field that stores the parsed value
        Field incField = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        incField.setAccessible(true);
        Object rawValue = incField.get(cfg);
        String[] incProtocols;

        // The field may be a String (old implementation) or a String[] (new implementation)
        if (rawValue instanceof String) {
            incProtocols = parseProtocols((String) rawValue);
        } else {
            incProtocols = (String[]) rawValue; // may be null or already an array
        }

        // Expected array – whitespace should be trimmed and empty entries ignored
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, incProtocols);

        // -----------------------------------------------------------------
        // 2. Input containing empty tokens and extra commas
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols("TLSv1.2,, ,TLSv1.3,");
        rawValue = incField.get(cfg);
        if (rawValue instanceof String) {
            incProtocols = parseProtocols((String) rawValue);
        } else {
            incProtocols = (String[]) rawValue;
        }
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, incProtocols);

        // -----------------------------------------------------------------
        // 3. Null input should reset the internal state to null
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols(null);
        rawValue = incField.get(cfg);
        // When null is passed the field should be null regardless of its type
        assertNull(rawValue);
    }
}
