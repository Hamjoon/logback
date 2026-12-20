package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link KeyStoreFactoryBean#getProvider()}.
 */
public class KeyStoreFactoryBean_getProvider_6_SBDTest {

    @Test
    public void testGetProvider() {
        // Create a new bean – by default no provider should be configured.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());

        // Configure a provider and verify that the getter returns the same value.
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again.
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent value set", anotherProvider, bean.getProvider());

        // Reset to null and verify that the getter returns null again.
        bean.setProvider(null);
        assertNull("Provider should be null after being reset to null", bean.getProvider());
    }
}
