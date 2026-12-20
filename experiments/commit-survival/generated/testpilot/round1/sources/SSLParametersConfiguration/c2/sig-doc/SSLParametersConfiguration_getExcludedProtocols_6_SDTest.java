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

public class SSLParametersConfiguration_getExcludedProtocols_6_SDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no protocols are excluded – the getter should return null
        assertNull("Expected null when no excluded protocols have been set", config.getExcludedProtocols());

        // 2. Set a comma‑separated list of protocols and verify the getter returns exactly that string
        String excluded = "TLSv1,TLSv1.1,TLSv1.2";
        config.setExcludedProtocols(excluded);
        assertEquals("Getter should return the value that was set via the setter", excluded, config.getExcludedProtocols());

        // 3. Verify that whitespace handling (if any) does not alter the stored value.
        //    The implementation of SSLParametersConfiguration does not trim the string,
        //    so the getter should return the raw value.
        String excludedWithSpaces = " TLSv1 , TLSv1.1 ";
        config.setExcludedProtocols(excludedWithSpaces);
        assertEquals("Getter should preserve whitespace as provided", excludedWithSpaces, config.getExcludedProtocols());
    }
}
