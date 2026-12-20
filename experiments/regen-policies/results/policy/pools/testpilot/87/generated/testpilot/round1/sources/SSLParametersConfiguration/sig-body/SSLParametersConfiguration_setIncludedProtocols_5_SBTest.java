package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBTest {

    @Test
    public void testSetIncludedProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // first, set a non‑null value and verify the private field is updated
        String protocols = "TLSv1.2,TLSv1.3";
        cfg.setIncludedProtocols(protocols);

        Field f = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        f.setAccessible(true);
        Object fieldValue = f.get(cfg);
        assertEquals("The includedProtocols field should contain the string passed to the setter",
                protocols, fieldValue);

        // second, set null and verify the field becomes null
        cfg.setIncludedProtocols(null);
        assertNull("The includedProtocols field should be null after setting null",
                f.get(cfg));
    }
}
