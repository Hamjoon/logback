package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #setTrustManagerFactoryShouldStoreReference(TrustManagerFactoryFactoryBean)}.
     *
     * @return a stream of arguments: a non‑null mock instance and {@code null}
     */
    private static Stream<Arguments> trustManagerFactoryProvider() {
        // Non‑null case: use a real (empty) bean instance.
        TrustManagerFactoryFactoryBean mockBean = new TrustManagerFactoryFactoryBean();
        // Null case.
        TrustManagerFactoryFactoryBean nullBean = null;
        return Stream.of(Arguments.of(mockBean), Arguments.of(nullBean));
    }

    /**
     * Legacy explicit test for the non‑null case (kept for documentation purposes).
     * Demonstrates the same behavior as the parameterized test above.
     */
    @Test
    void setTrustManagerFactoryShouldStoreReference_NonNull() {
        // Pre‑condition: the factory bean provides a default TrustManagerFactoryFactoryBean.
        TrustManagerFactoryFactoryBean defaultFactory = factoryBean.getTrustManagerFactory();
        assertNotNull(defaultFactory, "Expected a default TrustManagerFactoryFactoryBean before explicit configuration");
        // Create a concrete bean instance to replace the default.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Invoke the method under test.
        factoryBean.setTrustManagerFactory(bean);
        // Verify that the getter returns the exact instance supplied.
        assertSame(bean, factoryBean.getTrustManagerFactory(), "The TrustManagerFactoryFactoryBean set via setTrustManagerFactory should be returned by getTrustManagerFactory");
    }
}