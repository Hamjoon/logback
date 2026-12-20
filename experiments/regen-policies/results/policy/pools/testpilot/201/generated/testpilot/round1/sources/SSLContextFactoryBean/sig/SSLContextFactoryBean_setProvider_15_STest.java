package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProvider_15_STest {

    @Test
    public void testSetProvider() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Initially the provider should be null
        assertNull("Provider should be null before being set", bean.getProvider());

        // Set a non‑null provider and verify it is stored correctly
        String providerName = "TestProvider";
        bean.setProvider(providerName);
        assertEquals("Provider should match the value set", providerName, bean.getProvider());

        // Set the provider to null and verify it is cleared
        bean.setProvider(null);
        assertNull("Provider should be null after being cleared", bean.getProvider());
    }
}
