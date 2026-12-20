package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SDTest {

    @Test
    public void testGetProvider() {
        // Create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default no provider should be configured
        assertNull("Provider should be null when not set", bean.getProvider());

        // Configure a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // The getter should now return the configured name
        assertEquals("Provider getter should return the name that was set", expectedProvider, bean.getProvider());
    }
}
