package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>default behaviour of {@code getAlgorithm()}</li>
 *   <li>setter / getter contract for both {@code algorithm} and {@code provider}</li>
 *   <li>successful creation of {@link KeyManagerFactory} with default configuration</li>
 *   <li>successful creation with an explicitly set algorithm</li>
 *   <li>successful creation with an explicitly set provider (derived from the runtime)</li>
 *   <li>error handling when an unknown algorithm or provider is supplied</li>
 * </ul>
 *
 * No mocking frameworks are used – real {@link KeyManagerFactory} instances are
 * created via the public JDK API, satisfying the requirement to construct real
 * objects instead of mocks.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * The default algorithm as reported by the JDK.  This value is used
     * throughout the tests to avoid hard‑coding provider‑specific names.
     */
    private static final String DEFAULT_ALGORITHM = KeyManagerFactory.getDefaultAlgorithm();

    /**
     * Helper that obtains a provider name that is guaranteed to exist on the
     * current JVM.  We create a temporary {@link KeyManagerFactory} using the
     * default algorithm and read its provider name.
     */
    private static String obtainExistingProviderName() throws NoSuchAlgorithmException {
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(DEFAULT_ALGORITHM);
        return kmf.getProvider().getName();
    }

    // -----------------------------------------------------------------------
    //  Tests for getAlgorithm() / setAlgorithm()
    // -----------------------------------------------------------------------

    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertThat(bean.getAlgorithm(), is(equalTo(DEFAULT_ALGORITHM)));
    }

    @Test
    public void setAlgorithm_thenGetAlgorithm_returnsSameValue() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("MyAlgorithm");
        assertThat(bean.getAlgorithm(), is("MyAlgorithm"));
    }

    // -----------------------------------------------------------------------
    //  Tests for getProvider() / setProvider()
    // -----------------------------------------------------------------------

    @Test
    public void getProvider_returnsNullWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void setProvider_thenGetProvider_returnsSameValue() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("MyProvider");
        assertThat(bean.getProvider(), is("MyProvider"));
    }

    // -----------------------------------------------------------------------
    //  Tests for createKeyManagerFactory()
    // -----------------------------------------------------------------------

    @Test
    public void createKeyManagerFactory_withDefaults_returnsNonNullInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        // The algorithm of the created factory must be the default one.
        assertThat(kmf.getAlgorithm(), is(equalTo(DEFAULT_ALGORITHM)));
        // Provider must be non‑null (the JDK always supplies a default provider).
        assertNotNull(kmf.getProvider());
    }

    @Test
    public void createKeyManagerFactory_withExplicitAlgorithm_returnsMatchingInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM); // use a known good algorithm

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(DEFAULT_ALGORITHM)));
    }

    @Test
    public void createKeyManagerFactory_withExplicitProvider_returnsMatchingInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String existingProvider = obtainExistingProviderName();

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(existingProvider);
        // algorithm left as default

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertThat(kmf.getProvider().getName(), is(equalTo(existingProvider)));
        // algorithm must still be the default
        assertThat(kmf.getAlgorithm(), is(equalTo(DEFAULT_ALGORITHM)));
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void createKeyManagerFactory_withUnknownAlgorithm_throwsNoSuchAlgorithmException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST_12345");
        bean.createKeyManagerFactory(); // should throw
    }

    @Test(expected = NoSuchProviderException.class)
    public void createKeyManagerFactory_withUnknownProvider_throwsNoSuchProviderException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST_12345");
        // algorithm left as default – the call should fail because the provider is unknown
        bean.createKeyManagerFactory();
    }

    // -----------------------------------------------------------------------
    //  Combined configuration tests
    // -----------------------------------------------------------------------

    @Test
    public void createKeyManagerFactory_withAlgorithmAndProvider_returnsCorrectlyConfiguredInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String providerName = obtainExistingProviderName();

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM);
        bean.setProvider(providerName);

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull(kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo(DEFAULT_ALGORITHM)));
        assertThat(kmf.getProvider().getName(), is(equalTo(providerName)));
    }
}
