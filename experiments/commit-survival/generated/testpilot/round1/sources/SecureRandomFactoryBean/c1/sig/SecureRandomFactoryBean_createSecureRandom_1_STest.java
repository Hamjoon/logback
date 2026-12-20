package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_createSecureRandom_1_STest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange – create the factory bean and configure it with a known algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // The default algorithm used by Logback is "SHA1PRNG".  Setting it explicitly makes the test
        // deterministic and independent of any internal defaults that might change.
        bean.setAlgorithm("SHA1PRNG");

        // Act – ask the bean to create a SecureRandom instance.
        SecureRandom secureRandom = bean.createSecureRandom();

        // Assert – the returned object must be non‑null, of the correct type and configured with the
        // algorithm we asked for.
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertTrue("Returned object must be a SecureRandom", secureRandom instanceof SecureRandom);
        assertEquals("SecureRandom should be created with the requested algorithm",
                "SHA1PRNG", secureRandom.getAlgorithm());
    }
}
