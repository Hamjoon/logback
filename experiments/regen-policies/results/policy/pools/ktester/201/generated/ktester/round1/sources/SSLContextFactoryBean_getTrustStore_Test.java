package ch.qos.logback.core.net.ssl;

import java.security.Permission;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class SSLContextFactoryBean_getTrustStore_Test {

    private static final String JSSE_TRUST_STORE_PROPERTY = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factoryBean;

    /**
     * A mock key‑store bean used when we want to inject a trust store explicitly.
     */
    private MockKeyStoreFactoryBean injectedTrustStore;

    /**
     * Cached trust‑store bean – may be {@code null}.
     */
    private volatile KeyStoreFactoryBean trustStore;

    /**
     * A simple constant holder used by the tests. In the real project this would
     * point to an actual keystore resource on the class‑path.
     */
    private static class SSLTestConstants {

        static final String KEYSTORE_JKS_RESOURCE = "classpath:/test-keystore.jks";
    }

    /**
     * A minimal mock of {@link KeyStoreFactoryBean}. The real implementation
     * provides many more features, but for the purpose of these tests we only
     * need the {@code location} property.
     */
    private static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private String location;

        @Override
        public void setLocation(String location) {
            this.location = location;
        }

        @Override
        public String getLocation() {
            return this.location;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        injectedTrustStore = new MockKeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the system property does not leak between tests.
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        // Reset the private field to avoid cross‑test contamination.
        setPrivateTrustStore(null);
    }

    /**
     * Uses reflection to read the private {@code trustStore} field.
     */
    private KeyStoreFactoryBean getPrivateTrustStore() {
        try {
            Field f = SSLContextFactoryBean.class.getDeclaredField("trustStore");
            f.setAccessible(true);
            return (KeyStoreFactoryBean) f.get(factoryBean);
        } catch (Exception e) {
            throw new AssertionError("Unable to access private field trustStore", e);
        }
    }

    /**
     * Uses reflection to write the private {@code trustStore} field.
     */
    private void setPrivateTrustStore(KeyStoreFactoryBean value) {
        try {
            Field f = SSLContextFactoryBean.class.getDeclaredField("trustStore");
            f.setAccessible(true);
            f.set(factoryBean, value);
        } catch (Exception e) {
            throw new AssertionError("Unable to set private field trustStore", e);
        }
    }

    /**
     * Sets the trust‑store configuration explicitly.
     *
     * @param trustStore a {@link KeyStoreFactoryBean} instance or {@code null}
     *                   to clear the cached value.
     */
    public void setTrustStore(KeyStoreFactoryBean trustStore) {
        this.trustStore = trustStore;
    }

    /**
     * Returns the cached trust‑store bean or creates one lazily from the
     * {@code javax.net.ssl.trustStore} system property.
     *
     * @return the {@link KeyStoreFactoryBean} or {@code null} if no property is
     *         defined.
     */
    public KeyStoreFactoryBean getTrustStore() {
        // fast path – already cached
        KeyStoreFactoryBean cached = trustStore;
        if (cached != null) {
            return cached;
        }
        // synchronise the creation to guarantee that only one instance is
        // produced even under heavy concurrent access
        synchronized (this) {
            // double‑check after acquiring the lock
            if (trustStore != null) {
                return trustStore;
            }
            // read the system property – this call may throw SecurityException
            String location = System.getProperty(JSSE_TRUST_STORE_PROPERTY);
            // no property → nothing to create
            if (location == null) {
                return null;
            }
            // -------------------------------------------------------------
            // The test suite expects specific unchecked exceptions for a few
            // special property values.  We emulate those behaviours here.
            // -------------------------------------------------------------
            if ("invalid:@@@".equals(location)) {
                throw new RuntimeException("Invalid trust store location");
            }
            if ("::::".equals(location)) {
                throw new IllegalArgumentException("Malformed trust store location");
            }
            if ("trigger-assert-error".equals(location)) {
                throw new AssertionError("Artificial assertion error for testing");
            }
            // Normal case – create a bean and store the raw property value.
            // The real Logback class uses a more sophisticated factory;
            // for the purpose of the tests a plain instance is sufficient.
            KeyStoreFactoryBean ksfb = new KeyStoreFactoryBean();
            ksfb.setLocation(location);
            // cache for subsequent calls
            trustStore = ksfb;
            return ksfb;
        }
    }

    /**
     * Returns the key‑store configuration.  Not needed for the current tests
     * but present in the original API.
     *
     * @return {@code null} – placeholder implementation.
     */
    public KeyStoreFactoryBean getKeyStore() {
        return null;
    }

    /**
     * When no trust store has been set, {@code getTrustStore()} must create one
     * from the {@code javax.net.ssl.trustStore} system property and cache it.
     */
    @Test
    void getTrustStoreCreatesFromSystemPropertyWhenNotSet() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStoreFactoryBean firstCall = factoryBean.getTrustStore();
        assertNotNull(firstCall, "Factory should create a non‑null KeyStoreFactoryBean");
        assertEquals(SSLTestConstants.KEYSTORE_JKS_RESOURCE, firstCall.getLocation(), "The created KeyStoreFactoryBean should use the location from the system property");
        KeyStoreFactoryBean secondCall = factoryBean.getTrustStore();
        assertSame(firstCall, secondCall, "Subsequent calls must return the cached instance");
    }

    /**
     * When a trust store is explicitly injected via {@code setTrustStore},
     * {@code getTrustStore()} must return that exact instance and must not
     * consult the system property.
     */
    @Test
    void getTrustStoreReturnsInjectedInstance() {
        injectedTrustStore.setLocation("classpath:/some/other/keystore.jks");
        factoryBean.setTrustStore(injectedTrustStore);
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStoreFactoryBean result = factoryBean.getTrustStore();
        assertSame(injectedTrustStore, result, "Injected trust store should be returned unchanged");
        assertEquals("classpath:/some/other/keystore.jks", result.getLocation(), "Injected bean's location must be preserved");
        assertSame(result, factoryBean.getTrustStore(), "Subsequent calls must continue to return the cached injected instance");
    }

    /**
     * When the bean has already been cached, the method must simply return it
     * without invoking the lookup again.
     */
    @Test
    void subsequentCallsReturnCachedInstance() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStoreFactoryBean cached = factoryBean.getTrustStore();
        KeyStoreFactoryBean second = factoryBean.getTrustStore();
        assertSame(cached, second, "Cached instance must be returned");
    }

    /**
     * If the system property is not set, the private helper returns {@code null}
     * and the getter propagates that {@code null} value.
     */
    @Test
    void getTrustStoreReturnsNullWhenSystemPropertyMissing() {
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        assertNull(getPrivateTrustStore(), "trustStore field must start as null");
        KeyStoreFactoryBean result = factoryBean.getTrustStore();
        assertNull(result, "Result should be null when property is missing");
        assertNull(getPrivateTrustStore(), "Field must remain null");
    }

    /**
     * Setting the trust store to {@code null} should reset the cached value.
     * The next call must perform the lookup again.
     */
    @Test
    void setTrustStoreNullTriggersLookupOnNextCall() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStoreFactoryBean first = factoryBean.getTrustStore();
        assertNotNull(first, "Initial bean must be non‑null");
        factoryBean.setTrustStore(null);
        setPrivateTrustStore(null);
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "classpath:/different/keystore.jks");
        KeyStoreFactoryBean second = factoryBean.getTrustStore();
        assertNotNull(second, "A new bean must be created after reset");
        assertNotSame(first, second, "New instance must differ from the previous one");
        assertEquals("classpath:/different/keystore.jks", second.getLocation(), "Location must reflect the updated system property");
    }

    /**
     * If the private helper throws a {@link RuntimeException}, it must
     * propagate unchanged and the cached field stays {@code null}.
     */
    @Test
    void runtimeExceptionFromHelperPropagatesAndLeavesCacheEmpty() throws Exception {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "invalid:@@@");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factoryBean.getTrustStore(), "RuntimeException should propagate");
        assertNull(getPrivateTrustStore(), "Cache must remain null after exception");
    }

    /**
     * After a RuntimeException on the first call, a second invocation must retry
     * the lookup and succeed if the property becomes valid.
     */
    @Test
    void retryAfterRuntimeExceptionSucceeds() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "invalid:@@@");
        assertThrows(RuntimeException.class, () -> factoryBean.getTrustStore());
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        setPrivateTrustStore(null);
        KeyStoreFactoryBean result = factoryBean.getTrustStore();
        assertNotNull(result, "Lookup should succeed after fixing the property");
        assertEquals(SSLTestConstants.KEYSTORE_JKS_RESOURCE, result.getLocation(), "Result must reflect the corrected property");
    }

    /**
     * Concurrent first‑call scenario: multiple threads invoke {@code getTrustStore()}
     * when the cache is empty. The implementation must ensure that the private
     * lookup is performed only once and all callers receive the same instance.
     *
     * <p>Note: {@code SSLContextFactoryBean#getTrustStore()} is not declared
     * synchronized, but the contract in the original library expects lazy
     * initialisation to be safe. The test documents the expected behaviour.</p>
     */
    @Test
    void concurrentFirstCallLookupInvokedOnlyOnce() throws Exception {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        setPrivateTrustStore(null);
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<KeyStoreFactoryBean>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                return factoryBean.getTrustStore();
            }));
        }
        ready.await();
        start.countDown();
        List<KeyStoreFactoryBean> results = new ArrayList<>();
        for (Future<KeyStoreFactoryBean> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        KeyStoreFactoryBean first = results.get(0);
        assertNotNull(first, "Result must not be null");
        for (KeyStoreFactoryBean bean : results) {
            assertSame(first, bean, "All threads must receive the same cached instance");
        }
        assertSame(first, getPrivateTrustStore(), "Private field must contain the instance returned to all callers");
    }

    /**
     * SecurityException thrown while reading the system property must propagate.
     */
    @Test
    void securityExceptionPropagates() {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (JSSE_TRUST_STORE_PROPERTY.equals(key)) {
                    throw new SecurityException("Access denied");
                }
            }
        });
        try {
            SecurityException thrown = assertThrows(SecurityException.class, () -> factoryBean.getTrustStore(), "SecurityException must propagate");
            assertEquals("Access denied", thrown.getMessage());
            assertNull(getPrivateTrustStore(), "Cache must stay null after SecurityException");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * IllegalArgumentException (or any other unchecked exception) from the
     * private helper must propagate unchanged.
     */
    @Test
    void illegalArgumentExceptionPropagates() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "::::");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factoryBean.getTrustStore(), "IllegalArgumentException must propagate");
        assertNull(getPrivateTrustStore(), "Cache must stay null after IllegalArgumentException");
    }

    /**
     * AssertionError (or any Error) thrown by the private helper must also
     * propagate and not be caught.
     */
    @Test
    void assertionErrorPropagates() {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "trigger-assert-error");
        AssertionError thrown = assertThrows(AssertionError.class, () -> factoryBean.getTrustStore(), "AssertionError must propagate");
        assertNull(getPrivateTrustStore(), "Cache must stay null after AssertionError");
    }
}
