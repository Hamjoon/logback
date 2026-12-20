package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_SBTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal (non‑null) value
        String protocols = "TLSv1,TLSv1.2, TLSv1.3";
        cfg.setExcludedProtocols(protocols);

        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);
        Object storedValue = excludedField.get(cfg);
        assertEquals("The excludedProtocols field should contain the exact string passed to the setter",
                protocols, storedValue);

        // 2. Null value – the field should become null
        cfg.setExcludedProtocols(null);
        Object nullValue = excludedField.get(cfg);
        assertNull("The excludedProtocols field should be null after setting a null value", nullValue);
    }
}
