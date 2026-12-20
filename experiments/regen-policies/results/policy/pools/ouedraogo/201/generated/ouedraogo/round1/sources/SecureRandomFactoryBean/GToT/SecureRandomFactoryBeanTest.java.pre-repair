package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecureRandomFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic getter / setter behaviour</li>
 *   <li>Normal creation of {@link SecureRandom} with default configuration</li>
 *   <li>Creation with explicitly supplied algorithm and/or provider</li>
 *   <li>Edge‑case handling – null values, unknown algorithm, unknown provider</li>
 *   <li>Verification that the exception messages contain the supplied
 *       algorithm / provider (as required by the implementation)</li>
 * </ul>
 */
public class SecureRandomFactoryBeanTest {

    /* --------------------------------------------------------------
     *  Public method signatures extracted from SecureRandomFactoryBean
     * --------------------------------------------------------------
     *
     * public SecureRandom createSecureRandom()
     *        throws NoSuchProviderException, NoSuchAlgorithmException
     *
     * public String getAlgorithm()
     *
     * public void setAlgorithm(String algorithm)
     *
     * public String getProvider()
     *
     * public void setProvider(String provider)
     *
     * -------------------------------------------------------------- */

    /*** ----------  Getter / Setter basic tests ---------- ***/

    @Test
    public void testDefaultAlgorithmIsUsedWhenNoneSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals("Default algorithm should be SSL.DEFAULT_SECURE_RANDOM_ALGORITHM",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String alg = "SHA1PRNG";
        bean.setAlgorithm(alg);
        assertEquals("Algorithm getter should return the value set via setter", alg, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String prov = "SUN";
        bean.setProvider(prov);
        assertEquals("Provider getter should return the value set via setter", prov, bean.getProvider());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("Provider should be null if not set", bean.getProvider());
    }

    /*** ----------  Normal SecureRandom creation ---------- ***/

    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance must not be null with default settings", sr);
        // The algorithm used internally should be the default one.
        assertEquals("Algorithm of created SecureRandom should match default",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, sr.getAlgorithm());
    }

    @Test
    public void testCreateSecureRandomWithExplicitAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    @Test
    public void testCreateSecureRandomWithAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN");   // "SUN" is a standard JDK provider
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    /*** ----------  Edge‑case and exception tests ---------- ***/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateSecureRandomWithInvalidAlgorithmThrowsException() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createSecureRandom(); // should propagate NoSuchAlgorithmException
    }

    @Test
    public void testExceptionMessageForInvalidAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusAlg = "NON_EXISTENT_ALG";
        bean.setAlgorithm(bogusAlg);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Exception message must contain the algorithm name",
                    ex.getMessage().contains(bogusAlg));
        } catch (Exception unexpected) {
            fail("Unexpected exception type: " + unexpected);
        }
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateSecureRandomWithInvalidProviderThrowsException() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // algorithm may be default – still invalid provider should cause exception
        bean.createSecureRandom();
    }

    @Test
    public void testExceptionMessageForInvalidProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusProv = "NO_SUCH_PROVIDER";
        bean.setProvider(bogusProv);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message must contain the provider name",
                    ex.getMessage().contains(bogusProv));
        } catch (Exception unexpected) {
            fail("Unexpected exception type: " + unexpected);
        }
    }

    @Test
    public void testCreateSecureRandomWithNullAlgorithmButValidProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        // algorithm is left null -> default algorithm is used together with provider
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, sr.getAlgorithm());
    }

    @Test
    public void testCreateSecureRandomWithNullProviderButValidAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        // provider left null -> default provider is used
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }
}
