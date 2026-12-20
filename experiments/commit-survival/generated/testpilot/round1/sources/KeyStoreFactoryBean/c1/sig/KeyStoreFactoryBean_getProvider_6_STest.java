package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_STest {

    @Test
    public void testGetProvider() {
        // Create a new instance of the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a provider and verify that the getter returns the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider getter should reflect the latest value set",
                     anotherProvider, bean.getProvider());
    }
}
