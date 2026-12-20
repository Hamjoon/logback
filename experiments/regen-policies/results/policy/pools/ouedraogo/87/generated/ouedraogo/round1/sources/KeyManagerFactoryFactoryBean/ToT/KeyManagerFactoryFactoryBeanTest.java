package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Default values of {@code algorithm} and {@code provider}</li>
 *   <li>Setter / getter behaviour</li>
 *   <li>Successful creation of {@link KeyManagerFactory} with default and
 *       custom configuration</li>
 *   <li>Proper exception handling for unknown algorithms and providers</li>
 * </ul>
 *
 * <p>Only the public API of {@link KeyManagerFactoryFactoryBean} and the
 * classes that appear in its source or declared imports are used – no mocking,
 * no subclassing and no external libraries beyond JUnit and Hamcrest.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Helper that returns a provider name guaranteed to exist on the platform.
     * It creates a {@link KeyManagerFactory} with the default algorithm and
     * extracts the provider name from that instance.
     */
    private static String getExistingProviderName() throws NoSuchAlgorithmException {
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        return kmf.getProvider().getName(); // java.security.Provider is part of the JDK
    }

    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to KeyManagerFactory.getDefaultAlgorithm()", expected,
                bean.getAlgorithm());
    }

    @Test
    public void setAndGetAlgorithm_workAsExpected() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");
        assertEquals("Getter should return the value set via setter", "SunX509", bean.getAlgorithm());
    }

    @Test
    public void setAlgorithm_nullFallsBackToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(null); // explicit null
        assertEquals("Null algorithm should be treated as 'not set' and return default",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    @Test
    public void getProvider_returnsNullWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null when not configured", bean.getProvider());
    }

    @Test
    public void setAndGetProvider_workAsExpected() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("MyProvider");
        assertEquals("Getter should return the value set via setter", "MyProvider", bean.getProvider());
    }

    @Test
    public void setProvider_nullResultsInNull() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Explicit null provider should be stored as null", bean.getProvider());
    }

    @Test
    public void createKeyManagerFactory_usesDefaultAlgorithmWhenNoneSet()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created", kmf);
        assertEquals("Factory algorithm must be the default one",
                KeyManagerFactory.getDefaultAlgorithm(),
                kmf.getAlgorithm());
        // provider is whatever the default provider is – we only assert it is non‑null
        assertNotNull("Provider of the created factory should not be null", kmf.getProvider());
    }

    @Test
    public void createKeyManagerFactory_respectsCustomAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String algorithm = KeyManagerFactory.getDefaultAlgorithm(); // known to exist
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(algorithm);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals("Factory should honour the algorithm set via setter", algorithm, kmf.getAlgorithm());
    }

    @Test
    public void createKeyManagerFactory_respectsProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        String provider = getExistingProviderName(); // guaranteed existing provider
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(algorithm);
        bean.setProvider(provider);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals("Algorithm must match the one supplied", algorithm, kmf.getAlgorithm());
        assertEquals("Provider must match the one supplied", provider, kmf.getProvider().getName());
    }

    @Test
    public void createKeyManagerFactory_throwsNoSuchAlgorithmException_forUnknownAlgorithm()
            throws NoSuchProviderException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException because the algorithm is unknown");
        } catch (NoSuchAlgorithmException e) {
            // expected – verify that the message contains the bogus algorithm name
            assertThat(e.getMessage(), containsString("THIS_ALGORITHM_DOES_NOT_EXIST"));
        }
    }

    @Test
    public void createKeyManagerFactory_throwsNoSuchProviderException_forUnknownProvider()
            throws NoSuchAlgorithmException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a known algorithm so that the failure is solely due to the provider
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException because the provider is unknown");
        } catch (NoSuchProviderException e) {
            // expected – verify that the message contains the bogus provider name
            assertThat(e.getMessage(), containsString("THIS_PROVIDER_DOES_NOT_EXIST"));
        }
    }
}
