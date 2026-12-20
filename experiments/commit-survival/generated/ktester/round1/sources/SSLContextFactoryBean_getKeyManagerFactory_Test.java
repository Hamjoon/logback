package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getKeyManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    /**
     * Simple mock implementation used only for testing.  It inherits all behaviour
     * from {@link KeyManagerFactoryFactoryBean} but does not override anything.
     */
    static class MockKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {
        // No additional logic required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void getKeyManagerFactory_returnsNewInstanceWhenNotSet() {
        // When the keyManagerFactory property has not been configured,
        // the method should create a fresh instance.
        KeyManagerFactoryFactoryBean kmfBean = factoryBean.getKeyManagerFactory();
        assertNotNull(kmfBean, "Factory should not return null");
        assertTrue(kmfBean instanceof KeyManagerFactoryFactoryBean, "Factory should return an instance of KeyManagerFactoryFactoryBean");
    }

    @Test
    void getKeyManagerFactory_returnsConfiguredInstance() {
        // Arrange – create a mock (or a simple concrete) bean and set it.
        MockKeyManagerFactoryFactoryBean mockKmf = new MockKeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(mockKmf);
        // Act – retrieve the bean.
        KeyManagerFactoryFactoryBean returned = factoryBean.getKeyManagerFactory();
        // Assert – the same instance that was set is returned.
        assertSame(mockKmf, returned, "When a KeyManagerFactoryFactoryBean is set, getKeyManagerFactory should return that exact instance");
    }

    @Test
    void getKeyManagerFactory_multipleCallsWithNullFieldReturnDistinctInstances() {
        // Call the getter twice without setting anything.
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        assertNotNull(first, "First call must not return null");
        assertNotNull(second, "Second call must not return null");
        assertNotSame(first, second, "Two consecutive calls with a null internal field should return different instances");
    }

    @Test
    void getKeyManagerFactory_multipleCallsAfterSettingCustomFactoryReturnSameInstance() {
        MockKeyManagerFactoryFactoryBean custom = new MockKeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        assertSame(custom, first, "First call should return the custom instance");
        assertSame(custom, second, "Second call should also return the same custom instance");
    }

    @Test
    void getKeyManagerFactory_returnsNewInstanceAfterExplicitNull() {
        // Set a custom instance first.
        MockKeyManagerFactoryFactoryBean custom = new MockKeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        // Now explicitly set the field to null.
        factoryBean.setKeyManagerFactory(null);
        // The next call must produce a fresh default instance.
        KeyManagerFactoryFactoryBean kmfBean = factoryBean.getKeyManagerFactory();
        assertNotNull(kmfBean, "Factory must not return null after explicit null");
        assertFalse(kmfBean == custom, "Returned instance must not be the previously set custom instance");
        assertTrue(kmfBean instanceof KeyManagerFactoryFactoryBean, "Returned object must be of the expected type");
    }

    @Test
    void getKeyManagerFactory_overwritesPreviousCustomFactory() {
        MockKeyManagerFactoryFactoryBean first = new MockKeyManagerFactoryFactoryBean();
        MockKeyManagerFactoryFactoryBean second = new MockKeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(first);
        factoryBean.setKeyManagerFactory(second);
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        assertSame(second, result, "After setting a second factory, getter must return the most recent instance");
    }

    @Test
    void getKeyManagerFactory_customThenNullThenDefaultReturnsFreshInstance() {
        MockKeyManagerFactoryFactoryBean custom = new MockKeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        // Explicitly reset to null.
        factoryBean.setKeyManagerFactory(null);
        // Retrieve a new instance.
        KeyManagerFactoryFactoryBean newInstance = factoryBean.getKeyManagerFactory();
        assertNotNull(newInstance, "New instance must not be null");
        assertFalse(newInstance == custom, "New instance must be different from the previously set custom instance");
        assertTrue(newInstance instanceof KeyManagerFactoryFactoryBean, "New instance must be of the expected type");
    }

    @ParameterizedTest
    @ValueSource(strings = { "default", "custom" })
    void getKeyManagerFactory_returnedInstanceIsOfExpectedType(String scenario) {
        if ("custom".equals(scenario)) {
            factoryBean.setKeyManagerFactory(new MockKeyManagerFactoryFactoryBean());
        } else {
            // Ensure the field is null for the default scenario.
            factoryBean.setKeyManagerFactory(null);
        }
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof KeyManagerFactoryFactoryBean, "Result must be an instance of KeyManagerFactoryFactoryBean for scenario: " + scenario);
    }
}
