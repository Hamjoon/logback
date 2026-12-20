package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SDTest {

    @Test
    public void testGetProvider() {
        // Create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1. By default no provider should be configured → null
        assertNull("Provider should be null when not configured", bean.getProvider());

        // 2. After setting a provider name, the getter must return the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());

        // 3. Setting the provider back to null should result in a null return value again
        bean.setProvider(null);
        assertNull("Provider should be null after being set to null", bean.getProvider());
    }
}
