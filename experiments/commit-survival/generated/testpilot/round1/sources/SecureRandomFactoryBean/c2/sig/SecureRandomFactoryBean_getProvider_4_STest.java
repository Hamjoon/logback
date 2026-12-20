package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty, depending on implementation)
        // We accept both possibilities by checking for null or empty string.
        String defaultProvider = bean.getProvider();
        assertTrue("Default provider should be null or empty", defaultProvider == null || defaultProvider.isEmpty());

        // Set a specific provider and verify that getProvider returns the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());
    }
}
