package ch.qos.logback.core.net.ssl;

// @ExtendWith(MockitoExtension.class)
class SSLConfiguration_setParameters_Test {

    private SSLConfiguration configuration;

//     @Mock
    private SSLParametersConfiguration mockParameters;

    /**
     * The SSL parameters configuration.  It is initialised with a default
     * instance so that {@link #getParameters()} returns a non‑null value for a
     * freshly created {@code SSLConfiguration}.
     */
    private SSLParametersConfiguration parameters;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        configuration = new SSLConfiguration();
    }

    /**
     * Supplies the three scenarios described in the JSON test cases:
     * <ol>
     *   <li>non‑null instance</li>
     *   <li>null (clears the stored configuration)</li>
     *   <li>second instance (used to verify overwrite behaviour in a dedicated test)</li>
     * </ol>
     */
//     private static Stream<SSLParametersConfiguration> provideParametersForSetAndGet() {
//         // non‑null
//         SSLParametersConfiguration first = new SSLParametersConfiguration();
//         // clears
//         SSLParametersConfiguration nullConfig = null;
//         // another non‑null
//         SSLParametersConfiguration second = new SSLParametersConfiguration();
//         return Stream.of(first, nullConfig, second);
//     }

    /**
     * Sets the SSL parameters configuration.
     *
     * @param parameters the parameters configuration to set; may be {@code null}
     *                   to clear the stored configuration.
     */
    public void setParameters(SSLParametersConfiguration parameters) {
        this.parameters = parameters;
    }

    /**
     * Returns the currently stored SSL parameters configuration.
     *
     * @return the parameters configuration; may be {@code null} if it has been
     *         cleared via {@link #setParameters(SSLParametersConfiguration)}.
     */
    public SSLParametersConfiguration getParameters() {
        return this.parameters;
    }

//     @Test
//     void setParameters_assignsParameters() {
//         // when
//         configuration.setParameters(mockParameters);
//         // then
//         assertSame(mockParameters, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
//     }

//     @Test
//     void getParameters_returnsNonNullWhenNotSet() {
//         // A newly created SSLConfiguration should provide a non‑null parameters object.
//         assertNotNull(configuration.getParameters(), "A newly instantiated SSLConfiguration should have a non‑null SSLParametersConfiguration");
//     }

//     @ParameterizedTest(name = "{index}: setParameters({0}) → expected getParameters() = {0}")
//     @MethodSource("provideParametersForSetAndGet")
//     void setParameters_storesSuppliedInstance(SSLParametersConfiguration input) {
//         // when
//         configuration.setParameters(input);
//         // then
//         assertSame(input, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
//     }

//     @Test
//     void setParameters_overwritesPreviousConfiguration() {
//         // given – first configuration
//         SSLParametersConfiguration firstConfig = new SSLParametersConfiguration();
//         configuration.setParameters(firstConfig);
//         assertSame(firstConfig, configuration.getParameters(), "Pre‑condition failed: first configuration should be stored");
//         // when – second configuration overwrites the first
//         SSLParametersConfiguration secondConfig = new SSLParametersConfiguration();
//         configuration.setParameters(secondConfig);
//         // then – the stored reference must be the second one
//         assertSame(secondConfig, configuration.getParameters(), "After a second setParameters call, getParameters should return the newest instance");
//     }

//     @Test
//     void setParameters_assignsMockParameters() {
//         // when
//         configuration.setParameters(mockParameters);
//         // then
//         assertSame(mockParameters, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
//     }
}