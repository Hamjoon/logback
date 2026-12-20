package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrustManagerFactoryFactoryBeanTest {

    private TrustManagerFactoryFactoryBean bean;

    @Before
    public void setUp() {
        bean = new TrustManagerFactoryFactoryBean();
    }

    /**
     * Verify that the default algorithm is returned when none is configured.
     */
    @Test
    public void getAlgorithmReturnsDefaultWhenNotSet() {
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should be the default one", defaultAlg, bean.getAlgorithm());
    }

    /**
     * Verify that a custom algorithm can be set and retrieved.
     */
    @Test
    public void setAndGetAlgorithmWorks() {
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());
    }

    /**
     * Verify that the provider getter returns the value set via the setter.
     */
    @Test
    public void setAndGetProviderWorks() {
        bean.setProvider("MyProvider");
        assertEquals("MyProvider", bean.getProvider());
    }

    /**
     * When no provider is configured, the factory should be created using the default provider.
     */
    @Test
    public void createFactoryWithoutProviderUsesDefaultProvider() throws Exception {
        // Ensure default algorithm is used
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals(defaultAlg, bean.getAlgorithm());

        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertEquals("Algorithm should match default", defaultAlg, tmf.getAlgorithm());
        // Provider should be a non‑null provider supplied by the JDK
        assertNotNull("Provider should not be null", tmf.getProvider());
    }

    /**
     * When a custom algorithm is supplied (but no provider), the factory should be created
     * using that algorithm and the default provider.
     */
    @Test
    public void createFactoryWithCustomAlgorithm() throws Exception {
        bean.setAlgorithm("PKIX"); // PKIX is guaranteed to exist in standard JDKs
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull(tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
        assertNotNull(tmf.getProvider());
    }

    /**
     * When a known provider is supplied, the factory should be created using that provider.
     */
    @Test
    public void createFactoryWithProvider() throws Exception {
        // Retrieve a provider name that is guaranteed to exist on the current platform
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String knownProvider = defaultFactory.getProvider().getName();

        bean.setProvider(knownProvider);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull(tmf);
        assertEquals(knownProvider, tmf.getProvider().getName());
        // Algorithm should be the default one
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    /**
     * When both algorithm and provider are supplied, the created factory must reflect both.
     */
    @Test
    public void createFactoryWithAlgorithmAndProvider() throws Exception {
        // Use the default algorithm and a known provider
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(algorithm);
        String provider = defaultFactory.getProvider().getName();

        bean.setAlgorithm(algorithm);
        bean.setProvider(provider);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull(tmf);
        assertEquals(algorithm, tmf.getAlgorithm());
        assertEquals(provider, tmf.getProvider().getName());
    }

    /**
     * Supplying an unknown provider must result in NoSuchProviderException.
     */
    @Test(expected = NoSuchProviderException.class)
    public void createFactoryWithUnknownProviderThrowsException() throws Exception {
        bean.setProvider("non.existent.provider");
        // Use a valid algorithm so the failure is due to the provider
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.createTrustManagerFactory();
    }

    /**
     * Supplying an unknown algorithm must result in NoSuchAlgorithmException.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void createFactoryWithUnknownAlgorithmThrowsException() throws Exception {
        // Use a bogus algorithm name; provider is left null to use the default provider
        bean.setAlgorithm("NON_EXISTENT_ALG");
        bean.createTrustManagerFactory();
    }

    /**
     * Ensure that setting null for provider resets it to null and the factory uses the default provider.
     */
    @Test
    public void setProviderToNullResetsProvider() throws Exception {
        bean.setProvider(null);
        assertNull(bean.getProvider());

        // Should succeed using default provider
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertNotNull(tmf.getProvider());
    }

    /**
     * Ensure that setting null for algorithm resets it to default.
     */
    @Test
    public void setAlgorithmToNullResetsAlgorithm() throws Exception {
        bean.setAlgorithm(null);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }
}
