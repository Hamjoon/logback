package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 * The test verifies both code paths:
 * <ul>
 *   <li>when no provider is configured (provider == null)</li>
 *   <li>when a provider name is supplied</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use a standard algorithm that is guaranteed to be present on any JDK.
        final String algorithm = "SunX509";

        // -----------------------------------------------------------------
        // 1) Provider is null – the factory should be obtained via
        //    KeyManagerFactory.getInstance(algorithm)
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanNoProvider = new KeyManagerFactoryFactoryBean();
        beanNoProvider.setAlgorithm(algorithm);
        beanNoProvider.setProvider(null); // explicit null for clarity

        KeyManagerFactory kmfNoProvider = beanNoProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory must not be null when provider is null", kmfNoProvider);
        assertEquals("Algorithm must match the one set on the bean", algorithm, kmfNoProvider.getAlgorithm());
        // Provider is implementation‑specific; we only assert that it is non‑null.
        assertNotNull("Provider should be resolved by the JDK when none is supplied", kmfNoProvider.getProvider());

        // -----------------------------------------------------------------
        // 2) Provider is set – the factory should be obtained via
        //    KeyManagerFactory.getInstance(algorithm, provider)
        // -----------------------------------------------------------------
        // Choose a provider that is present on the reference JDK.
        // "SunJSSE" is the default SSL provider on Oracle/OpenJDK.
        final String providerName = "SunJSSE";

        KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm(algorithm);
        beanWithProvider.setProvider(providerName);

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory must not be null when provider is set", kmfWithProvider);
        assertEquals("Algorithm must match the one set on the bean", algorithm, kmfWithProvider.getAlgorithm());
        assertEquals("Provider name must match the one set on the bean", providerName,
                kmfWithProvider.getProvider().getName());
    }
}
