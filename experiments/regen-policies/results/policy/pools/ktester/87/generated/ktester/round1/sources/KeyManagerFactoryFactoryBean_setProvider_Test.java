package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_setProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    /**
     * Verify that a valid provider name (the provider of the default {@link KeyManagerFactory})
     * can be set and that the factory bean creates a {@link KeyManagerFactory} instance
     * using that provider.
     */
    @Test
    void testSetProviderWithValidName() throws NoSuchAlgorithmException, NoSuchProviderException {
        // GIVEN: the default algorithm and its provider name
        String defaultAlgorithm = KeyManagerFactory.getDefaultAlgorithm();
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(defaultAlgorithm);
        String providerName = defaultFactory.getProvider().getName();
        // WHEN: the provider is set on the bean
        factoryBean.setProvider(providerName);
        // THEN: a KeyManagerFactory can be created and its provider matches the one we set
        KeyManagerFactory createdFactory = factoryBean.createKeyManagerFactory();
        assertNotNull(createdFactory, "Factory should not be null");
        assertEquals(providerName, createdFactory.getProvider().getName(), "Factory provider should match the name supplied via setProvider");
    }

    /**
     * Verify that an unknown provider name results in a {@link NoSuchProviderException}
     * when attempting to create the {@link KeyManagerFactory}.
     */
    @Test
    void testSetProviderWithInvalidNameThrows() {
        // GIVEN: an obviously invalid provider name
        String invalidProvider = "non.existent.provider";
        // WHEN: the provider is set on the bean
        factoryBean.setProvider(invalidProvider);
        // THEN: creating the factory should fail with NoSuchProviderException
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), "Expected NoSuchProviderException for an unknown provider");
    }
}
