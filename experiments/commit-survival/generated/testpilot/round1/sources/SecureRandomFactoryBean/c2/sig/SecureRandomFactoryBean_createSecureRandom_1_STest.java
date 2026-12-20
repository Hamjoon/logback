package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link SecureRandomFactoryBean#createSecureRandom()}.
 * The test verifies that the factory respects the configured algorithm
 * and provider and returns a non‑null {@link SecureRandom} instance.
 */
public class SecureRandomFactoryBean_createSecureRandom_1_STest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange: configure the factory bean with a known algorithm and provider.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN");

        // Act: create the SecureRandom instance.
        SecureRandom secureRandom = bean.createSecureRandom();

        // Assert: the instance is not null and reflects the requested configuration.
        assertNotNull("SecureRandom should not be null", secureRandom);
        assertEquals("Algorithm should match the configured value", "SHA1PRNG", secureRandom.getAlgorithm());
        assertEquals("Provider should match the configured value", "SUN", secureRandom.getProvider().getName());
    }
}
