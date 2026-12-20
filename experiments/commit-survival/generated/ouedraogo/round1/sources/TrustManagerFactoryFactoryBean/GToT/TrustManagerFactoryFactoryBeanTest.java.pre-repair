package ch.qos.logback.core.net.ssl;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Comprehensive JUnit‑4 test suite for {@link TrustManagerFactoryFactoryBean}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal usage of getters / setters.</li>
 *   <li>Default‑value handling for algorithm and provider.</li>
 *   <li>Successful creation of a {@link TrustManagerFactory} with default
 *       configuration.</li>
 *   <li>Successful creation with explicit, valid algorithm and provider.</li>
 *   <li>Exception scenarios – unknown algorithm and unknown provider.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; real JDK classes are instantiated
 * as required by the specification.</p>
 */
public class TrustManagerFactoryFactoryBeanTest {

    // -----------------------------------------------------------------------
    // Helper constants
    // -----------------------------------------------------------------------
    /** An algorithm that is guaranteed to exist on any standard JDK. */
    private static final String VALID_ALGORITHM = TrustManagerFactory.getDefaultAlgorithm();

    /** A provider that is present on the Oracle/OpenJDK runtime. */
    private static final String VALID_PROVIDER = "SunJSSE";

    // -----------------------------------------------------------------------
    // 1. Getter / Setter tests
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultAlgorithmWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertThat("Algorithm should default to TrustManagerFactory.getDefaultAlgorithm()",
                bean.getAlgorithm(), is(equalTo(VALID_ALGORITHM)));
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String customAlg = "PKIX"; // same as default but explicit
        bean.setAlgorithm(customAlg);
        assertThat(bean.getAlgorithm(), is(equalTo(customAlg)));
    }

    @Test
    public void testDefaultProviderWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null when not configured", bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(VALID_PROVIDER);
        assertThat(bean.getProvider(), is(equalTo(VALID_PROVIDER)));
    }

    // -----------------------------------------------------------------------
    // 2. Successful creation of TrustManagerFactory
    // -----------------------------------------------------------------------

    @Test
    public void testCreateTrustManagerFactoryWithDefaults()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // No algorithm / provider set – defaults are used
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertThat(tmf.getAlgorithm(), is(equalTo(VALID_ALGORITHM)));
        // Provider is platform default – we cannot assert its name, only that it exists
        assertNotNull("Provider of the created factory must be non‑null", tmf.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryWithExplicitValidAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(VALID_ALGORITHM);
        bean.setProvider(VALID_PROVIDER);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertThat(tmf.getAlgorithm(), is(equalTo(VALID_ALGORITHM)));
        assertThat(tmf.getProvider().getName(), is(equalTo(VALID_PROVIDER)));
    }

    // -----------------------------------------------------------------------
    // 3. Exception / Edge‑case handling
    // -----------------------------------------------------------------------

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("NonExistentAlgorithm-XYZ");
        // No provider set – default provider will be consulted and must reject the bogus name
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithUnknownProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(VALID_ALGORITHM);
        bean.setProvider("NonExistentProvider-ABC");
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("NonExistentAlgorithm-XYZ");
        bean.setProvider("NonExistentProvider-ABC");
        bean.createTrustManagerFactory();
    }

    @Test
    public void testSetAlgorithmToNullResetsToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("SomeAlg");
        // Reset to null
        bean.setAlgorithm(null);
        assertThat(bean.getAlgorithm(), is(equalTo(VALID_ALGORITHM)));
    }

    @Test
    public void testSetProviderToNullResetsToNull() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(VALID_PROVIDER);
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }
}
