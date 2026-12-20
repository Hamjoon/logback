package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Instance with no protocols set – should return null
        SSLParametersConfiguration cfgEmpty = new SSLParametersConfiguration();
        cfgEmpty.setContext(new ContextBase()); // provide a proper Context implementation
        assertNull("When no protocols are configured, getIncludedProtocols() should return null",
                cfgEmpty.getIncludedProtocols());

        // Instance with a specific list of protocols
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setContext(new ContextBase());
        cfg.setIncludedProtocols("TLSv1,TLSv1.2,SSLv3");

        // The getter should return the exact string that was set (comma‑separated)
        assertEquals("TLSv1,TLSv1.2,SSLv3", cfg.getIncludedProtocols());

        // Changing the configuration should be reflected in the getter
        cfg.setIncludedProtocols("TLSv1.3");
        assertEquals("TLSv1.3", cfg.getIncludedProtocols());

        // Verify that whitespace is trimmed as per OptionHelper behaviour
        cfg.setIncludedProtocols("  TLSv1  ,  TLSv1.2  ");
        assertEquals("TLSv1,TLSv1.2", cfg.getIncludedProtocols());
    }
}
