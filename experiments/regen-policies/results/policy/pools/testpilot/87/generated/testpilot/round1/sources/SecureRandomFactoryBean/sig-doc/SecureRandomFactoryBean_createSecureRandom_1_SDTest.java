package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_createSecureRandom_1_SDTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException {
        // Arrange: create the factory bean and configure it with a well‑known algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // SHA1PRNG is guaranteed to be present on the standard Sun/Oracle JDKs.
        bean.setAlgorithm("SHA1PRNG");
        // Do not set a provider – we want the default provider to be used.

        // Act: create the SecureRandom instance.
        SecureRandom secureRandom = bean.createSecureRandom();

        // Assert: the instance is not null and respects the configured algorithm.
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Algorithm should match the one set on the bean",
                "SHA1PRNG", secureRandom.getAlgorithm());

        // The provider may vary between JDK implementations, but it must be non‑null.
        assertNotNull("Provider should not be null", secureRandom.getProvider());
    }
}
