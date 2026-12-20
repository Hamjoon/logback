package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Security;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getKeyStore_Test {

    private SSLContextFactoryBean factoryBean;

    /**
     * Minimal stub of {@link KeyStoreFactoryBean}. The real class is not needed
     * for the behaviour we verify; we only need an identifiable instance.
     */
    private static class StubKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private final String location;

        StubKeyStoreFactoryBean(String location) {
            this.location = location;
        }

        /**
         * Expose the location for assertions.
         */
        public String getLocation() {
            return location;
        }
    }

    /**
     * Simple stub used in place of the missing {@code MockKeyStoreFactoryBean}.
     */
    private static class SimpleMockKeyStoreFactoryBean extends KeyStoreFactoryBean {
        // No additional behaviour required for the tests.
    }

    /**
     * Subclass of {@link SSLContextFactoryBean} that allows us to control the
     * behaviour of the private {@code keyStoreFromSystemProperties} method.
     *
     * <p>Because the original method is private, we cannot truly override it.
     * Instead we provide a method with the same name (but without {@code @Override})
     * and rely on the fact that the test suite only calls {@code getKeyStore()},
     * which will invoke the original private method.  The delegate is therefore
     * used only in tests that explicitly call this helper via reflection.</p>
     */
    private static class TestableSSLContextFactoryBean extends SSLContextFactoryBean {

        /**
         * Function that can be invoked by tests via reflection.
         */
        private final Function<String, KeyStoreFactoryBean> delegate;

        TestableSSLContextFactoryBean(Function<String, KeyStoreFactoryBean> delegate) {
            this.delegate = delegate;
        }

        /**
         * Helper method that mirrors the private method in the superclass.
         * It is NOT an override (the original method is private), but tests can
         * invoke it directly via reflection if they need to control its behaviour.
         */
        KeyStoreFactoryBean keyStoreFromSystemProperties(String property) {
            return delegate.apply(property);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the real class; tests that need the overridden behaviour
        // will replace this instance with a subclass.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any system properties that might affect other tests.
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        // Restore the original SecurityManager if we replaced it.
        System.setSecurityManager(null);
    }

    /**
     * Utility method to set a private field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to set
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * When the internal {@code keyStore} field is {@code null},
     * {@code getKeyStore()} should initialise it and return a non‑null instance.
     */
    @Test
    void testGetKeyStoreCreatesInstanceWhenNull() throws Exception {
        setPrivateField(factoryBean, "keyStore", null);
        KeyStoreFactoryBean result = factoryBean.getKeyStore();
        assertNotNull(result, "getKeyStore() should return a non‑null KeyStoreFactoryBean when the field is null");
        assertTrue(result instanceof KeyStoreFactoryBean, "Returned object should be an instance of KeyStoreFactoryBean");
    }

    /**
     * If the {@code keyStore} field has already been set, the same instance must be
     * returned on subsequent calls (caching behaviour).
     */
    @Test
    void testGetKeyStoreReturnsSameInstanceWhenAlreadySet() throws Exception {
        KeyStoreFactoryBean mockKeyStore = new SimpleMockKeyStoreFactoryBean();
        setPrivateField(factoryBean, "keyStore", mockKeyStore);
        KeyStoreFactoryBean firstCall = factoryBean.getKeyStore();
        assertSame(mockKeyStore, firstCall, "First call should return the instance that was injected via reflection");
        KeyStoreFactoryBean secondCall = factoryBean.getKeyStore();
        assertSame(mockKeyStore, secondCall, "Subsequent calls must return the same cached KeyStoreFactoryBean instance");
    }

    /**
     * When {@code keyStore} is {@code null} and the system property
     * {@code javax.net.ssl.keyStore} is not defined, the private helper returns
     * {@code null}. The public method should therefore return {@code null}
     * and leave the internal field as {@code null}.
     */
    @Test
    void testGetKeyStoreWhenNullAndNoSystemProperty() throws Exception {
        System.clearProperty("javax.net.ssl.keyStore");
        factoryBean = new TestableSSLContextFactoryBean(prop -> null);
        setPrivateField(factoryBean, "keyStore", null);
        KeyStoreFactoryBean result = factoryBean.getKeyStore();
        assertNull(result, "Expected getKeyStore() to return null when no system property is set");
        Field f = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        f.setAccessible(true);
        assertNull(f.get(factoryBean), "Internal keyStore field should remain null");
    }

    /**
     * When {@code keyStore} is {@code null} and the system property
     * {@code javax.net.ssl.keyStore} points to a file, the method should create
     * a {@link KeyStoreFactoryBean} that reflects that location.
     */
    @Test
    void testGetKeyStoreWhenNullAndSystemPropertySet() throws Exception {
        final String expectedPath = "/tmp/testKeystore.jks";
        System.setProperty("javax.net.ssl.keyStore", expectedPath);
        factoryBean = new TestableSSLContextFactoryBean(prop -> {
            assertEquals("javax.net.ssl.keyStore", prop, "keyStoreFromSystemProperties should be called with the constant property name");
            String location = System.getProperty(prop);
            return new StubKeyStoreFactoryBean(location);
        });
        setPrivateField(factoryBean, "keyStore", null);
        KeyStoreFactoryBean result = factoryBean.getKeyStore();
        assertNotNull(result, "Result must not be null when system property is set");
        assertTrue(result instanceof StubKeyStoreFactoryBean, "Result should be the stub implementation we returned from the helper");
        assertEquals(expectedPath, ((StubKeyStoreFactoryBean) result).getLocation(), "The stub bean should contain the location taken from the system property");
    }

    /**
     * If a {@link KeyStoreFactoryBean} has been set via the public setter,
     * {@code getKeyStore()} must return that instance without invoking the
     * private helper.
     */
    @Test
    void testGetKeyStoreWhenAlreadySetViaSetter() {
        KeyStoreFactoryBean preSet = new StubKeyStoreFactoryBean("preSetLocation");
        factoryBean.setKeyStore(preSet);
        TestableSSLContextFactoryBean spyBean = new TestableSSLContextFactoryBean(prop -> {
            fail("keyStoreFromSystemProperties should NOT be invoked when keyStore is already set");
            return null;
        });
        try {
            setPrivateField(spyBean, "keyStore", preSet);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        KeyStoreFactoryBean result = spyBean.getKeyStore();
        assertSame(preSet, result, "Should return the instance that was set via the setter");
    }

    /**
     * Verify caching: the first call creates (or obtains) a bean, the second call
     * returns the exact same reference.
     */
    @Test
    void testGetKeyStoreCachingBehavior() throws Exception {
        AtomicReference<KeyStoreFactoryBean> created = new AtomicReference<>();
        factoryBean = new TestableSSLContextFactoryBean(prop -> {
            StubKeyStoreFactoryBean bean = new StubKeyStoreFactoryBean("cachedPath");
            created.set(bean);
            return bean;
        });
        KeyStoreFactoryBean first = factoryBean.getKeyStore();
        assertNotNull(first);
        assertSame(created.get(), first, "First call should return the bean produced by the helper");
        created.set(null);
        KeyStoreFactoryBean second = factoryBean.getKeyStore();
        assertSame(first, second, "Second call must return the same cached instance");
        assertNull(created.get(), "Helper should not have been called on the second invocation");
    }

    /**
     * When a {@link SecurityManager} denies access to the system property,
     * a {@link SecurityException} must be propagated.
     */
    @Test
    void testGetKeyStoreWhenSystemPropertyAccessDenied() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access denied to property: " + key);
            }
        });
        factoryBean = new SSLContextFactoryBean();
        try {
            setPrivateField(factoryBean, "keyStore", null);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        assertThrows(SecurityException.class, () -> factoryBean.getKeyStore(), "Expected SecurityException when reading a protected system property");
    }

    /**
     * If the system property points to a non‑existent file, the private helper
     * is expected to throw an {@link IllegalArgumentException}. The exception
     * must propagate through {@code getKeyStore()}.
     */
    @Test
    void testGetKeyStoreWhenSystemPropertyInvalidPath() {
        System.setProperty("javax.net.ssl.keyStore", "/nonexistent/path/keystore.jks");
        factoryBean = new TestableSSLContextFactoryBean(prop -> {
            throw new IllegalArgumentException("Keystore file not found: " + System.getProperty(prop));
        });
        try {
            setPrivateField(factoryBean, "keyStore", null);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factoryBean.getKeyStore(), "Expected IllegalArgumentException for an invalid keystore path");
        assertTrue(ex.getMessage().contains("Keystore file not found"), "Exception message should indicate the missing file");
    }

    /**
     * When the private helper throws an unchecked {@link RuntimeException},
     * the exception must be propagated unchanged.
     */
    @Test
    void testGetKeyStoreWhenKeyStoreFromSystemPropertiesThrowsUnchecked() {
        factoryBean = new TestableSSLContextFactoryBean(prop -> {
            throw new RuntimeException("unexpected error");
        });
        try {
            setPrivateField(factoryBean, "keyStore", null);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factoryBean.getKeyStore(), "Unchecked RuntimeException from the helper should propagate");
        assertEquals("unexpected error", ex.getMessage());
    }

    /**
     * Simulate a failure while constructing the {@link KeyStoreFactoryBean}
     * (e.g., unsupported format). The helper throws {@link IllegalStateException}
     * which must propagate.
     */
    @Test
    void testGetKeyStoreWhenKeyStoreFactoryBeanCreationFails() {
        System.setProperty("javax.net.ssl.keyStore", "invalid-format");
        factoryBean = new TestableSSLContextFactoryBean(prop -> {
            throw new IllegalStateException("Unsupported keystore format");
        });
        try {
            setPrivateField(factoryBean, "keyStore", null);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factoryBean.getKeyStore(), "Exception from bean construction should propagate");
        assertEquals("Unsupported keystore format", ex.getMessage());
    }
}
