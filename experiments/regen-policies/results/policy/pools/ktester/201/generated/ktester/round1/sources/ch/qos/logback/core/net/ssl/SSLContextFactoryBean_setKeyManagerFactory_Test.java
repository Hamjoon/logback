package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setKeyManagerFactory_Test {

    /**
     * Instance under test.
     */
    private SSLContextFactoryBean factoryBean;

    /**
     * Mocked dependency that will be injected via the setter.
     */
//     @Mock
    private KeyManagerFactoryFactoryBean mockKeyManagerFactoryFactoryBean;

    /**
     * The key‑manager‑factory bean supplied via {@link #setKeyManagerFactory}.
     * It may be {@code null} if the caller explicitly set a {@code null}
     * reference.
     */
    private KeyManagerFactoryFactoryBean keyManagerFactory;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean before each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple setter test.
        factoryBean = null;
    }

    /**
     * Provides the different inputs for the {@code setKeyManagerFactory} tests.
     *
     * @return a stream of arguments: the bean to set (may be {@code null})
     *         and a description used only for readability.
     */
//     private static Stream<Arguments> provideKeyManagerFactoryValues() {
//         return Stream.of(Arguments.of(new KeyManagerFactoryFactoryBean(), "non‑null bean"), Arguments.of(null, "null"));
//     }

    /**
     * Sets the key manager factory configuration.
     *
     * @param keyManagerFactory the key manager factory bean to set; may be {@code null}
     */
    public void setKeyManagerFactory(KeyManagerFactoryFactoryBean keyManagerFactory) {
        this.keyManagerFactory = keyManagerFactory;
    }

    /**
     * Returns the key manager factory configuration that was set via
     * {@link #setKeyManagerFactory}.  If no value has been set, {@code null}
     * is returned – this matches the expectations of the unit tests.
     *
     * @return the previously supplied {@link KeyManagerFactoryFactoryBean},
     *         or {@code null} if none was set
     */
    public KeyManagerFactoryFactoryBean getKeyManagerFactory() {
        return this.keyManagerFactory;
    }

    /**
     * Verify that {@code setKeyManagerFactory} stores the supplied bean and that
     * {@code getKeyManagerFactory} returns the same instance.
     */
//     @Test
//     void setKeyManagerFactory_assignsBeanCorrectly() {
//         // WHEN: the setter is invoked
//         factoryBean.setKeyManagerFactory(mockKeyManagerFactoryFactoryBean);
//         // THEN: the getter should return the exact same instance
//         assertSame(mockKeyManagerFactoryFactoryBean, factoryBean.getKeyManagerFactory(), "The KeyManagerFactoryFactoryBean set via the setter should be returned by the getter.");
//     }

    /**
     * Parameterized test that checks whether {@link SSLContextFactoryBean#setKeyManagerFactory}
     * stores the supplied bean (or {@code null}) and that the getter returns the exact same reference.
     *
     * @param keyManagerFactory the bean (or {@code null}) to pass to the setter
     * @param description       a human‑readable description of the test case
     */
//     @ParameterizedTest(name = "[{index}] setKeyManagerFactory with {1}")
//     @MethodSource("provideKeyManagerFactoryValues")
//     void setKeyManagerFactory_storesProvidedInstanceCorrectly(KeyManagerFactoryFactoryBean keyManagerFactory, String description) {
//         // WHEN: invoke the setter with the supplied argument.
//         factoryBean.setKeyManagerFactory(keyManagerFactory);
//         // THEN: the getter must return the *exact* same reference (including null).
//         assertSame(keyManagerFactory, factoryBean.getKeyManagerFactory(), () -> "Getter should return the same instance that was set (" + description + ").");
//     }
}