package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SDTest {

    @Test
    public void testGetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value – nothing has been configured yet.
        assertNull("Default excluded protocols should be null", config.getExcludedProtocols());

        // 2. Explicitly set to null – should still return null.
        config.setExcludedProtocols(null);
        assertNull("Excluded protocols after setting null should be null", config.getExcludedProtocols());

        // 3. Set to an empty string – OptionHelper treats this as an empty array,
        //    therefore the getter should return an empty string (not null).
        config.setExcludedProtocols("");
        assertEquals("Excluded protocols after setting empty string should be empty",
                     "", config.getExcludedProtocols());

        // 4. Whitespace handling – the current implementation preserves whitespace,
        //    so the getter returns the exact string that was set.
        config.setExcludedProtocols(" TLSv1 , TLSv1.2 ");
        assertEquals("Whitespace is preserved by the current implementation",
                     " TLSv1 , TLSv1.2 ", config.getExcludedProtocols());

        // 5. Normal comma‑separated list – the getter must return the same ordering.
        config.setExcludedProtocols("TLSv1,TLSv1.1,TLSv1.2");
        assertEquals("Getter should return the exact comma‑separated list that was set",
                     "TLSv1,TLSv1.1,TLSv1.2", config.getExcludedProtocols());
    }
}
