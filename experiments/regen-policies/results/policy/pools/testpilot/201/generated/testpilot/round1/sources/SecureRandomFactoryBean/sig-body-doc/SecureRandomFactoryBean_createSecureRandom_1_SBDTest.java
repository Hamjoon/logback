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
    public void testCreateSecureRandom() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. Default provider (null) with a known algorithm.
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider(null);
        SecureRandom srDefault = bean.createSecureRandom();
        assertNotNull("SecureRandom should not be null when provider is null", srDefault);
        assertEquals("Algorithm should match the configured one", "SHA1PRNG", srDefault.getAlgorithm());

        // 2. Explicit provider with the same known algorithm.
        // Use a common provider name that is guaranteed to exist on most JDKs.
        bean.setProvider("SUN");
        SecureRandom srProvider = bean.createSecureRandom();
        assertNotNull("SecureRandom should not be null when a valid provider is set", srProvider);
        assertEquals("Algorithm should still match the configured one", "SHA1PRNG", srProvider.getAlgorithm());

        // 3. Unknown algorithm should result in NoSuchAlgorithmException with the expected message.
        bean.setAlgorithm("NON_EXISTENT_ALGO");
        bean.setProvider(null); // provider irrelevant for this case
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("no such secure random algorithm"));
        }

        // 4. Unknown provider should result in NoSuchProviderException with the expected message.
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("NON_EXISTENT_PROVIDER");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("no such secure random provider"));
        }
    }
}
