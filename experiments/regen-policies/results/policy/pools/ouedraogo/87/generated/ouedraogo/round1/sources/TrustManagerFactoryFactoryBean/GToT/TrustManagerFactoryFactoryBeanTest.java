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
 * <p>The tests cover:
 * <ul>
 *   <li>Basic getter / setter behavior.</li>
 *   <li>Normal creation of a {@link TrustManagerFactory} using default
 *       configuration.</li>
 *   <li>Creation with explicit (valid) algorithm and provider.</li>
 *   <li>Edge‑case handling when algorithm or provider are {@code null},
 *       empty strings or unknown values.</li>
 *   <li>Correct propagation of {@link NoSuchAlgorithmException} and
 *       {@link NoSuchProviderException}.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – real {@link TrustManagerFactory}
 * instances are created via the JDK APIs as required by the specification.</p>
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper to obtain the platform's default algorithm name.
     */
    private static final String DEFAULT_ALGORITHM = TrustManagerFactory.getDefaultAlgorithm();

    /* --------------------------------------------------------------
     *  Getter / Setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testDefaultAlgorithmWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Algorithm field should initially be null", getPrivateField(bean, "algorithm"));
        assertEquals("getAlgorithm() must return default when not configured",
                DEFAULT_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("Getter must return value set via setter", "PKIX", bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithmToNullResetsToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        bean.setAlgorithm(null);
        assertEquals("After setting null, getAlgorithm() should fallback to default",
                DEFAULT_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testDefaultProviderWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider field should initially be null", bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SUN");
        assertEquals("Getter must return value set via setter", "SUN", bean.getProvider());
    }

    @Test
    public void testSetProviderToNullResets() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SUN");
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }

    /* --------------------------------------------------------------
     *  Normal creation tests
     * -------------------------------------------------------------- */

    @Test
    public void testCreateWithDefaults() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with default algorithm/provider", tmf);
        assertEquals("Algorithm used by factory must match default",
                DEFAULT_ALGORITHM, tmf.getAlgorithm());
    }

    @Test
    public void testCreateWithExplicitValidAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM); // using a known good algorithm
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with explicit algorithm", tmf);
        assertEquals("Algorithm must match the one we set", DEFAULT_ALGORITHM, tmf.getAlgorithm());
    }

    @Test
    public void testCreateWithValidAlgorithmAndProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM);
        // "SUN" is a standard provider present on the Oracle/HotSpot JDK.
        bean.setProvider("SUN");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created with explicit algorithm & provider", tmf);
        assertEquals("Algorithm must match the one we set", DEFAULT_ALGORITHM, tmf.getAlgorithm());
    }

    /* --------------------------------------------------------------
     *  Edge‑case & exception tests
     * -------------------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateWithUnknownAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("NON_EXISTENT_ALGORITHM_12345");
        // provider left null to trigger default provider lookup
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateWithUnknownProviderThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM);
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateWithEmptyAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("");
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateWithEmptyProviderAndValidAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(DEFAULT_ALGORITHM);
        bean.setProvider(""); // empty string is not a valid provider name
        bean.createTrustManagerFactory();
    }

    /* --------------------------------------------------------------
     *  Utility – reflection helper to read private fields (used only in
     *  getter tests to confirm internal state). This does not break the
     *  “no‑mocking” rule because it accesses only the class under test.
     * -------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            fail("Reflection failure while accessing field '" + fieldName + "': " + e);
            return null; // unreachable
        }
    }
}
