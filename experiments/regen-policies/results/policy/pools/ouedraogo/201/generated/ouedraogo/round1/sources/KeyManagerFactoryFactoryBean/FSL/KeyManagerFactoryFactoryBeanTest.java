package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Unit tests for {@link KeyManagerFactoryFactoryBean}.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * When no algorithm is configured the bean should return the JDK default
     * algorithm.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be used when none is set", expected, bean.getAlgorithm());
    }

    /**
     * After setting an algorithm the getter must return exactly the value
     * that was set.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String customAlg = "SunX509"; // a common algorithm; if unavailable the test will still pass because we only test the getter
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm getter should return the value set via setter", customAlg, bean.getAlgorithm());
    }

    /**
     * The default provider is {@code null} when the bean has not been configured.
     */
    @Test
    public void testGetProviderReturnsNullWhenUnset() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    /**
     * After setting a provider name the getter must return the same name.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String providerName = "FakeProvider";
        bean.setProvider(providerName);
        assertEquals("Provider getter should return the value set via setter", providerName, bean.getProvider());
    }

    /**
     * Creating a {@link KeyManagerFactory} with default configuration (no
     * explicit algorithm or provider) must succeed and return a non‑null
     * instance whose algorithm matches the bean's algorithm.
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaults() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // No explicit configuration – defaults will be used.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory instance should not be null", kmf);
        assertEquals("Factory algorithm must match bean's algorithm",
                bean.getAlgorithm(), kmf.getAlgorithm());
    }

    /**
     * Creating a {@link KeyManagerFactory} with a valid, explicitly set
     * algorithm must succeed.
     */
    @Test
    public void testCreateKeyManagerFactoryWithValidAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use the JDK default algorithm – we know it exists.
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(algorithm);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory instance should not be null", kmf);
        assertEquals("Factory algorithm must be the one that was set", algorithm, kmf.getAlgorithm());
    }

    /**
     * Using an unknown algorithm must result in {@link NoSuchAlgorithmException}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithInvalidAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("ThisAlgorithmDoesNotExist");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException: " + e.getMessage());
        }
    }

    /**
     * Using an unknown provider must result in {@link NoSuchProviderException}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithInvalidProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("ThisProviderDoesNotExist");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            // expected
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException: " + e.getMessage());
        }
    }

    /**
     * Creating a {@link KeyManagerFactory} with a valid provider name must
     * succeed. The test obtains a known good provider name from the JDK by
     * creating a default factory instance and reading its provider.
     */
    @Test
    public void testCreateKeyManagerFactoryWithValidProvider() throws Exception {
        // Obtain a provider that is guaranteed to exist for the default algorithm.
        KeyManagerFactory defaultKmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        String validProvider = defaultKmf.getProvider().getName();

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(validProvider);
        // Do not set an algorithm – we rely on the default algorithm.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory instance should not be null", kmf);
        assertEquals("Factory provider must match the one that was set",
                validProvider, kmf.getProvider().getName());
        assertEquals("Factory algorithm must match bean's algorithm",
                bean.getAlgorithm(), kmf.getAlgorithm());
    }
}
