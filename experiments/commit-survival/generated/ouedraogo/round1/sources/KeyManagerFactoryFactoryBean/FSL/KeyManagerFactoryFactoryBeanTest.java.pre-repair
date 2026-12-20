package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * JUnit 4 test suite for {@link KeyManagerFactoryFactoryBean}.
 * The tests cover default behaviour, getters/setters and the creation
 * of {@link KeyManagerFactory} instances with both valid and invalid
 * configuration values.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Verify that {@code getAlgorithm()} returns the JDK default algorithm
     * when no algorithm has been set.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    /**
     * Verify that {@code setAlgorithm()} stores the value and that
     * {@code getAlgorithm()} returns it unchanged.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");
        assertEquals("SunX509", bean.getAlgorithm());
    }

    /**
     * Verify that {@code getProvider()} returns {@code null} when no provider
     * has been set.
     */
    @Test
    public void testGetProviderReturnsNullWhenUnset() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull(bean.getProvider());
    }

    /**
     * Verify that {@code setProvider()} stores the value and that
     * {@code getProvider()} returns it unchanged.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("DummyProvider");
        assertEquals("DummyProvider", bean.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} using the bean with no explicit
     * configuration. The result must use the default algorithm and the
     * default provider (i.e. provider argument is omitted).
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaults() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), kmf.getAlgorithm());
        // Provider is whatever the platform supplies as the default – we only
        // assert that it is non‑null.
        assertNotNull(kmf.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} after setting a known algorithm.
     * No provider is set, so the default provider must be used.
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509"); // known algorithm on all Oracle/OpenJDK JVMs
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertEquals("SunX509", kmf.getAlgorithm());
        assertNotNull(kmf.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} after setting a known provider
     * (derived from a default factory). The algorithm is left as default.
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomProvider() throws Exception {
        // Obtain a provider name that is guaranteed to exist on the current JVM
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), kmf.getAlgorithm());
        assertEquals(providerName, kmf.getProvider().getName());
    }

    /**
     * Create a {@link KeyManagerFactory} after setting both a known algorithm
     * and a known provider.
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithmAndProvider() throws Exception {
        // Use the same provider as before – it is guaranteed to support SunX509.
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");
        bean.setProvider(providerName);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertEquals("SunX509", kmf.getAlgorithm());
        assertEquals(providerName, kmf.getProvider().getName());
    }

    /**
     * Verify that an unknown algorithm causes {@link NoSuchAlgorithmException}
     * to be thrown when {@code createKeyManagerFactory()} is invoked.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryThrowsNoSuchAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createKeyManagerFactory(); // should throw
    }

    /**
     * Verify that an unknown provider causes {@link NoSuchProviderException}
     * to be thrown when {@code createKeyManagerFactory()} is invoked.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryThrowsNoSuchProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a valid algorithm so that the failure is due to the provider.
        bean.setAlgorithm("SunX509");
        bean.createKeyManagerFactory(); // should throw
    }

    /**
     * Edge case: setting an empty string as algorithm should be accepted by
     * the bean (it simply forwards the value). The underlying JDK call will
     * then fail with {@link NoSuchAlgorithmException}.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryWithEmptyAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("");
        bean.createKeyManagerFactory();
    }

    /**
     * Edge case: setting an empty string as provider should be treated as a
     * non‑null provider name and therefore cause {@link NoSuchProviderException}
     * when the factory is created.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryWithEmptyProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("");
        bean.setAlgorithm("SunX509");
        bean.createKeyManagerFactory();
    }
}
