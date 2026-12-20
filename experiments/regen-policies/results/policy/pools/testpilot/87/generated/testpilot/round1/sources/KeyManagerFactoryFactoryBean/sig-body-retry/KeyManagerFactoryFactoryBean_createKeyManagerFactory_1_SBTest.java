package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 * The test covers both branches of the implementation:
 *   1) when no provider is specified,
 *   2) when a provider name is supplied.
 *
 * The original test failed because the provider name {@code "SUN"} does not
 * implement the {@code SunX509} {@link KeyManagerFactory} algorithm. The
 * correct provider that ships with the JDK for this algorithm is
 * {@code "SunJSSE"}. The test now uses that provider name.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException {
        // --------------------------------------------------------------------
        // 1) No provider supplied – the factory should be created using only the algorithm.
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanNoProvider = Mockito.spy(new KeyManagerFactoryFactoryBean());

        // stub the algorithm to a known, universally‑available one
        Mockito.doReturn("SunX509").when(beanNoProvider).getAlgorithm();
        // stub the provider to null
        Mockito.doReturn(null).when(beanNoProvider).getProvider();

        KeyManagerFactory kmfNoProvider = beanNoProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is null", kmfNoProvider);
        assertThat(kmfNoProvider.getAlgorithm(), is("SunX509"));
        // When provider is null the provider of the returned instance is the default provider
        // (implementation dependent). We only assert that a provider is present.
        assertNotNull("Provider should be non‑null for the default case", kmfNoProvider.getProvider());

        // --------------------------------------------------------------------
        // 2) Provider supplied – the factory should be created using both algorithm and provider.
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanWithProvider = Mockito.spy(new KeyManagerFactoryFactoryBean());

        // same algorithm
        Mockito.doReturn("SunX509").when(beanWithProvider).getAlgorithm();
        // use the correct provider name that actually supports the algorithm
        Mockito.doReturn("SunJSSE").when(beanWithProvider).getProvider();

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is specified", kmfWithProvider);
        assertThat(kmfWithProvider.getAlgorithm(), is("SunX509"));
        // Verify that the provider of the created factory matches the stubbed name.
        assertThat(kmfWithProvider.getProvider().getName(), is("SunJSSE"));
    }
}
