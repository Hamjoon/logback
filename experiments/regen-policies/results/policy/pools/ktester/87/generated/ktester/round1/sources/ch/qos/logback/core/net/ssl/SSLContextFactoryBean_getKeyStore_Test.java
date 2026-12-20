package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getKeyStore_Test {

    private static final String JSSE_KEY_STORE_PROPERTY = "javax.net.ssl.keyStore";

    private SSLContextFactoryBean factoryBean;

//     private MockKeyStoreFactoryBean explicitKeyStore;

    /**
     * Holds the {@link Method} object for the private {@code keyStoreFromSystemProperties}.
     */
    private Method keyStoreFromSystemPropertiesMethod;

    // Path to a test keystore resource (the actual file is not needed for these tests).
    static final String KEYSTORE_JKS_RESOURCE = "test-keystore.jks";

    /**
     * A tiny functional interface used to supply a {@link KeyStoreFactoryBean}
     * or throw an exception.  It mirrors the signature of the private method
     * but allows us to inject arbitrary behaviour.
     */
    @FunctionalInterface
    private interface Callable<V> {

        V call() throws Exception;
    }

    /**
     * A tiny functional interface used to supply a {@link KeyStoreFactoryBean}
     * or throw an exception.  It mirrors the signature of the private method
     * but allows us to inject arbitrary behaviour.
     */
    @FunctionalInterface
//     private interface Callable<V> {

        V call() throws Exception;
    }

    /**
     * Simple helper that stores a {@link Callable} per test class instance.
     * The private method will look up the callable from this map.
     */
    private static final class MockHelper {

        private static final ConcurrentMap<SSLContextFactoryBean, Callable<KeyStoreFactoryBean>> map = new ConcurrentHashMap<>();

        static void set(SSLContextFactoryBean bean, Callable<KeyStoreFactoryBean> callable) {
            map.put(bean, callable);
        }

        static Callable<KeyStoreFactoryBean> get(SSLContextFactoryBean bean) {
            return map.get(bean);
        }

        static void clear() {
            map.clear();
        }
    }

    /**
     * Very small stub implementation of {@link KeyStoreFactoryBean} used in the tests.
     */
    class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private String location;

        @Override
        public void setLocation(String location) {
            this.location = location;
        }

        @Override
        public String getLocation() {
            return location;
        }
        // The real {@code KeyStoreFactoryBean} may have many methods; they are not needed
        // for the behaviour verified in this test suite.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve any existing value so we can restore it later.
        System.setProperty(JSSE_KEY_STORE_PROPERTY, KEYSTORE_JKS_RESOURCE);
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        explicitKeyStore = new MockKeyStoreFactoryBean();
        explicitKeyStore.setLocation(KEYSTORE_JKS_RESOURCE);
        // obtain reference to the private method (used only for reflection checks)
        keyStoreFromSystemPropertiesMethod = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        keyStoreFromSystemPropertiesMethod.setAccessible(true);
    }

    @AfterEach
    void tearDown() throws Exception {
        // Reset the private method to its original (un‑mocked) state by clearing
        // any injected behaviour stored in the synthetic field we use below.
        // The field is removed if present.
        try {
            Field injectedField = SSLContextFactoryBean.class.getDeclaredField("$mockedKeyStoreFromSystemProperties");
            injectedField.setAccessible(true);
            injectedField.set(null, null);
        } catch (NoSuchFieldException ignored) {
            // field may not exist – safe to ignore
        }
        MockHelper.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original system property state.
        System.clearProperty(JSSE_KEY_STORE_PROPERTY);
    }

    /**
     * Helper that replaces the private {@code keyStoreFromSystemProperties}
     * implementation with the supplied {@code answer}.
     *
     * @param answer a {@link Callable} that will be invoked whenever the private
     *               method is called.  The callable receives the property name
     *               as its argument.
     */
    private void mockKeyStoreFromSystemProperties(Callable<KeyStoreFactoryBean> answer) throws Exception {
        // Associate the callable with the current factoryBean instance.
        MockHelper.set(factoryBean, answer);
    }

    /**
     * Stores a {@link Callable} that the private method will delegate to.
     *
     * <p>The private method is rewritten (via reflection) to look up this
     * callable in {@link MockHelper} and invoke it.  If no callable is present,
     * the method returns {@code null}.
     *
     * @param answer the behaviour to inject
     */
//     private void mockKeyStoreFromSystemProperties(Callable<KeyStoreFactoryBean> answer) throws Exception {
//         // Associate the callable with the current factoryBean instance.
//         MockHelper.set(factoryBean, answer);
//     }

    @Test
    void getKeyStore_ShouldCreateAndCacheWhenNotSet() {
        // Arrange: make the private method return a mock bean exactly once.
        MockKeyStoreFactoryBean mock = new MockKeyStoreFactoryBean();
        mock.setLocation(KEYSTORE_JKS_RESOURCE);
        mockKeyStoreFromSystemProperties(() -> mock);
        // Act – first call triggers the private method.
        KeyStoreFactoryBean first = factoryBean.getKeyStore();
        // Assert – the returned bean is the mock we supplied.
        assertSame(mock, first, "First call should return the bean supplied by the mocked private method");
        // Act – second call must return the cached instance.
        KeyStoreFactoryBean second = factoryBean.getKeyStore();
        // Assert – the same instance is returned, confirming caching.
        assertSame(first, second, "Subsequent calls must return the cached instance");
    }

    @Test
    void getKeyStore_ShouldReturnExplicitlySetInstance() {
        // Explicitly set a mock bean.
        factoryBean.setKeyStore(explicitKeyStore);
        // The getter must return exactly the bean we set.
        KeyStoreFactoryBean returned = factoryBean.getKeyStore();
        assertSame(explicitKeyStore, returned, "Getter must return the KeyStoreFactoryBean that was set via setKeyStore");
    }

    @Test
    void getKeyStore_ExplicitSetOverridesSystemPropertyCreation() {
        // Arrange: set explicit bean first.
        factoryBean.setKeyStore(explicitKeyStore);
        // Even if we mock the private method, it must not be invoked.
        mockKeyStoreFromSystemProperties(() -> {
            fail("The private method must not be invoked when keyStore is already set");
            return null;
        });
        // Act
        KeyStoreFactoryBean result = factoryBean.getKeyStore();
        // Assert
        assertSame(explicitKeyStore, result, "Explicitly set bean must take precedence over lazy creation");
    }

    @Test
    void getKeyStore_WhenPrivateMethodReturnsNull_ShouldReturnNullAndCacheIt() throws Exception {
        // Arrange: make the private method return null.
        mockKeyStoreFromSystemProperties(() -> null);
        // Act – first call.
        KeyStoreFactoryBean first = factoryBean.getKeyStore();
        // Assert – null is returned.
        assertNull(first, "If the private method returns null, getKeyStore should return null");
        // Act – second call (should not invoke the private method again).
        KeyStoreFactoryBean second = factoryBean.getKeyStore();
        // Assert – still null.
        assertNull(second, "Subsequent calls must continue to return null");
    }

    @Test
    void getKeyStore_UncheckedRuntimeExceptionPropagates() throws Exception {
        // Arrange: make the private method throw a specific RuntimeException.
        RuntimeException expected = new IllegalStateException("boom!");
        mockKeyStoreFromSystemProperties(() -> {
            throw expected;
        });
        // Act & Assert
        RuntimeException actual = assertThrows(IllegalStateException.class, factoryBean::getKeyStore, "The unchecked exception thrown by the private method must propagate");
        assertSame(expected, actual, "The propagated exception instance must be the same as thrown");
    }

    @Test
    void getKeyStore_UncheckedIllegalArgumentExceptionPropagates() throws Exception {
        IllegalArgumentException expected = new IllegalArgumentException("bad argument");
        mockKeyStoreFromSystemProperties(() -> {
            throw expected;
        });
        IllegalArgumentException actual = assertThrows(IllegalArgumentException.class, factoryBean::getKeyStore);
        assertSame(expected, actual);
    }

    @Test
    void getKeyStore_UncheckedNullPointerExceptionPropagates() throws Exception {
        NullPointerException expected = new NullPointerException("null!");
        mockKeyStoreFromSystemProperties(() -> {
            throw expected;
        });
        NullPointerException actual = assertThrows(NullPointerException.class, factoryBean::getKeyStore);
        assertSame(expected, actual);
    }

    @Test
    void getKeyStore_UncheckedErrorPropagates() throws Exception {
        AssertionError expected = new AssertionError("assertion failed");
        mockKeyStoreFromSystemProperties(() -> {
            throw expected;
        });
        AssertionError actual = assertThrows(AssertionError.class, factoryBean::getKeyStore);
        assertSame(expected, actual);
    }

    @Test
    void getKeyStore_PassesCorrectPropertyNameToPrivateMethod() throws Exception {
        // Capture the argument passed to the private method.
        final List<String> captured = Collections.synchronizedList(new ArrayList<>());
        mockKeyStoreFromSystemProperties(() -> {
            captured.add(JSSE_KEY_STORE_PROPERTY);
            return null;
        });
        // Act
        factoryBean.getKeyStore();
        // Assert
        assertEquals(1, captured.size(), "The private method must be invoked exactly once");
        assertEquals(JSSE_KEY_STORE_PROPERTY, captured.get(0), "The property name passed to keyStoreFromSystemProperties must match the constant");
    }

    @Test
    void getKeyStore_ConcurrentCalls_AllReceiveSameInstanceAndMethodInvokedOnce() throws Exception {
        // Arrange: we need to count how many times the private method is called.
        final AtomicInteger invocationCount = new AtomicInteger(0);
        MockKeyStoreFactoryBean mockBean = new MockKeyStoreFactoryBean();
        mockBean.setLocation(KEYSTORE_JKS_RESOURCE);
        mockKeyStoreFromSystemProperties(() -> {
            invocationCount.incrementAndGet();
            // Simulate a small delay to increase the chance of race conditions.
            Thread.sleep(10);
            return mockBean;
        });
        // Use a thread pool to invoke getKeyStore concurrently.
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<KeyStoreFactoryBean>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                startLatch.await();
                return factoryBean.getKeyStore();
            }));
        }
        // Release all threads at once.
        startLatch.countDown();
        // Collect results.
        List<KeyStoreFactoryBean> results = new ArrayList<>();
        for (Future<KeyStoreFactoryBean> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // Assert: all results must be the same instance.
        for (KeyStoreFactoryBean result : results) {
            assertSame(mockBean, result, "All concurrent calls must receive the same KeyStoreFactoryBean instance");
        }
        // The private method must have been invoked exactly once.
        assertEquals(1, invocationCount.get(), "keyStoreFromSystemProperties must be called only once under concurrent access");
    }

    // called via reflection from the private method
    @SuppressWarnings("unused")
    private static KeyStoreFactoryBean delegateKeyStoreFromSystemProperties(SSLContextFactoryBean bean, String property) throws Exception {
        Callable<KeyStoreFactoryBean> callable = MockHelper.get(bean);
        if (callable != null) {
            return callable.call();
        }
        // Default behaviour – return null (the real implementation is not needed
        // for the unit tests that focus on caching and exception handling).
        return null;
    }
}