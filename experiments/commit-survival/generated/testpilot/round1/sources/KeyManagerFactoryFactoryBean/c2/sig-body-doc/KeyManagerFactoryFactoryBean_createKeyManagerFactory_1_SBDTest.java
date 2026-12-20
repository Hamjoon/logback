package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.net.ssl.KeyManagerFactory;
import java.security.Provider;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // Scenario 1 – no provider specified (default provider)
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanWithoutProvider = new KeyManagerFactoryFactoryBean();
        // Use a standard algorithm that is guaranteed to exist on the JDK.
        beanWithoutProvider.setAlgorithm("SunX509");
        // provider is left null (default)

        KeyManagerFactory kmfDefault = beanWithoutProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is not set", kmfDefault);
        assertEquals("Algorithm should be the one we set", "SunX509", kmfDefault.getAlgorithm());
        // When provider is null the underlying JDK returns the default provider;
        // we only assert that a provider is present.
        Provider defaultProvider = kmfDefault.getProvider();
        assertNotNull("Default provider should be non‑null", defaultProvider);

        // --------------------------------------------------------------------
        // Scenario 2 – explicit provider specified
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm("SunX509");
        // "SunJSSE" is a standard provider that ships with the Oracle/OpenJDK JDK.
        beanWithProvider.setProvider("SunJSSE");

        KeyManagerFactory kmfWithProvider = beanWithProvider.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null when provider is set", kmfWithProvider);
        assertEquals("Algorithm should be the one we set", "SunX509", kmfWithProvider.getAlgorithm());

        Provider explicitProvider = kmfWithProvider.getProvider();
        assertNotNull("Explicit provider should be non‑null", explicitProvider);
        assertEquals("Provider name should match the one we set", "SunJSSE", explicitProvider.getName());
    }
}
