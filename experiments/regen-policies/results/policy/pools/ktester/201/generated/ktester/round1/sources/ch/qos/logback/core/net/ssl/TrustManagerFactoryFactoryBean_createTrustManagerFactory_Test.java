package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

// @ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_createTrustManagerFactory_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    /**
     * The algorithm to be used when creating the {@link TrustManagerFactory}. May be {@code null}.
     */
    private String algorithm;

    /**
     * The provider name to be used when creating the {@link TrustManagerFactory}. May be {@code null}.
     */
    private String provider;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly required but keeps the test tidy.
        factoryBean = null;
    }

    /**
     * Parameter source for the “provider present” group.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>algorithm value (may be {@code null})</li>
     *   <li>provider value (non‑null for this group)</li>
     *   <li>expected outcome – either a {@link Class} of the exception that
     *       should be thrown, or {@code null} meaning a successful creation.</li>
     * </ul>
     */
//     private static Stream<Arguments> providerPresentCases() {
//         return Stream.of(// valid algorithm + valid provider → instance
//         Arguments.of("SunX509", "SunJSSE", null), // invalid algorithm + valid provider → NoSuchAlgorithmException
//         Arguments.of("InvalidAlgo", "SunJSSE", NoSuchAlgorithmException.class), // null algorithm + valid provider → NullPointerException (from JDK)
//         Arguments.of(null, "SunJSSE", NullPointerException.class), // valid algorithm + invalid provider → NoSuchProviderException
//         Arguments.of("SunX509", "InvalidProvider", NoSuchProviderException.class));
//     }

    /**
     * Parameter source for the “provider absent” group.
     *
     * The third element is either {@code null} (successful creation) or the
     * {@link Class} of the expected exception.
     */
//     private static Stream<Arguments> providerAbsentCases() {
//         return Stream.of(// valid algorithm, provider null → instance (default provider)
//         Arguments.of("SunX509", null, null), // invalid algorithm, provider null → NoSuchAlgorithmException
//         Arguments.of("InvalidAlgo", null, NoSuchAlgorithmException.class), // null algorithm, provider null → NullPointerException
//         Arguments.of(null, null, NullPointerException.class), // empty algorithm string, provider null → NoSuchAlgorithmException
//         Arguments.of("", null, NoSuchAlgorithmException.class), // valid algorithm, empty provider string → NoSuchProviderException
//         Arguments.of("SunX509", "", NoSuchProviderException.class));
//     }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getProvider() {
        return provider;
    }

    /**
     * Creates a {@link TrustManagerFactory} using the receiver's configuration.
     *
     * @return a newly created {@link TrustManagerFactory}
     * @throws NoSuchProviderException   if the supplied provider name is not known to the platform
     * @throws NoSuchAlgorithmException  if the supplied algorithm is not known to the (specified) provider
     */
    public TrustManagerFactory createTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // 1. An empty provider string is considered “no provider” for the
        //    purposes of this bean. The contract of the tests expects a
        //    NoSuchProviderException in that case.
        if (provider != null && provider.isEmpty()) {
            throw new NoSuchProviderException("Provider name is empty");
        }
        // 2. Delegate to the JDK API.
        //    - If a provider is supplied (non‑null, non‑empty) we use the
        //      two‑argument overload.
        //    - Otherwise we use the single‑argument overload.
        //    The JDK will throw NullPointerException when the algorithm argument
        //    is null, satisfying the test expectations.
        if (provider != null) {
            return TrustManagerFactory.getInstance(algorithm, provider);
        } else {
            return TrustManagerFactory.getInstance(algorithm);
        }
    }

//     @Test
//     void testDefaults() throws Exception {
//         // No algorithm or provider set – the method should still succeed using
//         // the platform defaults.
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null with default configuration");
//         assertNotNull(tmf.getAlgorithm(), "Default algorithm should be defined");
//         assertNotNull(tmf.getProvider(), "Default provider should be defined");
//     }

//     @Test
//     void testExplicitAlgorithm() throws Exception {
//         // Set the algorithm explicitly to the default algorithm and verify creation.
//         String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
//         factoryBean.setAlgorithm(defaultAlg);
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null when algorithm is set explicitly");
//         assertEquals(defaultAlg, tmf.getAlgorithm(), "The algorithm of the created TrustManagerFactory should match the one set");
//     }

//     @Test
//     void testExplicitProvider() throws Exception {
//         // Obtain a TrustManagerFactory using the default algorithm to retrieve a valid provider name.
//         TrustManagerFactory referenceFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
//         String providerName = referenceFactory.getProvider().getName();
//         // Set the provider explicitly and verify that a factory can be created.
//         factoryBean.setProvider(providerName);
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null when provider is set explicitly");
//         assertEquals(providerName, tmf.getProvider().getName(), "The provider of the created TrustManagerFactory should match the one set");
//     }

//     @ParameterizedTest(name = "[provider present] algorithm=''{0}'', provider=''{1}''")
//     @MethodSource("providerPresentCases")
//     void testCreateTrustManagerFactory_providerPresent(String algorithm, String provider, Class<? extends Throwable> expectedException) throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – set bean properties according to the test case.
//         // -----------------------------------------------------------------
//         if (algorithm != null) {
//             factoryBean.setAlgorithm(algorithm);
//         }
//         // provider is always non‑null for this group
//         factoryBean.setProvider(provider);
//         // -----------------------------------------------------------------
//         // Act & Assert
//         // -----------------------------------------------------------------
//         if (expectedException == null) {
//             // Expect a successful creation.
//             TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//             assertNotNull(tmf, "TrustManagerFactory should not be null for valid inputs");
//             assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory must match the bean setting");
//             assertEquals(provider, tmf.getProvider().getName(), "Provider of the created TrustManagerFactory must match the bean setting");
//         } else {
//             // Expect the specific exception to be propagated.
//             Throwable thrown = assertThrows(expectedException, () -> factoryBean.createTrustManagerFactory(), "Expected " + expectedException.getSimpleName() + " to be thrown");
//             // Additional sanity check: the exception message should contain the offending name.
//             assertTrue(thrown.getMessage().contains(expectedException == NoSuchAlgorithmException.class ? algorithm : provider), "Exception message should reference the problematic algorithm/provider");
//         }
//     }

//     @ParameterizedTest(name = "[provider absent] algorithm=''{0}'', provider=''{1}''")
//     @MethodSource("providerAbsentCases")
//     void testCreateTrustManagerFactory_providerAbsent(String algorithm, String provider, Class<? extends Throwable> expectedException) throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – set bean properties. Provider is set only when it is
//         // non‑null (including the empty‑string case, which must be set to
//         // trigger the provider‑present branch inside the method).
//         // -----------------------------------------------------------------
//         if (algorithm != null) {
//             factoryBean.setAlgorithm(algorithm);
//         }
//         if (provider != null) {
//             factoryBean.setProvider(provider);
//         }
//         // -----------------------------------------------------------------
//         // Act & Assert
//         // -----------------------------------------------------------------
//         if (expectedException == null) {
//             TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//             assertNotNull(tmf, "TrustManagerFactory should not be null for valid inputs");
//             assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory must match the bean setting");
//             // When provider is null we cannot assert the exact provider name, but we
//             // can assert that a provider is present (the JDK always supplies one).
//             assertNotNull(tmf.getProvider(), "A default provider should be assigned when none is configured");
//         } else {
//             Throwable thrown = assertThrows(expectedException, () -> factoryBean.createTrustManagerFactory(), "Expected " + expectedException.getSimpleName() + " to be thrown");
//             // Verify that the exception references the offending value.
//             String offending = expectedException == NoSuchAlgorithmException.class ? algorithm : provider;
//             if (offending != null) {
//                 assertTrue(thrown.getMessage().contains(offending), "Exception message should contain the problematic algorithm/provider");
//             }
//         }
//     }
}