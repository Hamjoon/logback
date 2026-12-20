package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no excluded protocols should be defined (null)
        assertNull("Excluded protocols should be null by default", config.getExcludedProtocols());

        // Define a comma‑separated list of protocols to exclude
        String excluded = "SSLv3,TLSv1,TLSv1.1";

        // Apply the setting via the public setter
        config.setExcludedProtocols(excluded);

        // Verify that the getter returns exactly the value that was set
        assertEquals("Getter should return the value set by the setter", excluded, config.getExcludedProtocols());

        // Change the value to a single protocol and verify again
        String singleProtocol = "TLSv1.2";
        config.setExcludedProtocols(singleProtocol);
        assertEquals("Getter should reflect the latest value set", singleProtocol, config.getExcludedProtocols());
    }
}
