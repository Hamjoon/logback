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
        // 1. Default configuration – should return a non‑null SecureRandom instance.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom defaultRandom = bean.createSecureRandom();
        assertNotNull("SecureRandom should not be null with default settings", defaultRandom);

        // 2. Valid algorithm – should still return a non‑null instance.
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom algoRandom = bean.createSecureRandom();
        assertNotNull("SecureRandom should not be null when a valid algorithm is set", algoRandom);

        // 3. Invalid algorithm – should throw NoSuchAlgorithmException.
        bean.setAlgorithm("this-algorithm-does-not-exist-12345");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException expected) {
            // Expected path – test passes.
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("this-algorithm-does-not-exist-12345"));
        }
    }
}
