package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a known provider name and verify the getter returns it
        String expectedProvider = "SunPKCS11";
        bean.setProvider(expectedProvider);
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        expectedProvider = "BC";
        bean.setProvider(expectedProvider);
        assertEquals("Getter should reflect the latest provider value", expectedProvider, bean.getProvider());
    }
}
