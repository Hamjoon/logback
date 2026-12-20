package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBDTest {

    @Test
    public void testGetProvider() {
        // Create a fresh bean – no provider configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The default should be null.
        assertNull("Provider should be null when not configured", bean.getProvider());

        // Configure a provider and verify that the getter returns the same value.
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());
    }
}
