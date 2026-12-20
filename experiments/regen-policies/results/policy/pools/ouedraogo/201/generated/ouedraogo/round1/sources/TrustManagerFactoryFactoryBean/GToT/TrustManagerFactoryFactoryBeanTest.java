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
 *   <li>Basic functionality of each public method.</li>
 *   <li>Correct handling of default values (algorithm defaults to {@code TrustManagerFactory.getDefaultAlgorithm()}).</li>
 *   <li>Successful creation of a {@link TrustManagerFactory} when valid algorithm/provider are supplied.</li>
 *   <li>Edge‑case and exception scenarios:
 *       <ul>
 *         <li>Unknown algorithm → {@link NoSuchAlgorithmException}</li>
 *         <li>Unknown provider → {@link NoSuchProviderException}</li>
 *         <li>Null or empty values for algorithm/provider.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No mocking or subclassing of library classes is performed – real objects are created
 * via the public API only, as required.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper that returns a provider name that is guaranteed to exist on a
     * standard Oracle/HotSpot JDK.  If the current runtime does not contain this
     * provider the test will be skipped (assumption failure) rather than fail.
     */
    private static String existingProvider() {
        // Most JDKs ship with "SunJSSE".  If it is not present, fall back to the
        // first provider that implements TrustManagerFactory.
        for (java.security.Provider p : java.security.Security.getProviders()) {
            if (p.getService("TrustManagerFactory", TrustManagerFactory.getDefaultAlgorithm()) != null) {
                return p.getName();
            }
        }
        return null; // no suitable provider found – tests that need it will be ignored
    }

    // -----------------------------------------------------------------------
    // 1. getAlgorithm() and setAlgorithm(String)
    // -----------------------------------------------------------------------

    @Test
    public void testGetAlgorithm_DefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals(expected, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithm_NullResetsToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");          // set a custom value first
        bean.setAlgorithm(null);            // now reset to null
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactory_WithValidAlgorithmOnly() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use the default algorithm – it is guaranteed to be supported.
        // No provider is set, so the default provider will be used.
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactory_WithValidAlgorithmAndProvider() throws Exception {
        String provider = existingProvider();
        assumeTrue("A suitable JSSE provider is not available on this platform", provider != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.setProvider(provider);

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
        // Provider name is not directly exposed by TrustManagerFactory, but we can
        // verify that no exception was thrown and the instance is usable.
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactory_WithInvalidAlgorithm_ThrowsNoSuchAlgorithmException() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        // No provider set – the default provider will be queried and should fail.
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactory_WithInvalidProvider_ThrowsNoSuchProviderException() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");
        // Algorithm defaults to the platform default which is valid.
        bean.createTrustManagerFactory();
    }

    // -----------------------------------------------------------------------
    // 2. getProvider() and setProvider(String)
    // -----------------------------------------------------------------------

    @Test
    public void testGetProvider_DefaultIsNull() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testSetProvider_NullResetsToNull() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }

    // -----------------------------------------------------------------------
    // 3. createTrustManagerFactory() – mixed edge cases
    // -----------------------------------------------------------------------

    @Test
    public void testCreateTrustManagerFactory_AlgorithmNull_ProviderValid() throws Exception {
        String provider = existingProvider();
        assumeTrue("A suitable JSSE provider is not available on this platform", provider != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(provider);
        // algorithm left as null -> default algorithm is used.
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactory_AlgorithmEmptyString_ThrowsNoSuchAlgorithmException() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(""); // empty string is not a valid algorithm name
        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchAlgorithmException due to empty algorithm name");
        } catch (NoSuchAlgorithmException e) {
            // expected
            assertThat(e.getMessage(), containsString("algorithm"));
        }
    }

    @Test
    public void testCreateTrustManagerFactory_ProviderEmptyString_ThrowsNoSuchProviderException() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(""); // empty string is not a valid provider name
        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchProviderException due to empty provider name");
        } catch (NoSuchProviderException e) {
            // expected
            assertThat(e.getMessage(), containsString("provider"));
        }
    }

    // -----------------------------------------------------------------------
    // Utility – JUnit assumption handling (requires JUnit 4.12+)
    // -----------------------------------------------------------------------

    private static void assumeTrue(String message, boolean condition) {
        org.junit.Assume.assumeTrue(message, condition);
    }
}
