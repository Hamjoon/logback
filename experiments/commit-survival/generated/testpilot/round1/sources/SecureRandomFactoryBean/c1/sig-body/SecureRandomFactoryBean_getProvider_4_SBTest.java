package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        // We assert null to cover the default state.
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a known provider value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value we just set
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent set value", anotherProvider, bean.getProvider());
    }
}
