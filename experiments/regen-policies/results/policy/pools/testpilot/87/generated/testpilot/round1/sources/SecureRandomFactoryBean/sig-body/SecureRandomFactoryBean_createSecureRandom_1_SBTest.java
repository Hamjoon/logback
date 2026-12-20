package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_createSecureRandom_1_SBTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --- Scenario 1: explicit provider -------------------------------------------------
        SecureRandomFactoryBean beanWithProvider = new SecureRandomFactoryBean();
        beanWithProvider.setAlgorithm("SHA1PRNG");   // a standard algorithm present on most JDKs
        beanWithProvider.setProvider("SUN");        // the default Sun provider

        SecureRandom srWithProvider = beanWithProvider.createSecureRandom();

        assertNotNull("SecureRandom should not be null when provider is set", srWithProvider);
        assertEquals("Algorithm should match the one configured on the bean",
                "SHA1PRNG", srWithProvider.getAlgorithm());
        assertNotNull("Provider should not be null", srWithProvider.getProvider());
        assertEquals("Provider name should match the one configured on the bean",
                "SUN", srWithProvider.getProvider().getName());

        // --- Scenario 2: no provider (null) ------------------------------------------------
        SecureRandomFactoryBean beanWithoutProvider = new SecureRandomFactoryBean();
        beanWithoutProvider.setAlgorithm("SHA1PRNG");
        beanWithoutProvider.setProvider(null); // explicitly clear the provider

        SecureRandom srWithoutProvider = beanWithoutProvider.createSecureRandom();

        assertNotNull("SecureRandom should not be null when provider is null", srWithoutProvider);
        assertEquals("Algorithm should match the one configured on the bean",
                "SHA1PRNG", srWithoutProvider.getAlgorithm());
        assertNotNull("Provider should be resolved by the JDK when none is supplied",
                srWithoutProvider.getProvider());
        // We cannot assert a specific provider name here because it may differ across JDKs,
        // but we can at least ensure that a provider was indeed selected.
    }
}
