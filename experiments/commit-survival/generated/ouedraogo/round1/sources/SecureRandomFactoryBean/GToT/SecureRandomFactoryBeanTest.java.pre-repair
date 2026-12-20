package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBeanTest {

    private SecureRandomFactoryBean bean;

    @Before
    public void setUp() {
        bean = new SecureRandomFactoryBean();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getAlgorithm() / setAlgorithm(String)                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetAlgorithm() {
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertEquals("Algorithm should be the one that was set", algo, bean.getAlgorithm());
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        // When no algorithm is set, the factory must return the library default.
        assertEquals("Default algorithm must be SSL.DEFAULT_SECURE_RANDOM_ALGORITHM",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithmNullResetsToDefault() {
        bean.setAlgorithm(null);
        assertEquals("Setting algorithm to null should revert to default",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getProvider() / setProvider(String)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetProvider() {
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals("Provider should be the one that was set", provider, bean.getProvider());
    }

    @Test
    public void testGetProviderWhenUnset() {
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for createSecureRandom()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateSecureRandomWithDefaultSettings() throws Exception {
        // No algorithm nor provider set – uses defaults.
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance must not be null", sr);
    }

    @Test
    public void testCreateSecureRandomWithCustomAlgorithmNoProvider() throws Exception {
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance must not be null when a valid algorithm is set", sr);
    }

    @Test
    public void testCreateSecureRandomWithCustomAlgorithmAndProvider() throws Exception {
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance must not be null when both algorithm and provider are valid", sr);
    }

    @Test
    public void testCreateSecureRandomWithDefaultAlgorithmAndProvider() throws Exception {
        // Only provider is set – default algorithm (SSL.DEFAULT_SECURE_RANDOM_ALGORITHM) is used.
        bean.setProvider("SUN");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom should be created with default algorithm and a valid provider", sr);
    }

    @Test
    public void testCreateSecureRandomInvalidAlgorithmThrowsException() {
        bean.setAlgorithm("THIS_ALGO_DOES_NOT_EXIST");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            assertTrue("Exception message should mention the algorithm",
                    e.getMessage().contains("no such secure random algorithm"));
        } catch (NoSuchProviderException e) {
            fail("Did not expect NoSuchProviderException when algorithm is invalid");
        }
    }

    @Test
    public void testCreateSecureRandomInvalidProviderThrowsException() {
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a known good algorithm so that the failure is due to the provider.
        bean.setAlgorithm("SHA1PRNG");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            assertTrue("Exception message should mention the provider",
                    e.getMessage().contains("no such secure random provider"));
        } catch (NoSuchAlgorithmException e) {
            fail("Did not expect NoSuchAlgorithmException when provider is invalid");
        }
    }

    @Test
    public void testCreateSecureRandomWithNullAlgorithmAndInvalidProvider() {
        // Algorithm defaults, provider invalid – should still fail with provider exception.
        bean.setProvider("INVALID_PROVIDER");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException because provider does not exist");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("no such secure random provider"));
        } catch (NoSuchAlgorithmException e) {
            fail("Did not expect NoSuchAlgorithmException when provider is invalid");
        }
    }
}
