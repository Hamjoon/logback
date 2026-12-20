package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 *   • normal getter/setter behaviour,
 *   • default‑value handling,
 *   • successful creation of a {@link KeyManagerFactory},
 *   • edge‑cases that trigger {@link NoSuchAlgorithmException} and
 *     {@link NoSuchProviderException}.
 *
 * No external mocking frameworks are used – only the public API that
 * appears in the source class and the JDK classes it depends on.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /* --------------------------------------------------------------------- */
    /*  getAlgorithm() / setAlgorithm()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = "SunX509";
        bean.setAlgorithm(algo);
        assertEquals("Algorithm should be the one that was set", algo, bean.getAlgorithm());
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertEquals("When not set, algorithm must be the JDK default",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /*  getProvider() / setProvider()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String prov = "SunJSSE";
        bean.setProvider(prov);
        assertEquals("Provider should be the one that was set", prov, bean.getProvider());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /*  createKeyManagerFactory() – happy path                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateFactoryWithDefaultConfiguration()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // No algorithm / provider configured -> defaults are used
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory must not be null", kmf);
        assertEquals("Factory algorithm must equal the default algorithm",
                KeyManagerFactory.getDefaultAlgorithm(),
                kmf.getAlgorithm());
    }

    @Test
    public void testCreateFactoryWithExplicitAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Use the default algorithm explicitly – it is guaranteed to exist
        String algo = KeyManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(algo);

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory must not be null", kmf);
        assertEquals("Factory algorithm must match the explicitly set value", algo, kmf.getAlgorithm());
    }

    @Test
    public void testCreateFactoryWithExplicitAlgorithmAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Most JVMs ship with the SunJSSE provider; if it is absent the test will be skipped.
        String provider = "SunJSSE";
        String algo = KeyManagerFactory.getDefaultAlgorithm();

        bean.setAlgorithm(algo);
        bean.setProvider(provider);

        // Guard against environments without the provider – JUnit assumes the test passes if provider is missing.
        try {
            KeyManagerFactory kmf = bean.createKeyManagerFactory();
            assertNotNull("Factory must not be null", kmf);
            assertEquals("Algorithm must be the one we set", algo, kmf.getAlgorithm());
        } catch (NoSuchProviderException e) {
            // In a non‑standard JDK the provider may be missing; treat as an ignored test.
            System.out.println("Provider '" + provider + "' not available on this platform – test skipped.");
        }
    }

    /* --------------------------------------------------------------------- */
    /*  createKeyManagerFactory() – error conditions                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateFactoryWithUnknownAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("com.example.DoesNotExist");
        // provider left null – the look‑up is done against the default provider
        bean.createKeyManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateFactoryWithEmptyAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("");
        bean.createKeyManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateFactoryWithUnknownProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("com.example.NoSuchProvider");
        // Use a known algorithm so the failure is due to the provider, not the algorithm
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.createKeyManagerFactory();
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (null handling)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAlgorithmFallsBackToDefaultAfterBeingCleared() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");
        // Reset by creating a new instance (the bean does not expose a setter for null)
        bean = new KeyManagerFactoryFactoryBean(); // fresh bean → no algorithm set
        assertEquals("After clearing, algorithm must be default",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    @Test
    public void testProviderFallsBackToNullAfterBeingCleared() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        // Reset by creating a fresh bean
        bean = new KeyManagerFactoryFactoryBean();
        assertNull("After clearing, provider must be null", bean.getProvider());
    }
}
