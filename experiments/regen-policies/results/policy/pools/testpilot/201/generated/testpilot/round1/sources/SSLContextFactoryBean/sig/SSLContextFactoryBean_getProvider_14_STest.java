package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_STest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        // We accept both possibilities – the test will pass if it is null or an empty string.
        String defaultProvider = bean.getProvider();
        assertTrue("Default provider should be null or empty", defaultProvider == null || defaultProvider.isEmpty());

        // Set a known provider value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value we set
        String actualProvider = bean.getProvider();
        assertEquals("Provider returned by getProvider() should match the value set via setProvider()", 
                     expectedProvider, actualProvider);
    }
}
