package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Provider;
import java.security.Security;

/**
 * Unit tests for {@link SecureRandomFactoryBean}.
 */
public class SecureRandomFactoryBeanTest {

    /**
     * Helper that returns the name of a provider that is guaranteed to exist on a
     * standard JDK (e.g. "SUN"). If none is found the test will be skipped.
     */
    private static String getExistingProviderName() {
        for (Provider p : Security.getProviders()) {
            if (p.getName() != null && !p.getName().isEmpty()) {
                return p.getName();
            }
        }
        // Fallback – most JDKs have "SUN"
        return "SUN";
    }

    @Test
    public void getAlgorithmReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("algorithm field should be null initially", 
                   TestUtil.getPrivateField(bean, "algorithm"));
        assertEquals("Should return default algorithm when none is configured",
                     SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                     bean.getAlgorithm());
    }

    @Test
    public void setAndGetAlgorithmWorks() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        assertEquals("SHA1PRNG", bean.getAlgorithm());
    }

    @Test
    public void getProviderReturnsNullWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void setAndGetProviderWorks() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void createSecureRandomUsesDefaultAlgorithmAndNoProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, sr.getAlgorithm());
    }

    @Test
    public void createSecureRandomWithCustomAlgorithmAndNoProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    @Test
    public void createSecureRandomWithCustomAlgorithmAndValidProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String providerName = getExistingProviderName();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider(providerName);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
        // Provider information is not exposed directly by SecureRandom, but the
        // successful creation proves the provider was accepted.
    }

    @Test
    public void createSecureRandomWithValidAlgorithmAndProviderOnly() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String providerName = getExistingProviderName();
        bean.setProvider(providerName);
        // algorithm left null – default algorithm will be used with the provider
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, sr.getAlgorithm());
    }

    @Test
    public void createSecureRandomThrowsNoSuchProviderExceptionForUnknownProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("com.example.nonexistent.Provider");
        bean.setAlgorithm("SHA1PRNG"); // any valid algorithm
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("no such secure random provider"));
            assertThat(ex.getMessage(), containsString("com.example.nonexistent.Provider"));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex);
        }
    }

    @Test
    public void createSecureRandomThrowsNoSuchAlgorithmExceptionForUnknownAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("com.example.NonexistentAlgorithm");
        // provider left null to use default provider
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString("no such secure random algorithm"));
            assertThat(ex.getMessage(), containsString("com.example.NonexistentAlgorithm"));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex);
        }
    }

    /**
     * Utility class to read private fields via reflection for test assertions.
     */
    private static class TestUtil {
        static Object getPrivateField(Object target, String fieldName) {
            try {
                java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
