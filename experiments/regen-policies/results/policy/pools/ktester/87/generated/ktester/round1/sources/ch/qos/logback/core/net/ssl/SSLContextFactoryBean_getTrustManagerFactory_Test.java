package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private TrustManagerFactoryFactoryBean mockedTrustManagerFactoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void getTrustManagerFactory_returnsNewInstanceWhenNotConfigured() {
        // First call – should create a new bean.
        TrustManagerFactoryFactoryBean firstCall = factoryBean.getTrustManagerFactory();
        // Second call – still no configuration, another new bean expected.
        TrustManagerFactoryFactoryBean secondCall = factoryBean.getTrustManagerFactory();
        assertNotNull(firstCall, "The returned TrustManagerFactoryFactoryBean should not be null");
        assertNotNull(secondCall, "The returned TrustManagerFactoryFactoryBean should not be null");
        // Each call must return a distinct instance because the internal field stays null.
        assertNotSame(firstCall, secondCall, "Two successive calls without configuration should return distinct instances");
        assertTrue(firstCall instanceof TrustManagerFactoryFactoryBean, "Returned object should be of type TrustManagerFactoryFactoryBean");
    }

    @Test
    void getTrustManagerFactory_returnsConfiguredInstance() {
        // Configure the factory bean with a mock instance.
        factoryBean.setTrustManagerFactory(mockedTrustManagerFactoryBean);
        // The getter should now return the exact instance we supplied.
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        assertNotNull(result, "The returned TrustManagerFactoryFactoryBean should not be null");
        assertSame(mockedTrustManagerFactoryBean, result, "When configured, getTrustManagerFactory() must return the supplied instance");
    }

    /**
     * Repeatedly calling the getter without any configuration should always yield
     * a new object. This parameterized test runs the scenario with different
     * call counts to increase confidence.
     *
     * @param callCount number of successive calls to perform
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 5 })
    void getTrustManagerFactory_returnsNewInstanceOnEachCall(int callCount) {
        TrustManagerFactoryFactoryBean previous = null;
        for (int i = 0; i < callCount; i++) {
            TrustManagerFactoryFactoryBean current = factoryBean.getTrustManagerFactory();
            assertNotNull(current, "Returned instance should never be null");
            if (previous != null) {
                // Ensure each new instance is distinct from the previous one.
                assertNotSame(previous, current, "Each call should produce a fresh TrustManagerFactoryFactoryBean");
            }
            previous = current;
        }
    }

    /**
     * After a bean has been set, clearing the private {@code trustManagerFactory}
     * field via reflection should make the getter fall back to its default
     * behaviour (creating a new instance). This simulates a scenario where the
     * internal state is corrupted or reset.
     *
     * @throws Exception if reflection fails
     */
    @Test
    void getTrustManagerFactory_fallbackToDefaultAfterFieldCleared() throws Exception {
        // Step 1: configure with a mock.
        factoryBean.setTrustManagerFactory(mockedTrustManagerFactoryBean);
        assertSame(mockedTrustManagerFactoryBean, factoryBean.getTrustManagerFactory(), "Pre‑condition: getter should return the configured mock");
        // Step 2: use reflection to set the private field back to null.
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        field.set(factoryBean, null);
        // Step 3: now the getter must behave as if nothing was configured.
        TrustManagerFactoryFactoryBean fallbackInstance = factoryBean.getTrustManagerFactory();
        assertNotNull(fallbackInstance, "Fallback instance should not be null");
        assertNotSame(mockedTrustManagerFactoryBean, fallbackInstance, "Fallback instance must be different from the previously configured mock");
        assertTrue(fallbackInstance instanceof TrustManagerFactoryFactoryBean, "Fallback instance should be of type TrustManagerFactoryFactoryBean");
    }
}
