package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use a standard algorithm that is guaranteed to exist on the JDK.
        final String algorithm = "SunX509";

        // -----------------------------------------------------------------
        // 1) Provider is NOT set (null). The factory should be created using
        //    the default provider.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanNoProvider = new KeyManagerFactoryFactoryBean();
        beanNoProvider.setAlgorithm(algorithm);
        beanNoProvider.setProvider(null); // explicit, though default is null

        KeyManagerFactory kmfNoProvider = beanNoProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is null", kmfNoProvider);
        assertEquals("Algorithm should match the one set on the bean", algorithm, kmfNoProvider.getAlgorithm());
        // When provider is null the underlying JDK chooses the default provider.
        // We only assert that a provider is present (non‑null) and that its name
        // is not the custom one we will set later.
        Provider defaultProvider = kmfNoProvider.getProvider();
        assertNotNull("Default provider should be non‑null", defaultProvider);
        // The default provider name is implementation‑dependent; just ensure it
        // is not the custom provider we will use in the next part.
        assertThat(defaultProvider.getName(), org.hamcrest.Matchers.not(org.hamcrest.Matchers.equalTo("SunJSSE")));

        // -----------------------------------------------------------------
        // 2) Provider is set to a known provider (e.g., "SunJSSE").
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm(algorithm);
        beanWithProvider.setProvider("SunJSSE");

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is set", kmfWithProvider);
        assertEquals("Algorithm should match the one set on the bean", algorithm, kmfWithProvider.getAlgorithm());

        Provider explicitProvider = kmfWithProvider.getProvider();
        assertNotNull("Explicit provider should be non‑null", explicitProvider);
        assertEquals("Provider name should match the one set on the bean", "SunJSSE", explicitProvider.getName());
    }
}
