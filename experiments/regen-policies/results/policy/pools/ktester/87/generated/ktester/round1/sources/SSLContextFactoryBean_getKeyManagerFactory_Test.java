package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SSLContextFactoryBean_getKeyManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void whenKeyManagerFactoryIsNull_shouldCreateNewInstanceEachCall() {
        // Act – first call
        KeyManagerFactoryFactoryBean first = factoryBean.getKeyManagerFactory();
        // Assert – a non‑null instance is returned
        assertNotNull(first, "The returned KeyManagerFactoryFactoryBean should not be null");
        // Act – second call (field is still null)
        KeyManagerFactoryFactoryBean second = factoryBean.getKeyManagerFactory();
        // Assert – a new instance is created each time, not the same object
        assertNotNull(second, "The second call should also return a non‑null instance");
        assertNotSame(first, second, "When no factory is set, each invocation should create a distinct instance");
    }

    @Test
    void whenKeyManagerFactoryIsSet_shouldReturnTheSameInstance() {
        // Arrange – create a concrete factory bean and set it
        KeyManagerFactoryFactoryBean customFactory = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(customFactory);
        // Act – retrieve via the getter
        KeyManagerFactoryFactoryBean result = factoryBean.getKeyManagerFactory();
        // Assert – the exact instance we set is returned
        assertNotNull(result, "The getter should return the instance that was set");
        assertSame(customFactory, result, "When a KeyManagerFactoryFactoryBean is set, the getter must return that same instance");
    }

    /**
     * If {@code setKeyManagerFactory(null)} is invoked, the internal field
     * becomes {@code null} again. Subsequent calls to the getter should behave
     * like the default case and return newly created instances.
     */
    @Test
    void whenKeyManagerFactoryIsSetToNull_thenSubsequentCallsCreateNewInstances() {
        // Arrange – first set a custom instance, then reset to null
        KeyManagerFactoryFactoryBean customFactory = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(customFactory);
        // Reset to null
        factoryBean.setKeyManagerFactory(null);
        // Act – first call after resetting
        KeyManagerFactoryFactoryBean firstAfterReset = factoryBean.getKeyManagerFactory();
        // Assert – a new, non‑null instance is returned
        assertNotNull(firstAfterReset, "After resetting to null, the getter should create a new instance");
        // Act – second call after resetting (field remains null)
        KeyManagerFactoryFactoryBean secondAfterReset = factoryBean.getKeyManagerFactory();
        // Assert – each call after the reset yields a distinct instance
        assertNotNull(secondAfterReset, "Subsequent calls should continue to return non‑null instances");
        assertNotSame(firstAfterReset, secondAfterReset, "Each invocation after resetting to null should produce a distinct instance");
    }
}
