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
public class SecureRandomFactoryBean_createSecureRandom_1_SBTest {

    @Test
    public void testCreateSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // -----------------------------------------------------------------
        // 1) Default provider (null) – should obtain a SecureRandom using only
        //    the algorithm.
        // -----------------------------------------------------------------
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider(null); // explicit, though default is null
        SecureRandom sr1 = bean.createSecureRandom();

        assertNotNull("SecureRandom should not be null when algorithm is valid", sr1);
        assertEquals("Algorithm of SecureRandom should match the bean's algorithm",
                "SHA1PRNG", sr1.getAlgorithm());

        // -----------------------------------------------------------------
        // 2) Specified provider – should obtain a SecureRandom using both
        //    algorithm and provider.
        // -----------------------------------------------------------------
        bean.setProvider("SUN"); // "SUN" is a standard provider on most JDKs
        SecureRandom sr2 = bean.createSecureRandom();

        assertNotNull("SecureRandom with provider should not be null", sr2);
        assertEquals("Algorithm should still be SHA1PRNG", "SHA1PRNG", sr2.getAlgorithm());
        assertNotNull("Provider should be set on the SecureRandom instance", sr2.getProvider());
        assertEquals("Provider name should be SUN", "SUN", sr2.getProvider().getName());

        // -----------------------------------------------------------------
        // 3) Invalid algorithm – should propagate NoSuchAlgorithmException
        // -----------------------------------------------------------------
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.setProvider(null);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // Verify that the exception message contains the problematic algorithm name
            assertThat(e.getMessage(), Matchers.containsString("THIS_ALGORITHM_DOES_NOT_EXIST"));
        }
    }
}
