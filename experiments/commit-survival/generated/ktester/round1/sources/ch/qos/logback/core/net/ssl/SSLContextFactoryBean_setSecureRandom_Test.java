package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

//     private MockSecureRandomFactoryBean mockSecureRandom;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean and a SecureRandomFactoryBean for each test.
        factoryBean = new SSLContextFactoryBean();
        mockSecureRandom = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly necessary.
        factoryBean = null;
        mockSecureRandom = null;
    }

    @Test
    void setSecureRandom_assignsInstance_correctly() {
        // When: we set the SecureRandomFactoryBean
        factoryBean.setSecureRandom(mockSecureRandom);
        // Then: the getter should return the exact same instance
        assertSame(mockSecureRandom, factoryBean.getSecureRandom(), "The SecureRandomFactoryBean set via setSecureRandom should be returned by getSecureRandom");
    }

    @Test
    void setSecureRandom_allowsNull_assignment() {
        // Given: a factory bean with a previously assigned SecureRandomFactoryBean
        factoryBean.setSecureRandom(mockSecureRandom);
        assertNotNull(factoryBean.getSecureRandom(), "Pre‑condition: SecureRandomFactoryBean should be set before assigning null");
        // When: we assign null
        factoryBean.setSecureRandom(null);
        // Then: the getter should return null
        assertNull(factoryBean.getSecureRandom(), "After assigning null, getSecureRandom should return null");
    }

    @Test
    void setSecureRandom_replaceExisting() {
        // First assignment
        SecureRandomFactoryBean first = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(first);
        assertSame(first, factoryBean.getSecureRandom(), "First SecureRandomFactoryBean should be stored correctly");
        // Replace with a different instance
        SecureRandomFactoryBean second = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(second);
        assertSame(second, factoryBean.getSecureRandom(), "Second SecureRandomFactoryBean should replace the first one");
    }

    @Test
    void setSecureRandom_nullAfterNonNull() {
        // Set a non‑null instance
        SecureRandomFactoryBean nonNull = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(nonNull);
        assertSame(nonNull, factoryBean.getSecureRandom(), "Non‑null SecureRandomFactoryBean should be stored");
        // Now assign null
        factoryBean.setSecureRandom(null);
        assertNull(factoryBean.getSecureRandom(), "Getter should return null after assigning null");
    }

    @Test
    void setSecureRandom_nonNullAfterNull() {
        // Start with null assignment
        factoryBean.setSecureRandom(null);
        assertNull(factoryBean.getSecureRandom(), "Getter should be null after initial null assignment");
        // Follow with a non‑null instance
        SecureRandomFactoryBean later = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(later);
        assertSame(later, factoryBean.getSecureRandom(), "Getter should return the newly set non‑null SecureRandomFactoryBean");
    }

    @Test
    void setSecureRandom_idempotentAssignment() {
        // Use a single instance (could be mock or concrete)
        SecureRandomFactoryBean instance = new SecureRandomFactoryBean();
        // First assignment
        factoryBean.setSecureRandom(instance);
        assertSame(instance, factoryBean.getSecureRandom(), "First assignment should store the instance");
        // Second (idempotent) assignment with the same reference
        factoryBean.setSecureRandom(instance);
        assertSame(instance, factoryBean.getSecureRandom(), "Second assignment with the same instance should leave the getter unchanged");
    }

    @Test
    void setSecureRandom_polymorphicInstance() {
        // Anonymous subclass of SecureRandomFactoryBean
        SecureRandomFactoryBean anonymousSubclass = new SecureRandomFactoryBean() {
        };
        factoryBean.setSecureRandom(anonymousSubclass);
        assertSame(anonymousSubclass, factoryBean.getSecureRandom(), "Getter should return the anonymous subclass instance");
    }

    @Test
    void setSecureRandom_mockInstance() {
        // Mockito mock of SecureRandomFactoryBean
        SecureRandomFactoryBean mockInstance = Mockito.mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(mockInstance);
        assertSame(mockInstance, factoryBean.getSecureRandom(), "Getter should return the Mockito mock instance");
    }
}