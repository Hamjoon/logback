package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        assertNull("Provider should be null before being set", bean.getProvider());

        // Set a known provider name and verify the getter returns it
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        expectedProvider = "BC";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should reflect the updated value", expectedProvider, bean.getProvider());
    }
}
