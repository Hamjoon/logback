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
    private SecureRandomFactoryBean mockSecureRandom;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid cross‑test pollution.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        factoryBean = null;
    }

    @Test
    void setSecureRandom_shouldStoreProvidedInstance() {
        // given – a mock SecureRandomFactoryBean (provided by @Mock)
        // when
        factoryBean.setSecureRandom(mockSecureRandom);
        // then
        assertSame(mockSecureRandom, factoryBean.getSecureRandom(), "The SecureRandomFactoryBean set via setSecureRandom should be returned by getSecureRandom");
    }

    @Test
    void setSecureRandom_withNull_shouldClearPreviouslySetInstance() {
        // given
        factoryBean.setSecureRandom(mockSecureRandom);
        assertNotNull(factoryBean.getSecureRandom(), "Pre‑condition: the secure random bean should be stored before being cleared");
        // when
        factoryBean.setSecureRandom(null);
        // then
        assertNull(factoryBean.getSecureRandom(), "Setting a null SecureRandomFactoryBean should result in a null return from getSecureRandom");
    }

    @Test
    void setSecureRandom_twiceWithDifferentInstances_lastOneWins() {
        // given – two distinct SecureRandomFactoryBean instances
        SecureRandomFactoryBean firstSecureRandom = new SecureRandomFactoryBean();
        SecureRandomFactoryBean secondSecureRandom = new SecureRandomFactoryBean();
        // when – set the first, then the second
        factoryBean.setSecureRandom(firstSecureRandom);
        factoryBean.setSecureRandom(secondSecureRandom);
        // then – the getter must return the second instance
        assertSame(secondSecureRandom, factoryBean.getSecureRandom(), "After setting a second SecureRandomFactoryBean, getSecureRandom should return the latest instance");
    }

    @Test
    void setSecureRandom_twiceWithSameInstance_idempotentBehaviour() {
        // given – a single SecureRandomFactoryBean instance
        SecureRandomFactoryBean sharedSecureRandom = new SecureRandomFactoryBean();
        // when – set the same instance twice
        factoryBean.setSecureRandom(sharedSecureRandom);
        factoryBean.setSecureRandom(sharedSecureRandom);
        // then – the getter should still return that instance
        assertSame(sharedSecureRandom, factoryBean.getSecureRandom(), "Setting the same SecureRandomFactoryBean twice should leave the stored reference unchanged");
    }
}
