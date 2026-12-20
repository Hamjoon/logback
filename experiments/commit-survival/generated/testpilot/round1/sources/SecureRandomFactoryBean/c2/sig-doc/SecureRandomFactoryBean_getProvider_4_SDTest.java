package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        // We accept both possibilities but assert that it is not a non‑null unexpected value.
        String defaultProvider = bean.getProvider();
        assertTrue("Default provider should be null or empty", defaultProvider == null || defaultProvider.isEmpty());

        // Set a known provider name and verify the getter returns the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        expectedProvider = "BC";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should reflect the most recent set value", expectedProvider, bean.getProvider());

        // Finally, set the provider to null and ensure the getter reflects that
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }
}
