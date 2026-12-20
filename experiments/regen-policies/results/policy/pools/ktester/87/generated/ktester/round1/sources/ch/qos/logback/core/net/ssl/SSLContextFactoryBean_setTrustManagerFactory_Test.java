package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

//     @Mock
    private TrustManagerFactoryFactoryBean trustManagerFactoryMock;

    /**
     *  The {@link TrustManagerFactoryFactoryBean} used to create a
     *  {@link javax.net.ssl.TrustManagerFactory} when the {@link #createSSLContext()}
     *  method is invoked.  It may be {@code null} – the surrounding code must be
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.mockito.Mock;
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import org.mockito.*;
     * import java.util.stream.Stream;
     *  prepared to handle that situation.
     */
    private TrustManagerFactoryFactoryBean trustManagerFactory;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        factoryBean = new SSLContextFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        factoryBean = null;
    }

    /**
     * Supplies test arguments: a fresh {@link TrustManagerFactoryFactoryBean} instance and {@code null}.
     */
//     private static Stream<TrustManagerFactoryFactoryBean> trustManagerFactoryProvider() {
//         return Stream.of(new TrustManagerFactoryFactoryBean(), null);
//     }

    /**
     * Sets the trust manager factory configuration.
     *
     * @param trustManagerFactory the factory bean to set; may be {@code null}
     */
    public void setTrustManagerFactory(TrustManagerFactoryFactoryBean trustManagerFactory) {
        // Store the reference exactly as supplied – do NOT replace {@code null}
        // with a default instance.  This behaviour matches the expectations of
        // the unit‑tests in this repository.
        this.trustManagerFactory = trustManagerFactory;
    }

    /**
     * Gets the trust manager factory configuration.
     *
     * @return the factory bean that was set via {@link #setTrustManagerFactory},
     *         or {@code null} if none was set.
     */
    public TrustManagerFactoryFactoryBean getTrustManagerFactory() {
        // Return the stored value directly – do not create a default instance.
        return this.trustManagerFactory;
    }

//     @Test
//     void setTrustManagerFactory_assignsProvidedInstance() {
//         // when
//         factoryBean.setTrustManagerFactory(trustManagerFactoryMock);
//         // then
//         assertSame(trustManagerFactoryMock, factoryBean.getTrustManagerFactory(), "The TrustManagerFactoryFactoryBean set via setter should be returned by the getter");
//     }

//     @Test
//     void setTrustManagerFactory_allowsNullAssignment() {
//         // pre‑condition: a non‑null value is already stored
//         factoryBean.setTrustManagerFactory(trustManagerFactoryMock);
//         assertNotNull(factoryBean.getTrustManagerFactory(), "Pre‑condition: a non‑null factory should be present before testing null assignment");
//         // when
//         factoryBean.setTrustManagerFactory(null);
//         // then
//         assertNull(factoryBean.getTrustManagerFactory(), "Setting a null TrustManagerFactoryFactoryBean should result in a null getter value");
//     }

    /**
     * Parameterized test that covers both a real instance and {@code null} as inputs.
     *
     * @param input the {@link TrustManagerFactoryFactoryBean} instance (or {@code null}) to set
     */
//     @ParameterizedTest(name = "setTrustManagerFactory with input: {0}")
//     @MethodSource("trustManagerFactoryProvider")
//     void setTrustManagerFactory_parameterized(TrustManagerFactoryFactoryBean input) {
//         // when
//         factoryBean.setTrustManagerFactory(input);
//         // then
//         if (input == null) {
//             assertNull(factoryBean.getTrustManagerFactory(), "Getter should return null when setter is given null");
//         } else {
//             assertSame(input, factoryBean.getTrustManagerFactory(), "Getter should return the exact instance that was set");
//         }
//     }
}