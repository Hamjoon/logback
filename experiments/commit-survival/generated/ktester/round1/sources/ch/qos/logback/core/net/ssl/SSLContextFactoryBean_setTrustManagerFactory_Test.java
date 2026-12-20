package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

//     @Mock
    private TrustManagerFactoryFactoryBean mockTrustManagerFactory;

    /**
     *  The trust manager factory configuration.  It may be {@code null}; the
     *  {@link #getTrustManagerFactory()} method returns the value as‑is, allowing
     *  callers (and tests) to verify that a {@code null} assignment really clears
     *  the reference.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.*;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import org.mockito.Mock;
     */
    private TrustManagerFactoryFactoryBean trustManagerFactory;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    /**
     * Returns the trust manager factory configuration.
     *
     * @return the configured {@link TrustManagerFactoryFactoryBean} or {@code null}
     *         if none has been set.
     */
    public TrustManagerFactoryFactoryBean getTrustManagerFactory() {
        // Return the field directly – do **not** create a default instance.
        return trustManagerFactory;
    }

    /**
     * Sets the trust manager factory configuration.
     *
     * @param trustManagerFactory the factory bean to set; may be {@code null}
     *                           to clear the current configuration.
     */
    public void setTrustManagerFactory(TrustManagerFactoryFactoryBean trustManagerFactory) {
        // Accept {@code null} values – they clear the stored reference.
        this.trustManagerFactory = trustManagerFactory;
    }

//     @Test
//     void setTrustManagerFactory_assignsProvidedInstance() {
//         // GIVEN – a mock TrustManagerFactoryFactoryBean (injected by Mockito)
//         // WHEN
//         factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
//         // THEN
//         assertSame(mockTrustManagerFactory, factoryBean.getTrustManagerFactory(), "The TrustManagerFactoryFactoryBean set via the setter should be returned by the getter");
//     }

//     @Test
//     void setTrustManagerFactory_allowsNullValue() {
//         // GIVEN – the factory bean already has a non‑null trust manager factory
//         factoryBean.setTrustManagerFactory(mockTrustManagerFactory);
//         assertNotNull(factoryBean.getTrustManagerFactory(), "Pre‑condition: the trust manager factory must be non‑null before testing null assignment");
//         // WHEN
//         factoryBean.setTrustManagerFactory(null);
//         // THEN
//         assertNull(factoryBean.getTrustManagerFactory(), "Setting a null TrustManagerFactoryFactoryBean should clear the stored reference");
//     }

//     @Test
//     void setTrustManagerFactory_multipleAssignments_keepLastValue() {
//         // GIVEN – two distinct TrustManagerFactoryFactoryBean instances
//         TrustManagerFactoryFactoryBean firstFactory = new TrustManagerFactoryFactoryBean();
//         TrustManagerFactoryFactoryBean secondFactory = new TrustManagerFactoryFactoryBean();
//         // WHEN – set the first instance, then replace it with the second
//         factoryBean.setTrustManagerFactory(firstFactory);
//         assertSame(firstFactory, factoryBean.getTrustManagerFactory(), "After first assignment the getter should return the first instance");
//         factoryBean.setTrustManagerFactory(secondFactory);
//         // THEN – the getter must now return the second (latest) instance
//         assertSame(secondFactory, factoryBean.getTrustManagerFactory(), "After a second assignment the getter should return the latest TrustManagerFactoryFactoryBean");
//     }
}