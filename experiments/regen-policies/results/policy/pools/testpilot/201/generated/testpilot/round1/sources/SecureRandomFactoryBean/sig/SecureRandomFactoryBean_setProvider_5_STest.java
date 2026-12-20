package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it with a known algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");          // a widely‑available algorithm
        bean.setProvider("SUN");                // a standard JDK provider

        // Act: initialise the bean (which creates the SecureRandom instance)
        bean.afterPropertiesSet();
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the requested provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", secureRandom.getProvider().getName());
    }
}
