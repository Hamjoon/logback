package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Assert: default provider should be null (no provider configured)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Act: set a provider value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Assert: getter should return the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
