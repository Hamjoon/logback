package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBDTest {

    /**
     * Verifies that {@code createKeyManagerFactory()} returns a {@link KeyManagerFactory}
     * with the expected algorithm and provider, both when the provider is {@code null}
     * and when a concrete provider name is supplied.
     */
    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --- scenario 1: provider is null (default provider) -----------------
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // use a well‑known algorithm that is guaranteed to exist on the JDK
        bean.setAlgorithm("SunX509");
        bean.setProvider(null); // explicit, though default is already null

        KeyManagerFactory kmfDefault = bean.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is null", kmfDefault);
        // algorithm must match the one we set
        assertEquals("Algorithm should be the one configured on the bean", "SunX509", kmfDefault.getAlgorithm());
        // provider should be the default provider for the algorithm; we only assert that it is non‑null
        assertNotNull("Provider should be resolved to a non‑null value when none is supplied", kmfDefault.getProvider());

        // --- scenario 2: a specific provider is supplied --------------------
        // Choose a provider that is known to be present on the reference JDK.
        // "SunJSSE" is the standard JSSE provider on Oracle/OpenJDK.
        bean.setProvider("SunJSSE");

        KeyManagerFactory kmfWithProvider = bean.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when a provider is supplied", kmfWithProvider);
        assertEquals("Algorithm should still be the one configured on the bean", "SunX509", kmfWithProvider.getAlgorithm());
        // The provider name returned by the factory must match the one we set.
        assertThat("Provider name should match the configured provider",
                kmfWithProvider.getProvider().getName(), equalTo("SunJSSE"));
    }
}
