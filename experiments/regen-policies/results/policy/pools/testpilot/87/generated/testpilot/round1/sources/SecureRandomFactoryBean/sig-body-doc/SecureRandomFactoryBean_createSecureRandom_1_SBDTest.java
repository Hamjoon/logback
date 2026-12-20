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
    public void testCreateSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException {
        // ----- happy path: valid algorithm, default provider -----
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");               // a commonly‑available algorithm
        SecureRandom sr = bean.createSecureRandom(); // should succeed
        assertNotNull("SecureRandom instance should not be null", sr);
        assertThat("Returned object should be a SecureRandom", sr, Matchers.instanceOf(SecureRandom.class));

        // ----- error path: unknown algorithm -----
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST_12345");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // Verify that the exception message mentions the bogus algorithm name
            assertThat(e.getMessage(), Matchers.containsString("THIS_ALGORITHM_DOES_NOT_EXIST_12345"));
        }
    }
}
