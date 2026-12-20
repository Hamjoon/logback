package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_createSecureRandom_1_SDTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // ----- Scenario 1: custom algorithm and provider -----
        SecureRandomFactoryBean beanWithCustomConfig = new SecureRandomFactoryBean();
        // Use algorithm/provider that are guaranteed to exist on the JDK used for the test
        beanWithCustomConfig.setAlgorithm("SHA1PRNG");
        beanWithCustomConfig.setProvider("SUN");

        SecureRandom customRandom = beanWithCustomConfig.createSecureRandom();

        assertNotNull("SecureRandom should not be null when custom algorithm/provider are set", customRandom);
        assertEquals("Algorithm should match the one set on the bean", "SHA1PRNG", customRandom.getAlgorithm());
        assertNotNull("Provider should not be null", customRandom.getProvider());
        assertEquals("Provider name should match the one set on the bean", "SUN", customRandom.getProvider().getName());

        // ----- Scenario 2: default configuration (no algorithm/provider) -----
        SecureRandomFactoryBean beanWithDefaults = new SecureRandomFactoryBean();
        SecureRandom defaultRandom = beanWithDefaults.createSecureRandom();

        assertNotNull("SecureRandom should not be null when using default configuration", defaultRandom);
        // The default algorithm is JVM‑specific; we only assert that it is a non‑empty string.
        assertNotNull("Algorithm should be non‑null for default SecureRandom", defaultRandom.getAlgorithm());
        assertFalse("Algorithm should not be empty for default SecureRandom", defaultRandom.getAlgorithm().isEmpty());
        // Provider may be null for some default implementations; we only assert that the call does not throw.
        assertNotNull("Provider should be obtainable (may be null depending on JDK) for default SecureRandom",
                defaultRandom.getProvider());
    }
}
