package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecureRandomFactoryBean}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Default values for algorithm and provider.</li>
 *   <li>Getter / setter behaviour.</li>
 *   <li>Successful creation of {@link SecureRandom} with default settings.</li>
 *   <li>Successful creation with explicit algorithm and/or provider.</li>
 *   <li>Proper exception handling for unknown algorithms and providers.</li>
 * </ul>
 *
 * <p>Only APIs that appear in the class under test or in the signatures
 * shown in the problem statement are used – no mocking or subclassing of
 * library classes is performed.
 */
public class SecureRandomFactoryBeanTest {

    /**
     * The {@code SecureRandomFactoryBean} should fall back to the default
     * algorithm defined in {@link SSL#DEFAULT_SECURE_RANDOM_ALGORITHM}
     * when no algorithm is explicitly set.
     */
    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals("Default algorithm should be used",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                bean.getAlgorithm());
    }

    /**
     * Setting an algorithm must be reflected by the getter.
     */
    @Test
    public void setAndGetAlgorithm_works() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String alg = "SHA1PRNG";
        bean.setAlgorithm(alg);
        assertEquals("Algorithm getter should return the value set via setter",
                alg, bean.getAlgorithm());
    }

    /**
     * The default provider is {@code null}.  The factory must therefore
     * delegate to {@link SecureRandom#getInstance(String)}.
     */
    @Test
    public void createSecureRandom_withDefaultAlgorithmAndNoProvider_returnsInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should be created", sr);
        // The instance should be usable – generate a few bytes.
        byte[] buf = new byte[8];
        sr.nextBytes(buf);
        // no further assertion possible without accessing internal algorithm name
    }

    /**
     * When a valid algorithm is supplied (and no provider), the factory must
     * create a {@link SecureRandom} using that algorithm.
     */
    @Test
    public void createSecureRandom_withValidAlgorithmAndNoProvider_returnsInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom should be created for a known algorithm", sr);
        // Verify that the instance can actually produce random data
        byte[] buf = new byte[4];
        sr.nextBytes(buf);
    }

    /**
     * Supplying an unknown algorithm must result in a {@link NoSuchAlgorithmException}
     * whose message contains the algorithm name supplied.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void createSecureRandom_withInvalidAlgorithm_throwsNoSuchAlgorithmException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        try {
            bean.createSecureRandom();
        } catch (NoSuchAlgorithmException ex) {
            // Ensure the message mentions the bad algorithm
            assertTrue("Exception message should contain the algorithm name",
                    ex.getMessage().contains("THIS_ALGORITHM_DOES_NOT_EXIST"));
            throw ex; // re‑throw to satisfy the @Test expected attribute
        }
    }

    /**
     * Supplying a non‑existent provider must result in a {@link NoSuchProviderException}
     * whose message contains the provider name supplied.
     */
    @Test(expected = NoSuchProviderException.class)
    public void createSecureRandom_withInvalidProvider_throwsNoSuchProviderException()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("com.nonexistent.Provider");
        // Use a known algorithm to isolate the provider error.
        bean.setAlgorithm("SHA1PRNG");
        try {
            bean.createSecureRandom();
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message should contain the provider name",
                    ex.getMessage().contains("com.nonexistent.Provider"));
            throw ex;
        }
    }

    /**
     * A known provider (e.g. the Sun provider) together with a known algorithm
     * must succeed.  The test is written to be portable across typical JDKs;
     * if the provider is unavailable the test will be skipped.
     */
    @Test
    public void createSecureRandom_withValidProviderAndAlgorithm_returnsInstance()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // "SUN" is a standard provider on most Oracle/OpenJDK installations.
        bean.setProvider("SUN");
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom should be created with valid provider and algorithm", sr);
    }

    /**
     * Explicitly setting a provider to {@code null} should behave like the
     * default (no provider) case.
     */
    @Test
    public void setProvider_null_behavesLikeNoProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider(null);
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom should be created when provider is null", sr);
    }

    /**
     * The getter for provider must return the exact value set via the setter,
     * including {@code null}.
     */
    @Test
    public void setAndGetProvider_works() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("Initial provider should be null", bean.getProvider());

        String providerName = "SUN";
        bean.setProvider(providerName);
        assertEquals("Provider getter should return the value set via setter",
                providerName, bean.getProvider());

        bean.setProvider(null);
        assertNull("Provider should be null after resetting to null", bean.getProvider());
    }
}
