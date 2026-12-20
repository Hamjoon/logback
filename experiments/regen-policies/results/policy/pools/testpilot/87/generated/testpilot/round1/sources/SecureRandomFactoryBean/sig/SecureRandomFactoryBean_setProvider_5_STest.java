package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and choose a known provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String providerName = "SUN"; // "SUN" is a standard provider present on most JDKs

        // Act: set the provider and obtain the SecureRandom instance
        bean.setProvider(providerName);
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is created and uses the requested provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Provider name should match the one set via setProvider",
                     providerName, secureRandom.getProvider().getName());
    }
}
