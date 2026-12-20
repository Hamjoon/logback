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

        // --------------------------------------------------------------------
        // 1. Normal creation without an explicit provider
        // --------------------------------------------------------------------
        bean.setAlgorithm("SHA1PRNG");          // a widely‑available algorithm
        bean.setProvider(null);                 // ensure no provider is set
        SecureRandom sr = bean.createSecureRandom();

        assertNotNull("SecureRandom should not be null", sr);
        assertEquals("Algorithm should match the bean's setting", "SHA1PRNG", sr.getAlgorithm());
        assertNull("Provider should be null when bean's provider is not set", bean.getProvider());

        // --------------------------------------------------------------------
        // 2. Normal creation with a known provider (e.g., SUN)
        // --------------------------------------------------------------------
        bean.setProvider("SUN");
        SecureRandom srWithProvider = bean.createSecureRandom();

        assertNotNull("SecureRandom with provider should not be null", srWithProvider);
        assertEquals("Algorithm should still match the bean's setting", "SHA1PRNG", srWithProvider.getAlgorithm());
        assertNotNull("Provider should be resolved", srWithProvider.getProvider());
        assertEquals("Provider name should match the bean's setting", "SUN", srWithProvider.getProvider().getName());

        // --------------------------------------------------------------------
        // 3. Unknown algorithm should result in NoSuchAlgorithmException
        // --------------------------------------------------------------------
        bean.setAlgorithm("THIS_ALGO_DOES_NOT_EXIST");
        bean.setProvider(null); // reset provider to avoid masking the algorithm error
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(), Matchers.containsString("THIS_ALGO_DOES_NOT_EXIST"));
        }

        // --------------------------------------------------------------------
        // 4. Unknown provider should result in NoSuchProviderException
        // --------------------------------------------------------------------
        bean.setAlgorithm("SHA1PRNG");          // restore a valid algorithm
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(), Matchers.containsString("THIS_PROVIDER_DOES_NOT_EXIST"));
        }
    }
}
