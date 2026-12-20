package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_createSecureRandom_1_SDTest {

    @Test
    public void testCreateSecureRandom() throws Exception {
        // 1. Default configuration – should return a non‑null SecureRandom
        SecureRandomFactoryBean defaultBean = new SecureRandomFactoryBean();
        SecureRandom defaultRandom = defaultBean.createSecureRandom();
        assertNotNull("SecureRandom should not be null with default settings", defaultRandom);
        assertNotNull("Algorithm of default SecureRandom should not be null", defaultRandom.getAlgorithm());

        // 2. Valid algorithm – the returned SecureRandom must use the requested algorithm
        SecureRandomFactoryBean algoBean = new SecureRandomFactoryBean();
        // SHA1PRNG is a standard algorithm present on all Oracle/OpenJDK implementations
        algoBean.setAlgorithm("SHA1PRNG");
        SecureRandom algoRandom = algoBean.createSecureRandom();
        assertNotNull("SecureRandom should not be null when a valid algorithm is set", algoRandom);
        assertEquals("SecureRandom should use the requested algorithm",
                "SHA1PRNG", algoRandom.getAlgorithm());

        // 3. Invalid algorithm – should throw NoSuchAlgorithmException
        SecureRandomFactoryBean badAlgoBean = new SecureRandomFactoryBean();
        badAlgoBean.setAlgorithm("this-algorithm-does-not-exist-12345");
        try {
            badAlgoBean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // expected path
        } catch (NoSuchProviderException e) {
            // This would be unexpected because we did not set a provider
            fail("Unexpected NoSuchProviderException: " + e.getMessage());
        }
    }
}
