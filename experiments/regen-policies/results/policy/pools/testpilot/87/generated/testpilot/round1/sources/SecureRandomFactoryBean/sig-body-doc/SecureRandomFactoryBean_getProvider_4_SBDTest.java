package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a new bean instance
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Act & Assert: default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Arrange: set a known provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Act & Assert: getter should return the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
