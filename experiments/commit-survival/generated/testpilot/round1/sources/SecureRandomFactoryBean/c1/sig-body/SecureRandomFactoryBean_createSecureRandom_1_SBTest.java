package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Tests for {@link SecureRandomFactoryBean#createSecureRandom()}.
 * The single test method covers the normal path (with and without a provider)
 * as well as the error handling for unknown algorithms and providers.
 */
public class SecureRandomFactoryBean_createSecureRandom_1_SBTest {

    @Test
    public void testCreateSecureRandom() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // -----------------------------------------------------------------
        // 1) Normal case – algorithm only, no provider
        // -----------------------------------------------------------------
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider(null); // explicit, though default is null
        SecureRandom sr1 = bean.createSecureRandom();
        assertNotNull("SecureRandom should not be null", sr1);
        assertEquals("Algorithm should be SHA1PRNG", "SHA1PRNG", sr1.getAlgorithm());

        // -----------------------------------------------------------------
        // 2) Normal case – algorithm with a known provider (if available)
        // -----------------------------------------------------------------
        String knownProvider = "SUN";
        Provider prov = Security.getProvider(knownProvider);
        if (prov != null) {
            bean.setProvider(knownProvider);
            SecureRandom sr2 = bean.createSecureRandom();
            assertNotNull("SecureRandom with provider should not be null", sr2);
            assertEquals("Algorithm should still be SHA1PRNG", "SHA1PRNG", sr2.getAlgorithm());
            assertEquals("Provider name should be SUN", knownProvider, sr2.getProvider().getName());
        } else {
            // If the SUN provider is not present on the runtime, we simply skip this part.
            System.out.println("Provider \"SUN\" not available on this JVM – provider‑specific assertions skipped.");
        }

        // -----------------------------------------------------------------
        // 3) Error case – unknown algorithm
        // -----------------------------------------------------------------
        bean.setAlgorithm("NON_EXISTENT_ALGO");
        bean.setProvider(null);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(), Matchers.containsString("NON_EXISTENT_ALGO"));
        }

        // -----------------------------------------------------------------
        // 4) Error case – unknown provider
        // -----------------------------------------------------------------
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("NON_EXISTENT_PROVIDER");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(), Matchers.containsString("NON_EXISTENT_PROVIDER"));
        }
    }
}
