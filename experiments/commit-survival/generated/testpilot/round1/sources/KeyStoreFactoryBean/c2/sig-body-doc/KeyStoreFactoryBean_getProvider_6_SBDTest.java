package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBDTest {

    @Test
    public void testGetProvider() {
        // Create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default no provider should be configured
        assertNull("Provider should be null when not set", bean.getProvider());

        // Configure a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Verify that the getter returns the configured value
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());
    }
}
