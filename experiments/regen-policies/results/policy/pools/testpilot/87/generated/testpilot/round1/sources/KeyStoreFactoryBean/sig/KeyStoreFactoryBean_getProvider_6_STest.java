package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_STest {

    @Test
    public void testGetProvider() {
        // Create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a specific provider and verify that the getter returns it
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value that was set", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent value set", anotherProvider, bean.getProvider());
    }
}
