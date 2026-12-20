package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create a new instance of the factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (no provider configured)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a specific provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent value set", anotherProvider, bean.getProvider());
    }
}
