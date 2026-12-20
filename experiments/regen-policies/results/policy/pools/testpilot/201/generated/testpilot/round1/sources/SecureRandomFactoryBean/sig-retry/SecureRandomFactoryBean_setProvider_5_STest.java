package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 *
 * The {@code SecureRandomFactoryBean} in the version of Logback used for the
 * kata does not implement {@code InitializingBean} nor expose the generic
 * {@code FactoryBean#getObject()} method.  Instead it follows Logback's
 * {@code LifeCycle} pattern and provides a {@code start()} method to
 * initialise the bean and a {@code getSecureRandom()} accessor to obtain the
 * created {@link SecureRandom} instance.
 */
public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it with a known algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");   // a widely‑available algorithm
        bean.setProvider("SUN");         // a standard JDK provider

        // Act: initialise the bean (Logback beans use the LifeCycle start() method)
        bean.start();                    // initialise the SecureRandom instance
        SecureRandom secureRandom = bean.getSecureRandom(); // retrieve the instance

        // Assert: the SecureRandom instance is not null and uses the requested provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", secureRandom.getProvider().getName());
    }
}
