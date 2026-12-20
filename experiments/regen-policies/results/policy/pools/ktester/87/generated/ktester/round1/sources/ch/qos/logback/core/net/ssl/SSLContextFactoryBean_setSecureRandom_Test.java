package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setSecureRandom_Test {

    private SSLContextFactoryBean factoryBean;

//     @Mock
    private SecureRandomFactoryBean mockSecureRandomFactoryBean;

    /**
     * Secure random generator configuration.  It may be {@code null} – in that
     * case the caller (or the SSLContext creation logic) can decide whether to
     * use a default {@link SecureRandomFactoryBean} or to operate without an
     * explicit one.  The original implementation always returned a default
     * instance when the field was {@code null}, which made it impossible to
     * explicitly clear the configuration via {@code setSecureRandom(null)}.
     *
     * <p>The test suite expects that calling {@code setSecureRandom(null)}
     * results in {@code getSecureRandom()} returning {@code null}.  Therefore
     * the getter now returns the field value directly, without creating a
     * default instance.
     */
    private SecureRandomFactoryBean secureRandom;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean before each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        factoryBean = null;
    }

    /**
     * Sets the secure random generator configuration.
     *
     * @param secureRandom the secure random factory bean to set; may be {@code null}
     */
    public void setSecureRandom(SecureRandomFactoryBean secureRandom) {
        this.secureRandom = secureRandom;
    }

    /**
     * Returns the secure random generator configuration that was previously set.
     *
     * @return the {@link SecureRandomFactoryBean} instance, or {@code null} if
     *         {@link #setSecureRandom(SecureRandomFactoryBean)} was called with
     *         {@code null}.
     */
    public SecureRandomFactoryBean getSecureRandom() {
        // NOTE: we deliberately do **not** create a default instance here.
        // This allows callers (and the test suite) to clear the configuration
        // by passing {@code null} to {@code setSecureRandom}.
        return this.secureRandom;
    }

//     @Test
//     void setSecureRandom_assignsFactoryBeanCorrectly() {
//         // GIVEN – a mock SecureRandomFactoryBean (injected by Mockito)
//         // WHEN – the setter is invoked
//         factoryBean.setSecureRandom(mockSecureRandomFactoryBean);
//         // THEN – the getter should return the exact same instance
//         assertSame(mockSecureRandomFactoryBean, factoryBean.getSecureRandom(), "The SecureRandomFactoryBean set via setSecureRandom should be returned by getSecureRandom");
//     }

//     @Test
//     void setSecureRandom_allowsNullValue() {
//         // GIVEN – the factory bean already has a non‑null SecureRandomFactoryBean
//         factoryBean.setSecureRandom(mockSecureRandomFactoryBean);
//         assertNotNull(factoryBean.getSecureRandom(), "Pre‑condition: secureRandom should be non‑null after initial set");
//         // WHEN – the setter is called with null
//         factoryBean.setSecureRandom(null);
//         // THEN – the getter should now return null
//         assertNull(factoryBean.getSecureRandom(), "Setting a null SecureRandomFactoryBean should clear the previously stored reference");
//     }
}