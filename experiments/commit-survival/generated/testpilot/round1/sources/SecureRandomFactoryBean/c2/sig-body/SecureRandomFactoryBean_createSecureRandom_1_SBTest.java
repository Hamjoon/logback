package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.security.Provider;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

public class SecureRandomFactoryBean_createSecureRandom_1_SBTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange: create bean and configure algorithm only
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG"); // a standard algorithm present on most JDKs

        // Act: create SecureRandom without a provider
        SecureRandom srWithoutProvider = bean.createSecureRandom();

        // Assert: instance is not null and uses the requested algorithm
        assertNotNull("SecureRandom should not be null when provider is not set", srWithoutProvider);
        assertEquals("Algorithm should match the one configured on the bean",
                "SHA1PRNG", srWithoutProvider.getAlgorithm());

        // Arrange: now set a known provider (SUN is present on the reference JDK)
        bean.setProvider("SUN");

        // Act: create SecureRandom with the provider
        SecureRandom srWithProvider = bean.createSecureRandom();

        // Assert: instance is not null, algorithm matches, and provider name matches
        assertNotNull("SecureRandom should not be null when provider is set", srWithProvider);
        assertEquals("Algorithm should still match the one configured on the bean",
                "SHA1PRNG", srWithProvider.getAlgorithm());

        Provider provider = srWithProvider.getProvider();
        assertNotNull("Provider should not be null when a valid provider name is supplied", provider);
        assertEquals("Provider name should match the one configured on the bean", "SUN", provider.getName());
    }
}
