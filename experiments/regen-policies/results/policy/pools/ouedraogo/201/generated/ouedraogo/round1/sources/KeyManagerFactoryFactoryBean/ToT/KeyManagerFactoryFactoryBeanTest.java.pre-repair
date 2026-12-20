package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.junit.Assume;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests are written from the perspective of three “experts”:
 *
 * 1. **Expert A** – focuses on the simple getters/setters and default handling.
 * 2. **Expert B** – validates the successful creation of a {@link KeyManagerFactory}
 *    when valid configuration is supplied.
 * 3. **Expert C** – checks the error paths (invalid algorithm / provider).
 *
 * Each expert contributes one test per public method; the final file aggregates
 * all of them, covering typical use cases, edge cases and failure scenarios.
 */
public class KeyManagerFactoryFactoryBeanTest {

    private KeyManagerFactoryFactoryBean bean;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        bean = new KeyManagerFactoryFactoryBean();
    }

    /* -------------------------------------------------------------
     *  Expert A – getters / setters and default handling
     * ------------------------------------------------------------- */

    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        // default algorithm as defined by the JDK
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertThat(bean.getAlgorithm(), is(equalTo(expected)));
    }

    @Test
    public void setAlgorithm_andGetAlgorithm_work() {
        String customAlg = "SunX509";               // common algorithm on most JDKs
        bean.setAlgorithm(customAlg);
        assertThat(bean.getAlgorithm(), is(equalTo(customAlg)));
    }

    @Test
    public void getProvider_returnsNullWhenNotSet() {
        assertNull(bean.getProvider());
    }

    @Test
    public void setProvider_andGetProvider_work() {
        String provider = "SunJSSE";                 // default JSSE provider on Oracle/OpenJDK
        bean.setProvider(provider);
        assertThat(bean.getProvider(), is(equalTo(provider)));
    }

    /* -------------------------------------------------------------
     *  Expert B – successful creation of KeyManagerFactory
     * ------------------------------------------------------------- */

    @Test
    public void createKeyManagerFactory_usesDefaultAlgorithmWhenNoneSet()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        // No configuration at all -> default algorithm, default provider
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(KeyManagerFactory.getDefaultAlgorithm())));
    }

    @Test
    public void createKeyManagerFactory_usesCustomAlgorithmWithoutProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String customAlg = "SunX509";
        // Not every JDK ships with SunX509; skip the test if unavailable.
        Assume.assumeTrue(isAlgorithmSupported(customAlg));

        bean.setAlgorithm(customAlg);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(customAlg)));
    }

    @Test
    public void createKeyManagerFactory_usesCustomAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String customAlg = "SunX509";
        String provider = "SunJSSE";

        // Guard against environments where the provider or algorithm is missing.
        Assume.assumeTrue(isProviderAvailable(provider));
        Assume.assumeTrue(isAlgorithmSupported(customAlg, provider));

        bean.setAlgorithm(customAlg);
        bean.setProvider(provider);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(customAlg)));
        // The provider cannot be read directly from KeyManagerFactory, but the fact
        // that no exception was thrown proves that the requested provider was found.
    }

    @Test
    public void createKeyManagerFactory_usesDefaultAlgorithmWithExplicitProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String provider = "SunJSSE";
        Assume.assumeTrue(isProviderAvailable(provider));

        bean.setProvider(provider);
        // algorithm left as null -> default algorithm should be used
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(KeyManagerFactory.getDefaultAlgorithm())));
    }

    /* -------------------------------------------------------------
     *  Expert C – error handling (invalid algorithm / provider)
     * ------------------------------------------------------------- */

    @Test
    public void createKeyManagerFactory_throwsNoSuchAlgorithmException_forInvalidAlgorithm()
            throws NoSuchProviderException {
        bean.setAlgorithm("thisAlgorithmDoesNotExist");
        thrown.expect(NoSuchAlgorithmException.class);
        bean.createKeyManagerFactory();
    }

    @Test
    public void createKeyManagerFactory_throwsNoSuchProviderException_forInvalidProvider()
            throws NoSuchAlgorithmException {
        bean.setProvider("thisProviderDoesNotExist");
        thrown.expect(NoSuchProviderException.class);
        bean.createKeyManagerFactory();
    }

    @Test
    public void createKeyManagerFactory_throwsNoSuchAlgorithmException_whenAlgorithmInvalidEvenIfProviderValid()
            throws NoSuchProviderException {
        String provider = "SunJSSE";
        Assume.assumeTrue(isProviderAvailable(provider));

        bean.setProvider(provider);
        bean.setAlgorithm("nonExistingAlgo");
        thrown.expect(NoSuchAlgorithmException.class);
        bean.createKeyManagerFactory();
    }

    /* -------------------------------------------------------------
     *  Helper methods (pure JDK, no external library usage)
     * ------------------------------------------------------------- */

    /**
     * Checks whether the given algorithm is supported by the default provider
     * (or by the supplied provider if given).
     */
    private static boolean isAlgorithmSupported(String algorithm) {
        try {
            KeyManagerFactory.getInstance(algorithm);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isAlgorithmSupported(String algorithm, String provider) {
        try {
            KeyManagerFactory.getInstance(algorithm, provider);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks whether a JSSE provider with the supplied name is registered.
     */
    private static boolean isProviderAvailable(String providerName) {
        try {
            // Attempt to obtain a factory with the default algorithm and the given provider.
            // If the provider does not exist, a NoSuchProviderException is thrown.
            KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm(), providerName);
            return true;
        } catch (NoSuchProviderException e) {
            return false;
        } catch (NoSuchAlgorithmException e) {
            // Provider exists but does not support the default algorithm – still counts as present.
            return true;
        }
    }
}
