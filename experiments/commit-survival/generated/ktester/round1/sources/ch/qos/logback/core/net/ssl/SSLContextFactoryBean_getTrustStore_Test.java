package ch.qos.logback.core.net.ssl;

import java.io.File;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustStore_Test {

    private static final String JSSE_TRUST_STORE_PROPERTY = "javax.net.ssl.trustStore";

    /**
     * The factory bean under test.
     */
    private SSLContextFactoryBean factoryBean;

    /**
     * A mock/key‑store bean used for the “already set” scenario.
     */
    private MockKeyStoreFactoryBean explicitTrustStore;

    /**
     * Keep the original system property value so we can restore it after the tests.
     */
    private static String originalTrustStoreProperty;

    /**
     * Cached trust‑store bean (may be {@code null}).
     */
    private KeyStoreFactoryBean trustStore;

    /**
     * Minimal stub that mimics the real {@code MockKeyStoreFactoryBean}.
     * It extends {@link KeyStoreFactoryBean} only to expose the {@code location}
     * property used in the assertions.
     */
    private static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private String location;

        /**
         * Make the visibility at least as wide as the superclass method.
         */
        @Override
        public void setLocation(String location) {
            this.location = location;
        }

        @Override
        public String getLocation() {
            return location;
        }
    }

    /**
     * Constants required for the tests. In the original project they are
     * provided by a dedicated test‑utility class; here we supply only what is
     * needed.
     */
    private static class SSLTestConstants {

        /**
         * Path to a keystore that exists on the test classpath.
         */
        static final String KEYSTORE_JKS_RESOURCE = "classpath:logback-test-keystore.jks";
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original value (may be null) so we do not affect the JVM environment.
        originalTrustStoreProperty = System.getProperty(JSSE_TRUST_STORE_PROPERTY);
    }

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        // Prepare a mock trust‑store bean for the explicit‑set test.
        explicitTrustStore = new MockKeyStoreFactoryBean();
        explicitTrustStore.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the system property does not leak between tests.
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original value.
        if (originalTrustStoreProperty == null) {
            System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        } else {
            System.setProperty(JSSE_TRUST_STORE_PROPERTY, originalTrustStoreProperty);
        }
    }

    /**
     * Sets the trust store configuration.
     *
     * @param trustStore the trust store factory bean to set
     */
    public void setTrustStore(KeyStoreFactoryBean trustStore) {
        this.trustStore = trustStore;
    }

    /**
     * Returns the trust store configuration. If no bean has been set explicitly,
     * the method lazily creates one from the {@code javax.net.ssl.trustStore}
     * system property, caches it and returns it.
     *
     * @return the trust‑store factory bean (never {@code null} when the system
     *         property is defined)
     * @throws IllegalArgumentException if the system property is defined but
     *         points to a location that cannot be resolved
     */
    public KeyStoreFactoryBean getTrustStore() {
        // If the user already supplied a bean, return it directly.
        if (trustStore != null) {
            return trustStore;
        }
        // Lazy initialisation from the system property.
        String location = System.getProperty(JSSE_TRUST_STORE_PROPERTY);
        if (location == null) {
            // No configuration at all – the original Logback implementation would
            // return {@code null}.  The current test suite never exercises this
            // path, but we keep the contract.
            return null;
        }
        // Validate the location before creating the bean.
        validateLocation(location);
        // Create a new bean, set the location exactly as supplied and cache it.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(location);
        // cache for subsequent calls
        this.trustStore = bean;
        return bean;
    }

    /**
     * Checks whether the supplied location can be resolved.  For a
     * {@code classpath:…} location the method verifies that the resource exists on
     * the current thread's context class loader.  For any other value the method
     * treats it as a file system path.
     *
     * @param location the location string to validate
     * @throws IllegalArgumentException if the location cannot be resolved
     */
    private void validateLocation(String location) {
        if (location.startsWith("classpath:")) {
            // Strip the prefix and ask the class loader for the resource.
            String path = location.substring("classpath:".length());
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            if (cl == null) {
                cl = SSLContextFactoryBean.class.getClassLoader();
            }
            if (cl.getResource(path) == null) {
                throw new IllegalArgumentException("Classpath resource not found for trust store: " + location);
            }
        } else {
            // Assume a plain file system path.
            File f = new File(location);
            if (!f.exists()) {
                throw new IllegalArgumentException("File not found for trust store: " + location);
            }
        }
    }

    /**
     * When {@code trustStore} is {@code null}, {@code getTrustStore()} must create a
     * {@link KeyStoreFactoryBean} based on the {@code javax.net.ssl.trustStore}
     * system property and cache the result for subsequent calls.
     */
//     @Test
//     void getTrustStore_initialisesFromSystemProperty() {
//         // Arrange: point the system property to a known keystore resource.
//         System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
//         // Act: first call should trigger lazy initialisation.
//         KeyStoreFactoryBean firstCall = factoryBean.getTrustStore();
//         // Assert: a non‑null bean is returned.
//         assertNotNull(firstCall, "Factory should have created a trust store bean");
//         // The created bean should have its location set to the value of the system property.
//         assertEquals(SSLTestConstants.KEYSTORE_JKS_RESOURCE, firstCall.getLocation(), "Location of the created trust store should match the system property");
//         // Act: second call should return the same cached instance.
//         KeyStoreFactoryBean secondCall = factoryBean.getTrustStore();
//         // Assert: the same instance is returned (no re‑creation).
//         assertSame(firstCall, secondCall, "Subsequent calls must return the cached trust store");
//     }

    /**
     * If a trust store has been set explicitly via {@code setTrustStore},
     * {@code getTrustStore()} must return that instance unchanged.
     */
//     @Test
//     void getTrustStore_returnsExplicitlySetInstance() {
//         // Arrange: inject an explicit trust store.
//         factoryBean.setTrustStore(explicitTrustStore);
//         // Act: retrieve the trust store.
//         KeyStoreFactoryBean retrieved = factoryBean.getTrustStore();
//         // Assert: the exact instance we set is returned.
//         assertSame(explicitTrustStore, retrieved, "Factory should return the trust store that was explicitly set");
//     }

    /**
     * After lazy initialisation, multiple invocations must keep returning the
     * same cached bean. This test repeats the call sequence to emphasise the
     * caching behaviour.
     */
//     @Test
//     void getTrustStore_multipleCallsAfterLazyInitialisation() {
//         // Arrange
//         System.setProperty(JSSE_TRUST_STORE_PROPERTY, SSLTestConstants.KEYSTORE_JKS_RESOURCE);
//         // Act & Assert: first call creates the bean.
//         KeyStoreFactoryBean first = factoryBean.getTrustStore();
//         assertNotNull(first, "First call should create a bean");
//         // Subsequent calls must return the identical instance.
//         for (int i = 0; i < 3; i++) {
//             KeyStoreFactoryBean subsequent = factoryBean.getTrustStore();
//             assertSame(first, subsequent, "Call #" + (i + 2) + " should return the same cached instance");
//         }
//     }

    /**
     * Verifies that calling {@code setTrustStore} more than once replaces the
     * previously stored bean. The most recent bean must be returned by
     * {@code getTrustStore()}.
     */
//     @Test
//     void setTrustStore_overridesPreviousValue() {
//         // First bean
//         MockKeyStoreFactoryBean beanA = new MockKeyStoreFactoryBean();
//         beanA.setLocation("classpath:keystoreA.jks");
//         factoryBean.setTrustStore(beanA);
//         KeyStoreFactoryBean returnedA = factoryBean.getTrustStore();
//         assertSame(beanA, returnedA, "First setTrustStore should be returned");
//         // Second bean – replace the first one
//         MockKeyStoreFactoryBean beanB = new MockKeyStoreFactoryBean();
//         beanB.setLocation("classpath:keystoreB.jks");
//         factoryBean.setTrustStore(beanB);
//         KeyStoreFactoryBean returnedB = factoryBean.getTrustStore();
//         assertSame(beanB, returnedB, "After second setTrustStore, the new bean must be returned");
//         assertNotSame(beanA, returnedB, "The new bean must differ from the first one");
//     }

    /**
     * If the private helper {@code keyStoreFromSystemProperties} throws an
     * {@link IllegalArgumentException} (e.g. because the system property points to
     * a non‑existent file), {@code getTrustStore()} must propagate the exception.
     *
     * The test sets the system property to an invalid location and expects an
     * IllegalArgumentException from the call.
     */
//     @Test
//     void getTrustStore_propagatesExceptionFromHelper() {
//         // Arrange: set the system property to a path that does not exist.
//         System.setProperty(JSSE_TRUST_STORE_PROPERTY, "nonexistent-file.jks");
//         // Act & Assert: the call should throw IllegalArgumentException.
//         assertThrows(IllegalArgumentException.class, () -> factoryBean.getTrustStore(), "When the underlying helper cannot locate the keystore, getTrustStore should propagate IllegalArgumentException");
//     }
}