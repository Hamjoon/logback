package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    /**
     * When no {@link SecureRandomFactoryBean} has been supplied, {@code getSecureRandom()}
     * must create and return a new instance.
     */
    @Test
    void getSecureRandom_returnsNewInstanceWhenNotConfigured() {
        // Act
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // Assert
        assertNotNull(result, "The returned SecureRandomFactoryBean should not be null");
        assertTrue(result instanceof SecureRandomFactoryBean, "The returned object should be an instance of SecureRandomFactoryBean");
    }

    /**
     * When a {@link SecureRandomFactoryBean} is set via the public setter,
     * {@code getSecureRandom()} must return the same instance.
     */
    @Test
    void getSecureRandom_returnsConfiguredInstance() {
        // Arrange
        SecureRandomFactoryBean configured = mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(configured);
        // Act
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // Assert
        assertSame(configured, result, "getSecureRandom() should return the instance that was set via setSecureRandom()");
    }

    /**
     * Repeated calls to {@code getSecureRandom()} should consistently return the
     * same instance when it has been configured.
     */
    @Test
    void getSecureRandom_multipleCallsReturnSameConfiguredInstance() {
        // Arrange
        SecureRandomFactoryBean configured = mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(configured);
        // Act
        SecureRandomFactoryBean firstCall = factoryBean.getSecureRandom();
        SecureRandomFactoryBean secondCall = factoryBean.getSecureRandom();
        // Assert
        assertSame(configured, firstCall, "First call should return the configured instance");
        assertSame(configured, secondCall, "Second call should return the same configured instance");
        assertSame(firstCall, secondCall, "Both calls should return the identical object");
    }

    /**
     * When no SecureRandomFactoryBean is configured, each call should create a
     * *new* instance (i.e. not the same object across calls). This behaviour is
     * verified to guard against accidental caching inside the method.
     */
    @Test
    void getSecureRandom_multipleCallsReturnDistinctInstancesWhenNotConfigured() {
        // Act
        SecureRandomFactoryBean first = factoryBean.getSecureRandom();
        SecureRandomFactoryBean second = factoryBean.getSecureRandom();
        // Assert
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "When not configured, each call should produce a distinct SecureRandomFactoryBean");
    }

    /**
     * Setting {@code null} via {@code setSecureRandom(null)} must reset the internal
     * field. After such a reset, {@code getSecureRandom()} should behave like the
     * default case and return a freshly created instance.
     */
    @Test
    void getSecureRandom_afterSettingNull_returnsNewInstances() {
        // Arrange: first configure a mock instance, then reset to null.
        SecureRandomFactoryBean mockBean = mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(mockBean);
        assertSame(mockBean, factoryBean.getSecureRandom(), "Pre‑condition: the mock should be returned after being set");
        // Act: reset to null and request a SecureRandomFactoryBean twice.
        factoryBean.setSecureRandom(null);
        SecureRandomFactoryBean first = factoryBean.getSecureRandom();
        SecureRandomFactoryBean second = factoryBean.getSecureRandom();
        // Assert
        assertNotNull(first, "After resetting to null, the first call must return a non‑null instance");
        assertNotNull(second, "After resetting to null, the second call must also return a non‑null instance");
        assertNotSame(first, second, "Each call after resetting to null should produce a distinct SecureRandomFactoryBean");
    }
}
