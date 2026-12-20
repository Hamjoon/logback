package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test pollution.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factoryBean = null;
    }

    @Test
    void getTrustManagerFactory_returnsNewInstanceWhenNotConfigured() {
        // When the bean has not been configured, each call should produce a fresh
        // TrustManagerFactoryFactoryBean.
        TrustManagerFactoryFactoryBean firstCall = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean secondCall = factoryBean.getTrustManagerFactory();
        assertNotNull(firstCall, "First call should not return null");
        assertNotNull(secondCall, "Second call should not return null");
        assertNotSame(firstCall, secondCall, "Two successive calls should return distinct instances when not configured");
    }

    @Test
    void getTrustManagerFactory_returnsConfiguredInstance() {
        // Arrange – create a mock (or real) TrustManagerFactoryFactoryBean and inject it.
        TrustManagerFactoryFactoryBean configuredFactory = new TrustManagerFactoryFactoryBean();
        factoryBean.setTrustManagerFactory(configuredFactory);
        // Act – retrieve the factory via the getter.
        TrustManagerFactoryFactoryBean result = factoryBean.getTrustManagerFactory();
        // Assert – the returned instance must be the same one that was set.
        assertNotNull(result, "Getter should not return null after configuration");
        assertSame(configuredFactory, result, "Getter should return the exact instance that was injected via the setter");
    }

    /**
     * Verifies that the runtime type of the returned object is always
     * {@link TrustManagerFactoryFactoryBean}, irrespective of the internal state.
     */
    @Test
    void getTrustManagerFactory_alwaysReturnsCorrectRuntimeType() {
        // When not configured
        TrustManagerFactoryFactoryBean notConfigured = factoryBean.getTrustManagerFactory();
        assertTrue(notConfigured instanceof TrustManagerFactoryFactoryBean, "Returned object must be an instance of TrustManagerFactoryFactoryBean when not configured");
        // When configured
        TrustManagerFactoryFactoryBean configured = new TrustManagerFactoryFactoryBean();
        factoryBean.setTrustManagerFactory(configured);
        TrustManagerFactoryFactoryBean afterConfig = factoryBean.getTrustManagerFactory();
        assertTrue(afterConfig instanceof TrustManagerFactoryFactoryBean, "Returned object must be an instance of TrustManagerFactoryFactoryBean after configuration");
    }

    /**
     * State‑isolation test: mutating the bean obtained from the first call must not
     * affect a bean obtained from a later call when the internal field is still {@code null}.
     *
     * <p>Because {@code TrustManagerFactoryFactoryBean} does not expose a public mutator
     * in the public API (as far as we know), we simulate a mutation by using reflection
     * to set a private field called {@code algorithm} (if present). The test is defensive:
     * if the field does not exist, the reflection step is simply skipped – the
     * essential assertion remains that the two instances are distinct.
     */
    @Test
    void getTrustManagerFactory_stateIsolationWhenFieldIsNull() throws Exception {
        // First call – obtain a bean and (optionally) mutate it via reflection.
        TrustManagerFactoryFactoryBean firstBean = factoryBean.getTrustManagerFactory();
        // Attempt to set a hypothetical private field "algorithm" to a dummy value.
        // This is optional and guarded – if the field does not exist we ignore the exception.
        try {
            java.lang.reflect.Field algoField = firstBean.getClass().getDeclaredField("algorithm");
            algoField.setAccessible(true);
            algoField.set(firstBean, "DummyAlgorithm");
        } catch (NoSuchFieldException ignored) {
            // The class does not have such a field – the test still validates isolation.
        }
        // Second call – obtain a new bean; it must be a different instance.
        TrustManagerFactoryFactoryBean secondBean = factoryBean.getTrustManagerFactory();
        assertNotSame(firstBean, secondBean, "A new call must return a distinct instance, ensuring state isolation.");
        // If the "algorithm" field existed, verify that the second bean's field is still null (default).
        try {
            java.lang.reflect.Field algoField = secondBean.getClass().getDeclaredField("algorithm");
            algoField.setAccessible(true);
            Object value = algoField.get(secondBean);
            assertNull(value, "The second bean's internal state must be independent of the first bean's mutation.");
        } catch (NoSuchFieldException ignored) {
            // No such field – nothing further to assert.
        }
    }

    /**
     * Additional sanity check: when the field is never set, multiple successive calls
     * should each yield a fresh instance (already covered by the first test, but kept
     * here for explicit grouping as per the JSON test case).
     */
    @Test
    void getTrustManagerFactory_multipleCallsWhenFieldIsNull_returnDistinctInstances() {
        TrustManagerFactoryFactoryBean call1 = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean call2 = factoryBean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean call3 = factoryBean.getTrustManagerFactory();
        assertNotSame(call1, call2, "First and second calls must return different instances");
        assertNotSame(call2, call3, "Second and third calls must return different instances");
        assertNotSame(call1, call3, "First and third calls must return different instances");
    }
}
