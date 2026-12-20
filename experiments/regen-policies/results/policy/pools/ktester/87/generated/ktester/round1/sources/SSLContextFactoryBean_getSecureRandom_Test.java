package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

    private MockSecureRandomFactoryBean mockSecureRandom;

    /**
     * Simple stub used in place of the missing {@code MockSecureRandomFactoryBean}.
     * It extends {@link SecureRandomFactoryBean} so that it can be used wherever a
     * {@code SecureRandomFactoryBean} is required.
     */
    private static class MockSecureRandomFactoryBean extends SecureRandomFactoryBean {
        // No additional behaviour needed for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        mockSecureRandom = new MockSecureRandomFactoryBean();
    }

    @Test
    void getSecureRandom_returnsNewInstanceWhenFieldIsNull() {
        // Given: a freshly created factory bean (secureRandom field is null)
        // When
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // Then
        assertNotNull(result, "Result should never be null");
        // The returned instance should be a fresh SecureRandomFactoryBean, not the mock we use elsewhere.
        assertFalse(result instanceof MockSecureRandomFactoryBean, "Result should not be an instance of the mock class when the field is null");
    }

    @Test
    void getSecureRandom_returnsConfiguredInstanceWhenSet() {
        // Given
        factoryBean.setSecureRandom(mockSecureRandom);
        // When
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // Then
        assertNotNull(result, "Result should never be null");
        assertSame(mockSecureRandom, result, "When a SecureRandomFactoryBean is set, getSecureRandom() must return the same instance");
    }

    @Test
    void getSecureRandom_afterResettingToNull_createsNewInstance() {
        // Given: a custom SecureRandomFactoryBean is set
        factoryBean.setSecureRandom(mockSecureRandom);
        // Reset the field back to null (the setter accepts null)
        factoryBean.setSecureRandom(null);
        // When
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // Then
        assertNotNull(result, "Result should never be null after resetting to null");
        // It must be a newly created instance, i.e. not the previously set mock
        assertNotSame(mockSecureRandom, result, "After resetting to null, getSecureRandom() should return a new instance, not the old one");
        // Also ensure it is not a mock (same check as first test)
        assertFalse(result instanceof MockSecureRandomFactoryBean, "Result should be a real SecureRandomFactoryBean, not the mock");
    }

    @Test
    void getSecureRandom_multipleCallsWithNullField_eachCallNewObject() {
        // Given: factoryBean with never‑set secureRandom (field stays null)
        // When: invoke getSecureRandom twice
        SecureRandomFactoryBean first = factoryBean.getSecureRandom();
        SecureRandomFactoryBean second = factoryBean.getSecureRandom();
        // Then
        assertNotNull(first, "First call should return a non‑null instance");
        assertNotNull(second, "Second call should return a non‑null instance");
        assertNotSame(first, second, "Two consecutive calls with a null field must return distinct SecureRandomFactoryBean objects");
    }
}
