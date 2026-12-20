package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_STest {

    @Test
    public void testGetProvider() {
        // Create a fresh instance – the provider should be null by default
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a concrete provider name and verify that the getter returns it
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value that was set", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent value set", anotherProvider, bean.getProvider());

        // Setting the provider to null should reset it back to null
        bean.setProvider(null);
        assertNull("Provider should be null after being set to null", bean.getProvider());
    }
}
