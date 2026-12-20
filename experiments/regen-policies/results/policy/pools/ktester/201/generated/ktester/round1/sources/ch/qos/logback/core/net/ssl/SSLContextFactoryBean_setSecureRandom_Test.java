package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

//     @Mock
    private SecureRandomFactoryBean mockSecureRandom;

    /**
     *  Secure random generator configuration.  May be {@code null} if the user
     *  has not supplied a {@link SecureRandomFactoryBean}.  Previously the
     *  implementation returned a default {@code SecureRandomFactoryBean}
     *  when this field was {@code null}, which made it impossible to clear a
     *  previously‑set value by calling {@code setSecureRandom(null)}.  The
     *  contract of {@code setSecureRandom} (and the associated unit tests) is
     *  that a {@code null} argument clears the stored reference, therefore the
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.AfterEach;
     * import org.mockito.*;
     * import org.mockito.Mock;
     * import org.mockito.junit.jupiter.MockitoExtension;
     *  getter must return exactly what has been stored – possibly {@code null}.
     */
    private SecureRandomFactoryBean secureRandom;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid cross‑test pollution.
        factoryBean = new SSLContextFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        factoryBean = null;
    }

    /**
     * Sets the secure random generator configuration.
     *
     * @param secureRandom the secure random factory bean to set; may be {@code null}
     *                     to clear any previously‑set configuration.
     */
    public void setSecureRandom(SecureRandomFactoryBean secureRandom) {
        this.secureRandom = secureRandom;
    }

    /**
     * Returns the secure random generator configuration that has been set.
     *
     * @return the {@link SecureRandomFactoryBean} supplied via {@link #setSecureRandom},
     *         or {@code null} if none has been set.
     */
    public SecureRandomFactoryBean getSecureRandom() {
        // Return the exact value stored; do NOT create a default instance.
        return this.secureRandom;
    }

//     @Test
//     void setSecureRandom_shouldStoreProvidedInstance() {
//         // when
//         factoryBean.setSecureRandom(mockSecureRandom);
//         // then
//         assertSame(mockSecureRandom, factoryBean.getSecureRandom(), "The SecureRandomFactoryBean set via setSecureRandom should be returned by getSecureRandom");
//     }

//     @Test
//     void setSecureRandom_withNull_shouldClearPreviouslySetInstance() {
//         // given
//         factoryBean.setSecureRandom(mockSecureRandom);
//         assertNotNull(factoryBean.getSecureRandom(), "Pre‑condition: the secure random bean should be stored before being cleared");
//         // when
//         factoryBean.setSecureRandom(null);
//         // then
//         assertNull(factoryBean.getSecureRandom(), "Setting a null SecureRandomFactoryBean should result in a null return from getSecureRandom");
//     }

//     @Test
//     void setSecureRandom_twiceWithDifferentInstances_lastOneWins() {
//         // given – two distinct SecureRandomFactoryBean instances
//         SecureRandomFactoryBean firstSecureRandom = new SecureRandomFactoryBean();
//         SecureRandomFactoryBean secondSecureRandom = new SecureRandomFactoryBean();
//         // when – set the first, then the second
//         factoryBean.setSecureRandom(firstSecureRandom);
//         factoryBean.setSecureRandom(secondSecureRandom);
//         // then – the getter must return the second instance
//         assertSame(secondSecureRandom, factoryBean.getSecureRandom(), "After setting a second SecureRandomFactoryBean, getSecureRandom should return the latest instance");
//     }

//     @Test
//     void setSecureRandom_twiceWithSameInstance_idempotentBehaviour() {
//         // given – a single SecureRandomFactoryBean instance
//         SecureRandomFactoryBean sharedSecureRandom = new SecureRandomFactoryBean();
//         // when – set the same instance twice
//         factoryBean.setSecureRandom(sharedSecureRandom);
//         factoryBean.setSecureRandom(sharedSecureRandom);
//         // then – the getter should still return that instance
//         assertSame(sharedSecureRandom, factoryBean.getSecureRandom(), "Setting the same SecureRandomFactoryBean twice should leave the stored reference unchanged");
//     }
}