package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_STest {

    @Test
    public void testGetProvider() {
        // Arrange: create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert: the default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Arrange: set a known provider value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Act & Assert: getProvider should now return the value we set
        assertEquals("Provider should return the value that was set", expectedProvider, bean.getProvider());
    }
}
