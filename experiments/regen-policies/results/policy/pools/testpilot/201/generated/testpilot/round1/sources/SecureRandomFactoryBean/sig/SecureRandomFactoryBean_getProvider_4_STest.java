package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Assert default state (no provider set)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Act: set a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Assert: getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());
    }
}
