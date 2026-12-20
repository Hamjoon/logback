package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert: default provider should be null
        assertNull("Provider should be null when not configured", bean.getProvider());

        // Arrange: configure a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Act & Assert: getter should return the configured provider
        assertEquals("Getter should return the configured provider name", expectedProvider, bean.getProvider());
    }
}
