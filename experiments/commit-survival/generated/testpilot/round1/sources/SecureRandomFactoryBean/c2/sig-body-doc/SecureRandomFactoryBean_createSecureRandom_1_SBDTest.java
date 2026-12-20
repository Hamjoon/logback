package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#createSecureRandom()}.
 */
public class SecureRandomFactoryBean_createSecureRandom_1_SBDTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // ----- Successful creation with default provider -----
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // Use a widely‑available algorithm; Logback's default is "SHA1PRNG"
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider(null); // explicit null to use the platform default provider

        SecureRandom secureRandom = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        // The algorithm of the returned instance should match what we asked for
        assertThat(secureRandom.getAlgorithm(), Matchers.equalToIgnoringCase("SHA1PRNG"));

        // ----- Failure when an unknown provider is specified -----
        bean.setProvider("nonexistent-provider-xyz");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException because the provider does not exist");
        } catch (NoSuchProviderException ex) {
            // Verify that the exception message contains the bogus provider name
            assertThat(ex.getMessage(), Matchers.containsString("nonexistent-provider-xyz"));
        }
    }
}
