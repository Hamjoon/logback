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
 *
 * The test covers both branches of the implementation:
 *   1) when no provider is configured (provider == null)
 *   2) when a specific provider is configured.
 *
 * The algorithm used is the standard "SunX509" which is guaranteed to be
 * present on any Oracle/OpenJDK distribution. The provider used for the
 * second branch is "SunJSSE", the default SSL provider shipped with the JDK.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // 1) No provider configured – the factory should be created using the
        //    default provider.
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanNoProvider = new KeyManagerFactoryFactoryBean();
        beanNoProvider.setAlgorithm("SunX509");   // standard algorithm
        beanNoProvider.setProvider(null);        // explicit null (default)

        KeyManagerFactory kmfDefault = beanNoProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is null", kmfDefault);
        // The algorithm of the returned instance must match the one we set.
        assertEquals("Algorithm must match the configured value", "SunX509", kmfDefault.getAlgorithm());
        // Provider must be non‑null (the JDK supplies a default provider).
        assertNotNull("Provider must be supplied by the JDK when none is configured", kmfDefault.getProvider());

        // --------------------------------------------------------------------
        // 2) Specific provider configured – the factory must be created with that
        //    provider.
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm("SunX509");
        beanWithProvider.setProvider("SunJSSE"); // known provider in the JDK

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when a provider is set", kmfWithProvider);
        assertEquals("Algorithm must match the configured value", "SunX509", kmfWithProvider.getAlgorithm());
        // Verify that the provider name matches the one we asked for.
        assertThat("Provider name should be the one configured",
                kmfWithProvider.getProvider().getName(), equalTo("SunJSSE"));
    }
}
