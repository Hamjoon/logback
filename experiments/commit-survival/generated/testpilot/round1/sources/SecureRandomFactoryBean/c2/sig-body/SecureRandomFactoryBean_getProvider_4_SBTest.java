package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        assertNull("Provider should be null before being set", bean.getProvider());

        // Set a specific provider and verify that getProvider returns it
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());
    }
}
