package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

public class SecureRandomFactoryBean_createSecureRandom_1_STest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange: configure the factory bean with a known algorithm and provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN");

        // Act: create the SecureRandom instance
        SecureRandom secureRandom = bean.createSecureRandom();

        // Assert: the instance is not null and respects the configured algorithm/provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Algorithm should match the one set on the bean",
                     "SHA1PRNG", secureRandom.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean",
                     "SUN", secureRandom.getProvider().getName());
    }
}
