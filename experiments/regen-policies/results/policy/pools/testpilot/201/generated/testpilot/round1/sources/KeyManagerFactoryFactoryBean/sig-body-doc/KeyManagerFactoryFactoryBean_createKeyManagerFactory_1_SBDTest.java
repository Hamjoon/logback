package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use a standard algorithm that is guaranteed to exist on the JDK
        final String algorithm = "SunX509";

        // -----------------------------------------------------------------
        // 1) No provider specified – the default provider should be used
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanNoProvider = new KeyManagerFactoryFactoryBean();
        beanNoProvider.setAlgorithm(algorithm);
        beanNoProvider.setProvider(null); // explicit null to be clear

        KeyManagerFactory kmfDefault = beanNoProvider.createKeyManagerFactory();
        assertNotNull("KeyManagerFactory should not be null when no provider is set", kmfDefault);
        // The provider of the returned factory must be non‑null (the JDK default)
        assertNotNull("Provider of the default KeyManagerFactory must be non‑null", kmfDefault.getProvider());

        // -----------------------------------------------------------------
        // 2) Specific provider specified – the returned factory must use it
        // -----------------------------------------------------------------
        // Choose a provider that is present on the reference JDK. "SunJSSE" is the
        // standard provider for SSL/TLS related factories.
        final String provider = "SunJSSE";

        KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm(algorithm);
        beanWithProvider.setProvider(provider);

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();
        assertNotNull("KeyManagerFactory should not be null when a provider is set", kmfWithProvider);
        assertEquals("The provider name of the created KeyManagerFactory must match the one set on the bean",
                provider, kmfWithProvider.getProvider().getName());
    }
}
