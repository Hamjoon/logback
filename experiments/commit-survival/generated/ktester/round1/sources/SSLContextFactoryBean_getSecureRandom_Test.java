package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private SecureRandomFactoryBean mockedSecureRandomFactoryBean;

    /**
     * Simple subclass used to verify that a custom subclass instance is preserved.
     */
    static class MySecureRandomFactoryBean extends SecureRandomFactoryBean {
        // No additional behaviour; just a distinct type.
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void getSecureRandom_returnsNewInstanceWhenNotConfigured() {
        // When the secureRandom property has not been set, the method should
        // create a fresh SecureRandomFactoryBean each time it is invoked.
        SecureRandomFactoryBean firstCall = factoryBean.getSecureRandom();
        SecureRandomFactoryBean secondCall = factoryBean.getSecureRandom();
        assertNotNull(firstCall, "First call should not return null");
        assertNotNull(secondCall, "Second call should not return null");
        assertTrue(firstCall instanceof SecureRandomFactoryBean, "Returned object should be a SecureRandomFactoryBean");
        assertTrue(secondCall instanceof SecureRandomFactoryBean, "Returned object should be a SecureRandomFactoryBean");
        // Because the field is null, each invocation creates a new instance,
        // therefore the two instances must be different objects.
        assertNotSame(firstCall, secondCall, "Two successive calls should return distinct instances when not configured");
    }

    @Test
    void getSecureRandom_returnsConfiguredInstance() {
        // Configure the factory bean with a mock SecureRandomFactoryBean.
        factoryBean.setSecureRandom(mockedSecureRandomFactoryBean);
        SecureRandomFactoryBean firstCall = factoryBean.getSecureRandom();
        SecureRandomFactoryBean secondCall = factoryBean.getSecureRandom();
        // The method should return the exact instance that was set.
        assertSame(mockedSecureRandomFactoryBean, firstCall, "When configured, getSecureRandom should return the supplied instance");
        assertSame(mockedSecureRandomFactoryBean, secondCall, "Subsequent calls should continue to return the same configured instance");
    }

    @Test
    void getSecureRandom_afterSetSecureRandomNull_behavesAsIfNotConfigured() {
        // Explicitly set the field to null.
        factoryBean.setSecureRandom(null);
        SecureRandomFactoryBean firstCall = factoryBean.getSecureRandom();
        SecureRandomFactoryBean secondCall = factoryBean.getSecureRandom();
        assertNotNull(firstCall, "First call after resetting to null should not be null");
        assertNotNull(secondCall, "Second call after resetting to null should not be null");
        assertNotSame(firstCall, secondCall, "Calls after resetting to null must produce distinct instances");
    }

    @Test
    void getSecureRandom_returnsSubclassInstanceWhenConfigured() {
        MySecureRandomFactoryBean subclassInstance = new MySecureRandomFactoryBean();
        factoryBean.setSecureRandom(subclassInstance);
        SecureRandomFactoryBean result = factoryBean.getSecureRandom();
        // The exact subclass instance must be returned, not a new default one.
        assertSame(subclassInstance, result, "The configured subclass instance should be returned unchanged");
        assertTrue(result instanceof MySecureRandomFactoryBean, "Returned instance should retain its subclass type");
    }

    @Test
    void getSecureRandom_alwaysReturnsSecureRandomFactoryBeanOrSubclass() {
        // 1. When not configured.
        SecureRandomFactoryBean notConfigured = factoryBean.getSecureRandom();
        assertNotNull(notConfigured, "Result must not be null");
        assertTrue(notConfigured instanceof SecureRandomFactoryBean, "Result must be a SecureRandomFactoryBean (or subclass) when not configured");
        // 2. When configured with a mock.
        factoryBean.setSecureRandom(mockedSecureRandomFactoryBean);
        SecureRandomFactoryBean configured = factoryBean.getSecureRandom();
        assertSame(mockedSecureRandomFactoryBean, configured, "Configured instance should be returned");
        assertTrue(configured instanceof SecureRandomFactoryBean, "Configured result must still be a SecureRandomFactoryBean");
        // 3. When configured with a subclass.
        MySecureRandomFactoryBean subclass = new MySecureRandomFactoryBean();
        factoryBean.setSecureRandom(subclass);
        SecureRandomFactoryBean subclassResult = factoryBean.getSecureRandom();
        assertSame(subclass, subclassResult, "Subclass instance should be returned unchanged");
        assertTrue(subclassResult instanceof SecureRandomFactoryBean, "Subclass result must be assignable to SecureRandomFactoryBean");
    }
}
