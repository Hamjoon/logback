package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBTest {

    @Test
    public void testGetProvider() {
        // Create a new bean – provider should be null by default
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a provider and verify that the getter returns the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider getter should reflect the most recent value set",
                     anotherProvider, bean.getProvider());
    }
}
