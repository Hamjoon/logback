package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert: default provider should be null (or empty string depending on implementation)
        // We accept both null and empty as a valid default.
        String defaultProvider = bean.getProvider();
        assertTrue("Default provider should be null or empty", defaultProvider == null || defaultProvider.isEmpty());

        // Arrange: set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Act: retrieve the provider
        String actualProvider = bean.getProvider();

        // Assert: the retrieved provider matches the one we set
        assertEquals("The provider returned by getProvider() should match the value set via setProvider()", 
                     expectedProvider, actualProvider);
    }
}
