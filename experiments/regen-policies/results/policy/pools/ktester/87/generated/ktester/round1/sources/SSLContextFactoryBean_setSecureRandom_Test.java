package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private SecureRandomFactoryBean mockSecureRandomFactoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean before each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        factoryBean = null;
    }

    @Test
    void setSecureRandom_assignsFactoryBeanCorrectly() {
        // GIVEN – a mock SecureRandomFactoryBean (injected by Mockito)
        // WHEN – the setter is invoked
        factoryBean.setSecureRandom(mockSecureRandomFactoryBean);
        // THEN – the getter should return the exact same instance
        assertSame(mockSecureRandomFactoryBean, factoryBean.getSecureRandom(), "The SecureRandomFactoryBean set via setSecureRandom should be returned by getSecureRandom");
    }

    @Test
    void setSecureRandom_allowsNullValue() {
        // GIVEN – the factory bean already has a non‑null SecureRandomFactoryBean
        factoryBean.setSecureRandom(mockSecureRandomFactoryBean);
        assertNotNull(factoryBean.getSecureRandom(), "Pre‑condition: secureRandom should be non‑null after initial set");
        // WHEN – the setter is called with null
        factoryBean.setSecureRandom(null);
        // THEN – the getter should now return null
        assertNull(factoryBean.getSecureRandom(), "Setting a null SecureRandomFactoryBean should clear the previously stored reference");
    }
}
