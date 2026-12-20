package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private TrustManagerFactoryFactoryBean mockTrustManagerFactory;

    /**
     * Simple subclass used to verify that the setter/getter preserve runtime type.
     */
    static class MyTrustManagerFactoryFactoryBean extends TrustManagerFactoryFactoryBean {
        // No additional behaviour – just a distinct type.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test.
        factoryBean = new SSLContextFactoryBean();
        // Mockito will initialise {@code mockTrustManagerFactory}.
    }

    @Test
    @DisplayName("getTrustManagerFactory() returns a new instance when none is configured")
    void shouldCreateNewTrustManagerFactoryWhenNull() {
        // GIVEN: a freshly constructed SSLContextFactoryBean (trustManagerFactory == null)
        // WHEN
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // THEN
        assertNotNull(result, "Result should not be null");
        // The returned instance should be a concrete implementation, not the mock.
        assertFalse(Mockito.mockingDetails(result).isMock(), "Result should be a real TrustManagerFactoryFactoryBean, not a mock");
    }

    @Test
    @DisplayName("getTrustManagerFactory() returns the configured instance")
    void shouldReturnConfiguredTrustManagerFactory() {
        // GIVEN
        factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
        // WHEN
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // THEN
        assertNotNull(result, "Result should not be null");
        assertSame(mockTrustManagerFactory, result, "Result should be the same instance that was set via the setter");
    }

    @Test
    @DisplayName("Two successive calls while field is null return distinct instances")
    void distinctInstancesWhenFieldRemainsNull() {
        // GIVEN: factoryBean with trustManagerFactory == null
        // WHEN
        TrustManagerFactoryFactoryBean first = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean second = factoryBean.getTrustManagerFactory();
        // THEN
        assertNotNull(first, "First instance should not be null");
        assertNotNull(second, "Second instance should not be null");
        assertNotSame(first, second, "Each call should produce a new distinct instance");
    }

    @Test
    @DisplayName("After setting then resetting to null, getter creates a fresh instance")
    void resetToNullCreatesNewInstance() {
        // GIVEN: set a custom bean, then reset to null
        factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
        // reset
        factoryBean.setTrustManagerFactory(null);
        // WHEN
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // THEN
        assertNotNull(result, "Result after reset should not be null");
        assertNotSame(mockTrustManagerFactory, result, "Result should be a new instance, not the previously set mock");
        // Ensure it is a real (non‑mock) object
        assertFalse(Mockito.mockingDetails(result).isMock(), "Result should be a concrete TrustManagerFactoryFactoryBean");
    }

    @Test
    @DisplayName("Multiple invocations after setting return the same configured instance")
    void repeatedCallsReturnConfiguredInstance() {
        // GIVEN
        factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
        // WHEN
        TrustManagerFactoryFactoryBean first = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean second = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean third = factoryBean.getTrustManagerFactory();
        // THEN
        assertSame(mockTrustManagerFactory, first, "First call should return the configured instance");
        assertSame(mockTrustManagerFactory, second, "Second call should return the same configured instance");
        assertSame(mockTrustManagerFactory, third, "Third call should also return the same configured instance");
    }

    @Test
    @DisplayName("Returned object is an instance of TrustManagerFactoryFactoryBean")
    void returnTypeVerification() {
        // GIVEN: default state (field == null)
        // WHEN
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // THEN
        assertTrue(result instanceof TrustManagerFactoryFactoryBean, "Returned object must be an instance of TrustManagerFactoryFactoryBean");
    }

    @Test
    @DisplayName("Setter accepts subclass instance and getter returns the same subclass")
    void setterAcceptsSubclassInstance() {
        // GIVEN
        MyTrustManagerFactoryFactoryBean subclassInstance = new MyTrustManagerFactoryFactoryBean();
        factoryBean.setTrustManagerFactory(subclassInstance);
        // WHEN
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // THEN
        assertSame(subclassInstance, result, "Getter should return the exact subclass instance supplied via the setter");
        assertTrue(result instanceof MyTrustManagerFactoryFactoryBean, "Runtime type of the returned object should be the subclass");
    }

    @Test
    @DisplayName("After prior custom value and reset, two calls produce distinct new instances")
    void distinctInstancesAfterPriorValueAndReset() {
        // GIVEN: set a custom bean, then reset to null
        factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
        // clear the field
        factoryBean.setTrustManagerFactory(null);
        // WHEN: two successive calls while field is null
        TrustManagerFactoryFactoryBean first = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean second = factoryBean.getTrustManagerFactory();
        // THEN
        assertNotNull(first, "First new instance should not be null");
        assertNotNull(second, "Second new instance should not be null");
        assertNotSame(first, second, "Successive calls after reset should yield distinct instances");
        // Neither should be the previously set mock
        assertNotSame(mockTrustManagerFactory, first, "First instance should not be the previous mock");
        assertNotSame(mockTrustManagerFactory, second, "Second instance should not be the previous mock");
    }
}
