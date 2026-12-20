package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Comprehensive JUnit‑4 test suite for {@link TrustManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default behaviour of getters when no values have been set.</li>
 *   <li>Normal set / get cycles for {@code algorithm} and {@code provider}.</li>
 *   <li>Successful creation of {@link TrustManagerFactory} with default provider.</li>
 *   <li>Successful creation of {@link TrustManagerFactory} with an explicit, known provider.</li>
 *   <li>Failure cases when an unknown algorithm or provider is supplied.</li>
 *   <li>Interaction between algorithm and provider when one of them is {@code null}.</li>
 * </ul>
 *
 * No mocking frameworks are used – real JDK objects are instantiated.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * The default algorithm defined by the JDK should be returned when
     * no algorithm has been configured.
     */
    @Test
    public void testGetAlgorithm_returnsDefaultWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertThat(bean.getAlgorithm(), is(equalTo(expected)));
    }

    /**
     * After setting an explicit algorithm, {@link #getAlgorithm()} must return it.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String customAlg = "PKIX"; // guaranteed to exist on any standard JDK
        bean.setAlgorithm(customAlg);
        assertThat(bean.getAlgorithm(), is(equalTo(customAlg)));
    }

    /**
     * When no provider is configured, {@link #createTrustManagerFactory()} must
     * delegate to {@code TrustManagerFactory.getInstance(String)} using the
     * (possibly default) algorithm.
     */
    @Test
    public void testCreateFactoryWithDefaultProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use the default algorithm (no explicit set)
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is(equalTo(TrustManagerFactory.getDefaultAlgorithm())));
        // Provider is not set, so we cannot assert a concrete name, but it must be non‑null
        assertNotNull(tmf.getProvider());
    }

    /**
     * Verify that an explicit, known provider name can be used together with a
     * known algorithm to obtain a {@link TrustManagerFactory}.
     */
    @Test
    public void testCreateFactoryWithExplicitProvider() throws Exception {
        // Find a standard JSSE provider that is guaranteed to be present on the JDK.
        Provider knownProvider = null;
        for (Provider p : Security.getProviders()) {
            // The provider must support TrustManagerFactory service
            if (p.getService("TrustManagerFactory", TrustManagerFactory.getDefaultAlgorithm()) != null) {
                knownProvider = p;
                break;
            }
        }
        assertNotNull("No suitable JSSE provider found on this platform", knownProvider);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm()); // e.g. PKIX
        bean.setProvider(knownProvider.getName());

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is(equalTo(TrustManagerFactory.getDefaultAlgorithm())));
        assertThat(tmf.getProvider().getName(), is(equalTo(knownProvider.getName())));
    }

    /**
     * Supplying an unknown algorithm must result in {@link NoSuchAlgorithmException}
     * regardless of whether a provider is set.
     */
    @Test
    public void testCreateFactoryFailsWithUnknownAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("DefinitelyNotARealAlgorithm");

        // 1) without explicit provider
        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchAlgorithmException when using unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // 2) with a valid provider (use the default provider name we discovered above)
        Provider knownProvider = Security.getProviders()[0];
        bean.setProvider(knownProvider.getName());

        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchAlgorithmException when using unknown algorithm with explicit provider");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * Supplying an unknown provider name must result in {@link NoSuchProviderException}
     * when the algorithm itself is valid.
     */
    @Test
    public void testCreateFactoryFailsWithUnknownProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.setProvider("DefinitelyNotARealProvider");

        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchProviderException when using unknown provider");
        } catch (NoSuchProviderException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * Setting {@code null} for algorithm should revert to the default algorithm.
     */
    @Test
    public void testSetAlgorithmToNullRevertsToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertThat(bean.getAlgorithm(), is("PKIX"));

        bean.setAlgorithm(null);
        assertThat(bean.getAlgorithm(), is(equalTo(TrustManagerFactory.getDefaultAlgorithm())));
    }

    /**
     * Setting {@code null} for provider clears the explicit provider.
     */
    @Test
    public void testSetProviderToNullClearsProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE"); // any string; we only care about the getter
        assertThat(bean.getProvider(), is("SunJSSE"));

        bean.setProvider(null);
        assertNull(bean.getProvider());
    }
}
