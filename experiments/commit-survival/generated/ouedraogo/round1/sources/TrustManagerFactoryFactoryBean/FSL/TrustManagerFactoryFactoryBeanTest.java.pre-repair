package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Verify that the default algorithm is returned when none is configured.
     */
    @Test
    public void getAlgorithmReturnsDefaultWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be used when none is set", expected, bean.getAlgorithm());
    }

    /**
     * Verify that a custom algorithm set via the setter is returned by the getter.
     */
    @Test
    public void setAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("MyAlgorithm");
        assertEquals("MyAlgorithm", bean.getAlgorithm());
    }

    /**
     * Verify that provider getter returns null when not set.
     */
    @Test
    public void getProviderReturnsNullWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    /**
     * Verify that a custom provider set via the setter is returned by the getter.
     */
    @Test
    public void setAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("MyProvider");
        assertEquals("MyProvider", bean.getProvider());
    }

    /**
     * Create a TrustManagerFactory without specifying a provider.
     * The factory should be created using the default algorithm and the
     * platform's default provider.
     */
    @Test
    public void createTrustManagerFactoryWithoutProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use the default algorithm (no explicit set)
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("TrustManagerFactory should be created", tmf);
        assertEquals("Algorithm should match default",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
    }

    /**
     * Create a TrustManagerFactory with a known provider.
     * The test picks the first provider returned by {@link Security#getProviders()}.
     */
    @Test
    public void createTrustManagerFactoryWithValidProvider() throws Exception {
        // Find a provider that is guaranteed to exist in a standard JDK
        Provider[] providers = Security.getProviders();
        assertTrue("At least one provider must be present", providers.length > 0);
        String providerName = providers[0].getName();

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        // Use the default algorithm
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should be created with provider", tmf);
        assertEquals("Provider name should match the one set",
                providerName, tmf.getProvider().getName());
        assertEquals("Algorithm should be the default algorithm",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
    }

    /**
     * Verify that an unknown provider name results in a NoSuchProviderException.
     */
    @Test(expected = NoSuchProviderException.class)
    public void createTrustManagerFactoryWithInvalidProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use the default algorithm – the call should fail because the provider is unknown
        bean.createTrustManagerFactory();
    }

    /**
     * Verify that an unknown algorithm results in a NoSuchAlgorithmException.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void createTrustManagerFactoryWithInvalidAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        // No provider set – the call should fail because the algorithm is unknown
        bean.createTrustManagerFactory();
    }

    /**
     * Verify that when both algorithm and provider are set to valid values,
     * the created TrustManagerFactory reflects both settings.
     */
    @Test
    public void createTrustManagerFactoryWithValidAlgorithmAndProvider() throws Exception {
        // Choose a provider that is guaranteed to exist
        Provider[] providers = Security.getProviders();
        assertTrue("At least one provider must be present", providers.length > 0);
        String providerName = providers[0].getName();

        // Use the default algorithm – it is always recognised by any provider that implements TrustManagerFactory
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        bean.setAlgorithm(algorithm);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created", tmf);
        assertEquals("Algorithm should match the one set", algorithm, tmf.getAlgorithm());
        assertEquals("Provider should match the one set", providerName, tmf.getProvider().getName());
    }

    /**
     * Ensure that setting algorithm to null reverts to the default algorithm.
     */
    @Test
    public void setAlgorithmToNullFallsBackToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("When algorithm is set to null, default should be used",
                TrustManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /**
     * Ensure that setting provider to null results in a null provider in the bean.
     */
    @Test
    public void setProviderToNullResultsInNullProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }
}
