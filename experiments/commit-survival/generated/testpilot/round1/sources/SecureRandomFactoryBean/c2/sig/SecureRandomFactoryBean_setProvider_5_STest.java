package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it with a known algorithm and provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");   // algorithm that is available on the standard JDK
        bean.setProvider("SUN");         // a standard provider that ships with the JDK

        // Act: initialise the bean (this will create the SecureRandom instance)
        bean.afterPropertiesSet();
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the expected provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertNotNull("Provider of SecureRandom should not be null", secureRandom.getProvider());
        assertEquals("Provider name should be SUN as set via setProvider()", "SUN",
                secureRandom.getProvider().getName());
    }
}
