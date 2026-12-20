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
 *
 * The tests cover:
 * <ul>
 *   <li>Default values of {@code algorithm} and {@code provider}</li>
 *   <li>Getter / setter behaviour</li>
 *   <li>Successful creation of {@link TrustManagerFactory} using various
 *       combinations of algorithm and provider</li>
 *   <li>Correct propagation of {@link NoSuchAlgorithmException} and
 *       {@link NoSuchProviderException}</li>
 * </ul>
 *
 * No mocking frameworks are used – real {@link TrustManagerFactory}
 * instances are created via the standard JDK factories.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * When no algorithm is configured the bean must return the
     * JDK default algorithm.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertThat(bean.getAlgorithm(), is(expected));
    }

    /**
     * Setting an explicit algorithm must be reflected by the getter.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertThat(bean.getAlgorithm(), is("PKIX"));
    }

    /**
     * The default provider is {@code null}.
     */
    @Test
    public void testGetProviderReturnsNullWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull(bean.getProvider());
    }

    /**
     * Setting a provider must be reflected by the getter.
     */
    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        assertThat(bean.getProvider(), is("SunJSSE"));
    }

    /**
     * Creating a {@link TrustManagerFactory} with default settings (no
     * algorithm, no provider) must succeed and the resulting instance
     * must use the default algorithm.
     */
    @Test
    public void testCreateTrustManagerFactoryWithDefaults() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is(TrustManagerFactory.getDefaultAlgorithm()));
    }

    /**
     * Creating a {@link TrustManagerFactory} with an explicit algorithm
     * but no provider must succeed.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmOnly() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX"); // PKIX is universally supported
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is("PKIX"));
    }

    /**
     * Creating a {@link TrustManagerFactory} with both algorithm and provider
     * explicitly set must succeed when they are valid.
     *
     * The standard SunJSSE provider is guaranteed to be present on Oracle/HotSpot
     * and OpenJDK runtimes.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmAndProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        bean.setProvider("SunJSSE");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is("PKIX"));
    }

    /**
     * If the provider is set but the algorithm is left unset, the bean must
     * use the default algorithm together with the supplied provider.
     */
    @Test
    public void testCreateTrustManagerFactoryWithProviderOnly() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertThat(tmf.getAlgorithm(), is(TrustManagerFactory.getDefaultAlgorithm()));
    }

    /**
     * Supplying an unknown algorithm must result in a {@link NoSuchAlgorithmException}.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryInvalidAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw
    }

    /**
     * Supplying an unknown provider must result in a {@link NoSuchProviderException}.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryInvalidProviderThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a valid algorithm so that the failure is due to the provider only
        bean.setAlgorithm("PKIX");
        bean.createTrustManagerFactory(); // should throw
    }
}
