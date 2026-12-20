package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Unit tests for {@link SecureRandomFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default values for algorithm and provider</li>
 *   <li>Getter/Setter behavior</li>
 *   <li>Successful creation of {@link SecureRandom} with default and explicit configuration</li>
 *   <li>Proper exception handling for unknown algorithms and providers</li>
 * </ul>
 */
public class SecureRandomFactoryBeanTest {

    /**
     * Verify that the default algorithm is returned when none is set.
     */
    @Test
    public void getAlgorithmReturnsDefaultWhenUnset() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    /**
     * Verify that an explicitly set algorithm is returned unchanged.
     */
    @Test
    public void setAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertThat(bean.getAlgorithm(), is(algo));
    }

    /**
     * Verify that provider is {@code null} when not set.
     */
    @Test
    public void getProviderReturnsNullWhenUnset() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull(bean.getProvider());
    }

    /**
     * Verify that an explicitly set provider is returned unchanged.
     */
    @Test
    public void setAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String providerName = "SUN";
        bean.setProvider(providerName);
        assertThat(bean.getProvider(), is(providerName));
    }

    /**
     * Create a {@link SecureRandom} using the bean's defaults (no algorithm or provider set).
     * The resulting instance must be non‑null and its algorithm must match the default.
     */
    @Test
    public void createSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();

        assertNotNull("SecureRandom instance should not be null", sr);
        assertThat(sr.getAlgorithm(), is(bean.getAlgorithm()));
        // provider is platform default; just check it is not null
        assertNotNull("Provider should be non‑null for default configuration", sr.getProvider());
    }

    /**
     * Create a {@link SecureRandom} with an explicit algorithm and a valid provider.
     */
    @Test
    public void createSecureRandomWithExplicitAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Choose a widely available algorithm
        String algorithm = "SHA1PRNG";
        bean.setAlgorithm(algorithm);

        // Pick the first installed provider (guaranteed to exist)
        Provider firstProvider = Security.getProviders()[0];
        String providerName = firstProvider.getName();
        bean.setProvider(providerName);

        SecureRandom sr = bean.createSecureRandom();

        assertNotNull(sr);
        assertThat(sr.getAlgorithm(), is(algorithm));
        assertThat(sr.getProvider().getName(), is(providerName));
    }

    /**
     * Verify that an unknown algorithm results in a {@link NoSuchAlgorithmException}
     * with a message that contains the supplied algorithm name.
     */
    @Test
    public void createSecureRandomFailsWithUnknownAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusAlgorithm = "NON_EXISTENT_ALGO_12345";
        bean.setAlgorithm(bogusAlgorithm);
        // No provider is set – the default provider will be used.

        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(), containsString(bogusAlgorithm));
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException: " + e);
        }
    }

    /**
     * Verify that an unknown provider results in a {@link NoSuchProviderException}
     * with a message that contains the supplied provider name.
     */
    @Test
    public void createSecureRandomFailsWithUnknownProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusProvider = "NON_EXISTENT_PROVIDER_12345";
        bean.setProvider(bogusProvider);
        // Use a valid algorithm (default or explicit)
        bean.setAlgorithm(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM);

        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(), containsString(bogusProvider));
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException: " + e);
        }
    }

    /**
     * Ensure that setting the provider to {@code null} resets it to {@code null}
     * and that subsequent creation uses the default provider.
     */
    @Test
    public void setProviderToNullResetsProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider(null);
        assertNull(bean.getProvider());

        // Creation should succeed using the default provider
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    /**
     * Ensure that setting the algorithm to {@code null} causes the bean to fall back
     * to the default algorithm defined in {@link SSL}.
     */
    @Test
    public void setAlgorithmToNullFallsBackToDefault() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(null);
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));

        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertThat(sr.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }
}
