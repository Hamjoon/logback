package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBeanTest {

    // ----------------------------------------------------------------------
    // Public method signatures extracted from SecureRandomFactoryBean
    // ----------------------------------------------------------------------
    // public SecureRandom createSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException
    // public String getAlgorithm()
    // public void setAlgorithm(String algorithm)
    // public String getProvider()
    // public void setProvider(String provider)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testDefaultAlgorithmWhenNoneSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // No algorithm set, should return the default defined in SSL
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertEquals(algo, bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithmToNullFallsBackToDefault() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(null);
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals(provider, bean.getProvider());
    }

    @Test
    public void testCreateSecureRandomWithDefaultSettings() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // No algorithm/provider set – should use defaults and succeed
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // The algorithm used internally is the default; we can only check that it is not null
    }

    @Test
    public void testCreateSecureRandomWithExplicitAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void testCreateSecureRandomWithExplicitProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN"); // "SUN" is a standard provider in the JDK
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void testCreateSecureRandomWithProviderOnlyUsesDefaultAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        // algorithm left null → default algorithm should be used
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testCreateSecureRandomWithInvalidAlgorithmThrowsException() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue(ex.getMessage().contains("no such secure random algorithm"));
            assertTrue(ex.getMessage().contains("THIS_ALGORITHM_DOES_NOT_EXIST"));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex.getMessage());
        }
    }

    @Test
    public void testCreateSecureRandomWithInvalidProviderThrowsException() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");
        bean.setAlgorithm("SHA1PRNG"); // valid algorithm
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException ex) {
            assertTrue(ex.getMessage().contains("no such secure random provider"));
            assertTrue(ex.getMessage().contains("NON_EXISTENT_PROVIDER_12345"));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex.getMessage());
        }
    }

    @Test
    public void testCreateSecureRandomWhenBothAlgorithmAndProviderInvalid() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("BAD_ALGO");
        bean.setProvider("BAD_PROVIDER");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException or NoSuchAlgorithmException to be thrown");
        } catch (NoSuchProviderException ex) {
            // Provider error takes precedence
            assertTrue(ex.getMessage().contains("no such secure random provider"));
            assertTrue(ex.getMessage().contains("BAD_PROVIDER"));
        } catch (NoSuchAlgorithmException ex) {
            // If provider happens to exist, algorithm error would be reported
            assertTrue(ex.getMessage().contains("no such secure random algorithm"));
            assertTrue(ex.getMessage().contains("BAD_ALGO"));
        }
    }

    @Test
    public void testSetAlgorithmAndProviderNullValues() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(null);
        bean.setProvider(null);
        // Should fall back to defaults and still be able to create a SecureRandom instance
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void testProviderGetterReturnsNullWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void testAlgorithmGetterReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }
}
