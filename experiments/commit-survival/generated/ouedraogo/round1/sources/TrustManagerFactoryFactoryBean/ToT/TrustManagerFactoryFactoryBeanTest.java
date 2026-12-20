package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Comprehensive JUnit‑4 test suite for {@link TrustManagerFactoryFactoryBean}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>default behaviour of getters</li>
 *   <li>setter/getter round‑trip</li>
 *   <li>successful creation of {@link TrustManagerFactory} with and without a provider</li>
 *   <li>error paths – unknown algorithm and unknown provider</li>
 * </ul>
 * No mocking is used; real {@link TrustManagerFactory} objects are created
 * via the standard JDK factories.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper that returns a provider name known to exist on the current JDK.
     * It creates a default {@link TrustManagerFactory} and extracts the provider
     * name from it. This avoids hard‑coding provider names that might differ
     * between JDK implementations.
     */
    private String obtainValidProviderName() throws NoSuchAlgorithmException {
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm());
        // The default factory always has a non‑null provider.
        return defaultFactory.getProvider().getName();
    }

    // ------------------------------------------------------------------------
    // Getter tests
    // ------------------------------------------------------------------------

    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to TrustManagerFactory.getDefaultAlgorithm()", expected,
                bean.getAlgorithm());
    }

    @Test
    public void getProvider_returnsNullWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null when not configured", bean.getProvider());
    }

    // ------------------------------------------------------------------------
    // Setter / getter round‑trip tests
    // ------------------------------------------------------------------------

    @Test
    public void setAndGetAlgorithm_roundTrip() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String algo = "PKIX"; // PKIX is guaranteed to exist on all modern JDKs
        bean.setAlgorithm(algo);
        assertEquals("Getter should return the value set via setAlgorithm()", algo, bean.getAlgorithm());
    }

    @Test
    public void setAndGetProvider_roundTrip() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String provider = obtainValidProviderName();
        bean.setProvider(provider);
        assertEquals("Getter should return the value set via setProvider()", provider, bean.getProvider());
    }

    // ------------------------------------------------------------------------
    // createTrustManagerFactory() successful paths
    // ------------------------------------------------------------------------

    @Test
    public void createTrustManagerFactory_withoutProvider_usesDefaultAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // No algorithm / provider set → defaults are used
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        // The algorithm used internally is the default one
        assertEquals("Algorithm used should be the default",
                TrustManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
        // Provider may be any default provider – just ensure it's non‑null
        assertNotNull("Provider of the created factory should not be null", tmf.getProvider());
    }

    @Test
    public void createTrustManagerFactory_withValidProviderAndAlgorithm()
            throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        String provider = obtainValidProviderName();

        bean.setAlgorithm(algorithm);
        bean.setProvider(provider);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertEquals("Factory's provider name must match the one set on the bean",
                provider, tmf.getProvider().getName());
        // The algorithm used by the factory is not directly exposed,
        // but we can verify that no exception was thrown and the provider matches.
    }

    // ------------------------------------------------------------------------
    // createTrustManagerFactory() error scenarios
    // ------------------------------------------------------------------------

    @Test(expected = NoSuchAlgorithmException.class)
    public void createTrustManagerFactory_unknownAlgorithm_throwsNoSuchAlgorithmException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        // Provider left null to let the default provider handle it
        bean.createTrustManagerFactory(); // should throw
    }

    @Test(expected = NoSuchProviderException.class)
    public void createTrustManagerFactory_unknownProvider_throwsNoSuchProviderException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.setProvider("com.example.NonExistentProvider");
        bean.createTrustManagerFactory(); // should throw
    }

    // ------------------------------------------------------------------------
    // Additional sanity checks (combined settings)
    // ------------------------------------------------------------------------

    @Test
    public void createTrustManagerFactory_whenAlgorithmSetButProviderNull_usesAlgorithmOnly()
            throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(algorithm);
        // provider stays null
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created with only algorithm set", tmf);
        // The algorithm is the one we set; we cannot read it back, but the call
        // succeeded, which proves the algorithm was recognised.
        assertThat(tmf.getProvider().getName(), notNullValue());
    }
}
