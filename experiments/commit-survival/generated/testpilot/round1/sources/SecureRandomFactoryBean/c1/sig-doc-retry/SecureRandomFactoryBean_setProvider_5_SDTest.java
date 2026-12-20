package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.Provider;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Act: set a known JCA provider name (e.g., "SUN") and obtain the SecureRandom instance
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // SecureRandomFactoryBean does not expose a getObject() method directly in the
        // version used for the kata.  It provides a public getSecureRandom() accessor
        // that returns the created SecureRandom instance.
        SecureRandom secureRandom = bean.getSecureRandom();

        // Assert: the SecureRandom instance is not null
        assertNotNull("SecureRandom instance should not be null", secureRandom);

        // Assert: the provider of the SecureRandom matches the one we set
        Provider actualProvider = secureRandom.getProvider();
        assertNotNull("Provider of SecureRandom should not be null", actualProvider);
        assertEquals("Provider name should match the one set via setProvider()",
                     expectedProvider, actualProvider.getName());
    }
}
