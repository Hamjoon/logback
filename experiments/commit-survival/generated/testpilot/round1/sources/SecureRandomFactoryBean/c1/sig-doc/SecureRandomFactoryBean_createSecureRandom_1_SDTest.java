package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests the {@link SecureRandomFactoryBean#createSecureRandom()} method.
 */
public class SecureRandomFactoryBean_createSecureRandom_1_SDTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Try to use a known algorithm and a real provider if one is available.
        // If no provider is available we fall back to the default configuration.
        String algorithm = "SHA1PRNG";
        Provider[] providers = Security.getProviders();

        if (providers != null && providers.length > 0) {
            // Use the first provider in the list – it is guaranteed to exist.
            String providerName = providers[0].getName();

            bean.setAlgorithm(algorithm);
            bean.setProvider(providerName);

            SecureRandom secureRandom = bean.createSecureRandom();

            assertNotNull("SecureRandom instance should not be null", secureRandom);
            assertEquals("Algorithm should match the one set on the bean",
                    algorithm, secureRandom.getAlgorithm());
            assertEquals("Provider should match the one set on the bean",
                    providerName, secureRandom.getProvider().getName());
        } else {
            // No providers on the platform – just verify that a SecureRandom can be created.
            SecureRandom secureRandom = bean.createSecureRandom();
            assertNotNull("SecureRandom instance should not be null when no provider is configured", secureRandom);
        }
    }
}
