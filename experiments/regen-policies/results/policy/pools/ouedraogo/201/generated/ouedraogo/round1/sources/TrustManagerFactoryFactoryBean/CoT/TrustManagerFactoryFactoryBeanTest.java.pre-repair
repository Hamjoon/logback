package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Test cases for {@link TrustManagerFactoryFactoryBean}.
 *
 * Public methods extracted from {@code TrustManagerFactoryFactoryBean}:
 *
 * <ul>
 *   <li>public TrustManagerFactory createTrustManagerFactory() throws NoSuchProviderException, NoSuchAlgorithmException</li>
 *   <li>public String getAlgorithm()</li>
 *   <li>public void setAlgorithm(String algorithm)</li>
 *   <li>public String getProvider()</li>
 *   <li>public void setProvider(String provider)</li>
 * </ul>
 *
 * The tests below cover normal behaviour, edge cases and exception handling.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /* -------------------------------------------------
     * Basic getter / setter tests
     * ------------------------------------------------- */

    @Test
    public void testDefaultAlgorithmIsReturnedWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String defaultAlgo = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned when none is set", defaultAlgo, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());
    }

    @Test
    public void testDefaultProviderIsNullWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    /* -------------------------------------------------
     * Tests for createTrustManagerFactory()
     * ------------------------------------------------- */

    @Test
    public void testCreateFactory_WithDefaultAlgorithmAndNoProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with default algorithm", tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    @Test
    public void testCreateFactory_WithCustomAlgorithmAndNoProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX"); // PKIX is the standard algorithm and must be present
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with custom algorithm", tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
    }

    @Test
    public void testCreateFactory_WithValidProviderAndDefaultAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        // Most JDKs ship with the SunJSSE provider; use it if present.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with valid provider", tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    @Test
    public void testCreateFactory_WithValidProviderAndCustomAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        bean.setAlgorithm("PKIX");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with valid provider and algorithm", tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
    }

    /* -------------------------------------------------
     * Edge‑case / exception tests
     * ------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateFactory_WithInvalidAlgorithmThrowsException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw NoSuchAlgorithmException
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateFactory_WithInvalidProviderThrowsException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("NON_EXISTENT_PROVIDER");
        // Use a known good algorithm so that the failure is due to provider only
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.createTrustManagerFactory(); // should throw NoSuchProviderException
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateFactory_WithEmptyAlgorithmStringThrowsException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("");
        bean.createTrustManagerFactory(); // empty string is not a valid algorithm name
    }

    @Test
    public void testCreateFactory_WithNullProviderAndExplicitAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        bean.setProvider(null); // explicit null should behave like no provider
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
    }

    @Test
    public void testCreateFactory_WithNullAlgorithmUsesDefault()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(null); // explicit null
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    @Test
    public void testProviderAndAlgorithmBothNullCreatesDefaultFactory()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        bean.setProvider(null);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }
}
