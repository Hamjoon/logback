package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.junit.Assume;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyManagerFactoryFactoryBeanTest {

    private KeyManagerFactoryFactoryBean bean;
    private String defaultAlgorithm;
    private String knownProvider; // a provider that actually supports KeyManagerFactory

    @Before
    public void setUp() {
        bean = new KeyManagerFactoryFactoryBean();
        defaultAlgorithm = KeyManagerFactory.getDefaultAlgorithm();

        // Discover a provider that offers a KeyManagerFactory service.
        // This makes the test robust across different JDK distributions.
        knownProvider = null;
        for (Provider p : Security.getProviders()) {
            if (p.getService("KeyManagerFactory", defaultAlgorithm) != null) {
                knownProvider = p.getName();
                break;
            }
        }
        // If we cannot find any provider (very unlikely on a standard JDK) the
        // provider‑related tests will be skipped.
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        // No algorithm set -> should return the JDK default.
        assertEquals(defaultAlgorithm, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        String customAlg = "SunX509"; // typical algorithm, also the default on most JDKs
        bean.setAlgorithm(customAlg);
        assertEquals(customAlg, bean.getAlgorithm());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        assertNull(bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        Assume.assumeNotNull(knownProvider);
        bean.setProvider(knownProvider);
        assertEquals(knownProvider, bean.getProvider());
    }

    @Test
    public void testCreateKeyManagerFactoryWithDefaultConfiguration()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        // No algorithm, no provider set.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(defaultAlgorithm, kmf.getAlgorithm());
        // Provider should be the default provider (may be null, which is fine)
        assertNotNull(kmf.getProvider());
    }

    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String customAlg = defaultAlgorithm; // using a known algorithm ensures success
        bean.setAlgorithm(customAlg);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(customAlg, kmf.getAlgorithm());
    }

    @Test
    public void testCreateKeyManagerFactoryWithProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        Assume.assumeNotNull(knownProvider);
        bean.setProvider(knownProvider);
        // Use the default algorithm together with the known provider
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(defaultAlgorithm, kmf.getAlgorithm());
        assertEquals(knownProvider, kmf.getProvider().getName());
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryWithUnknownAlgorithmThrows()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        bean.setAlgorithm("ThisAlgorithmDoesNotExist");
        // No provider set – the default provider will be asked for this bogus algorithm.
        bean.createKeyManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryWithUnknownProviderThrows()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        bean.setProvider("DefinitelyNotARealProvider");
        // Use a valid algorithm so the failure is due to the provider, not the algorithm.
        bean.setAlgorithm(defaultAlgorithm);
        bean.createKeyManagerFactory();
    }

    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        Assume.assumeNotNull(knownProvider);
        // Choose a known algorithm that the discovered provider supports.
        // Since we used the provider discovery loop, we know the defaultAlgorithm works.
        bean.setAlgorithm(defaultAlgorithm);
        bean.setProvider(knownProvider);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(defaultAlgorithm, kmf.getAlgorithm());
        assertEquals(knownProvider, kmf.getProvider().getName());
    }
}
