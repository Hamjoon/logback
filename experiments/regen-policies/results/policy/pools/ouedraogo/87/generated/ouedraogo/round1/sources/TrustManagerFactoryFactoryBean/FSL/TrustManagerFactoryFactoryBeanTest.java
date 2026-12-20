package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Unit tests for {@link TrustManagerFactoryFactoryBean}.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Verify that {@link TrustManagerFactoryFactoryBean#getAlgorithm()} returns the
     * default algorithm when no algorithm has been set.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be used when none is set", expected, bean.getAlgorithm());
    }

    /**
     * Verify that setting an algorithm updates the value returned by {@code getAlgorithm()}.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());
    }

    /**
     * Verify that {@code getProvider()} returns {@code null} when no provider is set,
     * and returns the configured value after {@code setProvider()} is called.
     */
    @Test
    public void testGetAndSetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null initially", bean.getProvider());

        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());

        bean.setProvider(null);
        assertNull("Provider should be null after resetting to null", bean.getProvider());
    }

    /**
     * Create a {@link TrustManagerFactory} using only the algorithm (no provider).
     * The returned factory must have the requested algorithm.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmOnly()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX"); // PKIX is the standard algorithm shipped with the JDK
        bean.setProvider(null);    // explicit null to emphasise default provider usage

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should not be null", tmf);
        assertEquals("Factory algorithm must match the configured value", "PKIX", tmf.getAlgorithm());
        // provider is implementation dependent; we only assert that it is non‑null
        assertNotNull("Provider should be resolved by the platform", tmf.getProvider());
    }

    /**
     * Create a {@link TrustManagerFactory} using both a known algorithm and a known provider.
     * The returned factory must have the requested algorithm and provider.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Use the default algorithm and discover a provider that supports it
        String algorithm = bean.getAlgorithm(); // default algorithm
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(algorithm);
        String providerName = defaultFactory.getProvider().getName();

        bean.setAlgorithm(algorithm);
        bean.setProvider(providerName);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should not be null", tmf);
        assertEquals("Algorithm must match the configured value", algorithm, tmf.getAlgorithm());
        assertEquals("Provider must match the configured value", providerName, tmf.getProvider().getName());
    }

    /**
     * Verify that an unknown algorithm results in {@link NoSuchAlgorithmException}
     * when {@code createTrustManagerFactory()} is invoked.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        // provider left null to use the default provider
        bean.createTrustManagerFactory(); // should throw
    }

    /**
     * Verify that an unknown provider results in {@link NoSuchProviderException}
     * when {@code createTrustManagerFactory()} is invoked.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithUnknownProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw
    }

    /**
     * Verify that resetting the algorithm to {@code null} restores the default algorithm.
     */
    @Test
    public void testResetAlgorithmToNullRestoresDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());

        bean.setAlgorithm(null);
        assertEquals("After resetting to null the default algorithm should be returned",
                TrustManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    /**
     * Verify that {@code createTrustManagerFactory()} works when both algorithm and provider are {@code null},
     * which means it should use the platform defaults for both.
     */
    @Test
    public void testCreateWithDefaults()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // leave both properties unset (null)
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created with default configuration", tmf);
        assertEquals("Algorithm should be the platform default",
                TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
        assertNotNull("Provider should be resolved by the platform", tmf.getProvider());
    }
}
