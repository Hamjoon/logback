package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getKeyManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private KeyManagerFactoryFactoryBean mockKeyManagerFactory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void getKeyManagerFactory_returnsNewInstanceWhenFieldIsNull() {
        // Pre‑condition: the internal field is null (default state).
        // Act
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert
        assertNotNull(result, "Expected a non‑null KeyManagerFactoryFactoryBean instance");
        // The returned instance should be of the correct type.
        assertTrue(result instanceof KeyManagerFactoryFactoryBean, "Returned object should be a KeyManagerFactoryFactoryBean");
        // Since the field is null, each call creates a new instance; we verify that two calls are not the same object.
        KeyManagerFactoryFactoryBean secondCall = factoryBean.getKeyManagerFactory();
        assertNotSame(result, secondCall, "Each call should create a distinct instance when the field is null");
    }

    @Test
    void getKeyManagerFactory_returnsConfiguredInstanceWhenFieldIsSet() {
        // Arrange: inject a mock (or real) KeyManagerFactoryFactoryBean.
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        // Act
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert
        assertNotNull(result, "Expected a non‑null result");
        assertSame(mockKeyManagerFactory, result, "When a KeyManagerFactoryFactoryBean is configured, getKeyManagerFactory() should return the same instance");
    }

    @Test
    void getKeyManagerFactory_explicitNullSetting_returnsNewInstance() {
        // Explicitly set the field to null via the public setter.
        factoryBean.setKeyManagerFactory(null);
        // Act
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert
        assertNotNull(result, "Even after setting null, a new instance must be created");
        assertTrue(result instanceof KeyManagerFactoryFactoryBean, "Returned object should be a KeyManagerFactoryFactoryBean");
    }

    @Test
    void getKeyManagerFactory_multipleCallsReturnSameConfiguredInstance() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        assertSame(first, second, "Subsequent calls must return the exact same configured instance");
    }

    @Test
    void resetToNullAfterCustomInstance_returnsFreshInstance() {
        // Set a custom instance first.
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        // Reset to null.
        factoryBean.setKeyManagerFactory(null);
        // Act
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert
        assertNotNull(result, "A new instance must be created after resetting to null");
        assertNotSame(custom, result, "The new instance must be different from the previously set custom instance");
    }

    @Test
    void resetToNullAfterCustomInstance_twoConsecutiveCallsYieldDistinctInstances() {
        // Set a custom instance and then reset to null.
        factoryBean.setKeyManagerFactory(new KeyManagerFactoryFactoryBean());
        factoryBean.setKeyManagerFactory(null);
        // First call after reset.
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        // Second call after reset.
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        assertNotSame(first, second, "When the internal field is null, each call should produce a distinct instance");
    }

    @Test
    void replaceExistingFactory_withAnotherInstance_returnsNewlySetInstance() {
        // Initial custom factory A.
        KeyManagerFactoryFactoryBean factoryA = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(factoryA);
        // Replace with custom factory B.
        KeyManagerFactoryFactoryBean factoryB = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(factoryB);
        // Act
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert
        assertSame(factoryB, result, "After replacement, getKeyManagerFactory() must return the newly set instance (factoryB)");
    }

    @Test
    void replaceExistingFactory_multipleCallsReturnSameNewInstance() {
        // Set A then B.
        factoryBean.setKeyManagerFactory(new KeyManagerFactoryFactoryBean());
        KeyManagerFactoryFactoryBean factoryB = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(factoryB);
        // Multiple invocations.
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        assertSame(factoryB, first, "First call should return the newly set instance (factoryB)");
        assertSame(first, second, "Subsequent calls must continue to return the same newly set instance");
    }

    @Test
    void returnedObject_hasExactClassKeyManagerFactoryFactoryBean_whenDefault() {
        // Default state (no factory set).
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        assertEquals(KeyManagerFactoryFactoryBean.class, result.getClass(), "Returned object's runtime class must be exactly KeyManagerFactoryFactoryBean");
    }

    @Test
    void returnedObject_isExactSameInstanceThatWasSet() {
        // Use a real instance rather than a mock to verify identity.
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        assertSame(custom, result, "Method must return the exact instance supplied via setKeyManagerFactory");
    }
}
