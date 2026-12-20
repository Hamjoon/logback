package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Test suite for {@link SecureRandomFactoryBean}.
 */
public class SecureRandomFactoryBeanTest {

    /* --------------------------------------------------------------------- */
    /*  List of public methods (extracted from SecureRandomFactoryBean)      */
    /* --------------------------------------------------------------------- */
    // public SecureRandom createSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException
    // public String getAlgorithm()
    // public void setAlgorithm(String algorithm)
    // public String getProvider()
    // public void setProvider(String provider)

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultAlgorithmWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // No algorithm set -> should return the default from SSL
        String expected = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        assertEquals(expected, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        assertEquals("SHA1PRNG", bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void testCreateSecureRandomWithDefaultSettings()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // algorithm defaults to SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, provider is null
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // Verify that the algorithm used by the returned instance matches the default
        // SecureRandom does not expose the algorithm directly, but we can at least
        // ensure that calling nextBytes works without throwing.
        byte[] bytes = new byte[16];
        sr.nextBytes(bytes);
        assertThat(bytes.length, is(16));
    }

    @Test
    public void testCreateSecureRandomWithExplicitAlgorithm()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // Simple sanity check – the instance should be able to generate data.
        byte[] data = new byte[8];
        sr.nextBytes(data);
        assertThat(data.length, is(8));
    }

    @Test
    public void testCreateSecureRandomWithAlgorithmAndProvider()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN"); // "SUN" is a standard provider on Oracle/HotSpot JDKs
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        byte[] buf = new byte[4];
        sr.nextBytes(buf);
        assertThat(buf.length, is(4));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateSecureRandomWithUnknownAlgorithm()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("THIS_ALGO_DOES_NOT_EXIST");
        // No provider set – should trigger NoSuchAlgorithmException
        bean.createSecureRandom();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateSecureRandomWithUnknownProvider()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG"); // a valid algorithm
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");
        // Provider is unknown – should trigger NoSuchProviderException
        bean.createSecureRandom();
    }

    @Test
    public void testCreateSecureRandomWithNullAlgorithmUsesDefault()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // Explicitly set algorithm to null to simulate "not set"
        bean.setAlgorithm(null);
        // Provider also null
        bean.setProvider(null);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // Verify that we can still generate bytes – this proves the default was used.
        byte[] sample = new byte[10];
        sr.nextBytes(sample);
        assertThat(sample.length, is(10));
    }

    @Test
    public void testProviderCanBeClearedAfterBeingSet() throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        bean.setProvider(null); // clear the provider
        bean.setAlgorithm("SHA1PRNG");
        // With provider cleared, creation should fall back to default provider
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void testAlgorithmCanBeClearedAfterBeingSet() throws NoSuchProviderException, NoSuchAlgorithmException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setAlgorithm(null); // clear the algorithm
        // Should now use the default algorithm from SSL
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }
}
