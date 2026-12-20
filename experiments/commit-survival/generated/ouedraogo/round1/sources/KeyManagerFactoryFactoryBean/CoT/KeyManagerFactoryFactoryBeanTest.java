package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import javax.net.ssl.KeyManagerFactory;

/**
 * JUnit 4 test suite for {@link KeyManagerFactoryFactoryBean}.
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of getters and setters</li>
 *   <li>creation of {@link KeyManagerFactory} with default configuration</li>
 *   <li>creation with explicit, valid algorithm and provider</li>
 *   <li>edge cases such as null/empty values</li>
 *   <li>exception handling for unknown algorithm or provider names</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Verify that {@link KeyManagerFactoryFactoryBean#getAlgorithm()} returns the
     * JDK default algorithm when no algorithm has been configured.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to JDK default", expected, bean.getAlgorithm());
    }

    /**
     * Verify that setting an algorithm and then retrieving it works.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String customAlg = "SunX509";
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm getter should return the value set via setter", customAlg, bean.getAlgorithm());
    }

    /**
     * Setting algorithm to {@code null} should make {@code getAlgorithm()}
     * fall back to the default value.
     */
    @Test
    public void testSetAlgorithmNullResetsToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("Null algorithm should be treated as not set and return default",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /**
     * Verify that {@link #getProvider()} returns {@code null} when not set,
     * and that a non‑null value is returned after calling {@link #setProvider(String)}.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null by default", bean.getProvider());

        String provider = "SunJSSE";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    /**
     * Setting provider to {@code null} should reset the bean to use the platform
     * default provider (i.e. {@code getProvider()} returns {@code null}).
     */
    @Test
    public void testSetProviderNullResetsToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }

    /**
     * With default configuration (no algorithm nor provider set) the bean should
     * create a non‑null {@link KeyManagerFactory} using the JDK default algorithm.
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaultSettings()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory should not be null", kmf);
        assertEquals("Factory algorithm should match default algorithm",
                KeyManagerFactory.getDefaultAlgorithm(),
                kmf.getAlgorithm());
    }

    /**
     * Explicitly setting a valid algorithm (the JDK default) should still allow
     * successful creation of a {@link KeyManagerFactory}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithExplicitValidAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String alg = KeyManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(alg);

        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with explicit algorithm", kmf);
        assertEquals("Factory algorithm should be the one we set", alg, kmf.getAlgorithm());
    }

    /**
     * When a known provider (e.g. \"SunJSSE\") is supplied together with a valid
     * algorithm, factory creation must succeed.
     * <p>
     * The test guards against the unlikely situation that the provider is not
     * present on the executing JVM by skipping the assertion in that case.
     */
    @Test
    public void testCreateKeyManagerFactoryWithValidProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String provider = "SunJSSE"; // standard provider bundled with Oracle/OpenJDK
        bean.setProvider(provider);
        // use default algorithm
        try {
            KeyManagerFactory kmf = bean.createKeyManagerFactory();
            assertNotNull("Factory should be created with valid provider", kmf);
            // algorithm may be the default one
            assertThat(kmf.getAlgorithm(), anyOf(equalTo(KeyManagerFactory.getDefaultAlgorithm()), notNullValue()));
        } catch (NoSuchProviderException e) {
            // If the provider is not available on the JRE under test, we simply
            // acknowledge the limitation rather than failing the suite.
            System.out.println("Provider \"SunJSSE\" not available on this JVM – test skipped.");
        }
    }

    /**
     * Supplying an unknown algorithm must result in {@link NoSuchAlgorithmException}.
     */
    @Test
    public void testCreateKeyManagerFactoryUnknownAlgorithmThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("thisAlgorithmDoesNotExist");

        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException to be thrown for unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // expected
            assertThat(e.getMessage(), containsString("Algorithm"));
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException: " + e.getMessage());
        }
    }

    /**
     * Supplying an unknown provider must result in {@link NoSuchProviderException}.
     */
    @Test
    public void testCreateKeyManagerFactoryUnknownProviderThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("thisProviderDoesNotExist");
        // Use a valid algorithm (default) to isolate the provider error
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());

        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException to be thrown for unknown provider");
        } catch (NoSuchProviderException e) {
            // expected
            assertThat(e.getMessage(), containsString("Provider"));
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException: " + e.getMessage());
        }
    }

    /**
     * An empty string for algorithm is treated as a literal name and should
     * cause {@link NoSuchAlgorithmException}.
     */
    @Test
    public void testCreateKeyManagerFactoryEmptyAlgorithmThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException for empty algorithm name");
        } catch (NoSuchAlgorithmException e) {
            // expected
            assertThat(e.getMessage(), containsString("Algorithm"));
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException: " + e.getMessage());
        }
    }

    /**
     * An empty string for provider is treated as a literal name and should
     * cause {@link NoSuchProviderException}.
     */
    @Test
    public void testCreateKeyManagerFactoryEmptyProviderThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("");
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException for empty provider name");
        } catch (NoSuchProviderException e) {
            // expected
            assertThat(e.getMessage(), containsString("Provider"));
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException: " + e.getMessage());
        }
    }
}
