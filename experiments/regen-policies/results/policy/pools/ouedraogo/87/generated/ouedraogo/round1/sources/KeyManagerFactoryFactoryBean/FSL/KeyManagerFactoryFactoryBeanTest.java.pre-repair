package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Unit tests for {@link KeyManagerFactoryFactoryBean}.
 * The tests cover default values, setter/getter behaviour and the
 * {@code createKeyManagerFactory()} method for both successful and
 * exceptional scenarios.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * When no algorithm is configured the bean should return the JDK default.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned", expected, bean.getAlgorithm());
    }

    /**
     * Setting an algorithm should be reflected by {@code getAlgorithm()}.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = "SunX509"; // common algorithm that exists on standard JDKs
        bean.setAlgorithm(algo);
        assertEquals("Algorithm getter should return the value set via setter", algo, bean.getAlgorithm());
    }

    /**
     * Setting and getting the provider name works as expected.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String provider = "SunJSSE"; // typical provider on Oracle/OpenJDK
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    /**
     * Creating a KeyManagerFactory with only the default algorithm (no provider)
     * should succeed.
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaultProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use the default algorithm; do not set a provider.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created", kmf);
        // The algorithm used by the factory is the default one.
        assertEquals("Factory algorithm should match default", KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /**
     * Creating a KeyManagerFactory with an explicit, valid provider should succeed.
     */
    @Test
    public void testCreateKeyManagerFactoryWithValidProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.setProvider("SunJSSE"); // most JDKs ship this provider
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with explicit provider", kmf);
    }

    /**
     * Supplying an unknown provider name must result in {@link NoSuchProviderException}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithInvalidProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.setProvider("ThisProviderDoesNotExist12345");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException to be thrown for unknown provider");
        } catch (NoSuchProviderException e) {
            // Expected path
            assertTrue(e.getMessage().contains("ThisProviderDoesNotExist12345"));
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException: " + e.getMessage());
        }
    }

    /**
     * Supplying an unknown algorithm name must result in {@link NoSuchAlgorithmException}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithInvalidAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("AlgorithmThatDoesNotExistXYZ");
        // No provider is set, so the default provider will be used.
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException to be thrown for unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // Expected path
            assertTrue(e.getMessage().contains("AlgorithmThatDoesNotExistXYZ"));
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException: " + e.getMessage());
        }
    }

    /**
     * When the provider is explicitly set to {@code null}, the bean should behave
     * as if no provider was configured (i.e., delegate to the default provider).
     */
    @Test
    public void testCreateKeyManagerFactoryWithNullProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.setProvider(null); // explicit null
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created when provider is null", kmf);
    }
}
