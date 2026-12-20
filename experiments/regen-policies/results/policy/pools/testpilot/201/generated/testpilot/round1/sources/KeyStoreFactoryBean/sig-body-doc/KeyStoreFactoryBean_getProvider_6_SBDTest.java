package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Assert: the default provider should be null (no provider configured)
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // Act: configure a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Assert: the getter must return the value that was set
        assertEquals("Provider getter should return the configured value",
                     expectedProvider, bean.getProvider());
    }
}
