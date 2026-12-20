package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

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
        String[] incProtocols = (String[]) incField.get(cfg);

        // Expected array – whitespace should be trimmed and empty entries ignored
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, incProtocols);

        // -----------------------------------------------------------------
        // 2. Input containing empty tokens and extra commas
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols("TLSv1.2,, ,TLSv1.3,");
        incProtocols = (String[]) incField.get(cfg);
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, incProtocols);

        // -----------------------------------------------------------------
        // 3. Null input should reset the internal state to null
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols(null);
        incProtocols = (String[]) incField.get(cfg);
        assertNull(incProtocols);
    }
}
