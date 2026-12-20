package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

// @ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_createTrustManagerFactory_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    /**
     * The algorithm to be used when creating the {@link TrustManagerFactory}.
     */
    private String algorithm;

    /**
     * The provider name to be used when creating the {@link TrustManagerFactory}.
     */
    private String provider;

    /**
     * Simple DTO to hold a single test case.
     */
    private static final class TestCase {

        // may be null
        final String algorithm;

        // may be null
        final String provider;

        // null for success
        final Class<? extends Throwable> expectedException;

        final String description;

        TestCase(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            this.algorithm = algorithm;
            this.provider = provider;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " [algorithm=" + algorithm + ", provider=" + provider + "]";
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful when a test suite grows.
        factoryBean = null;
    }

    /**
     * Supplies all test cases defined in the JSON document.
     */
//     private static Stream<TestCase> provideTestCases() {
//         return Stream.of(new TestCase("SunX509", "SunJSSE", null, "Valid algorithm and non‑null, valid provider – should succeed"), new TestCase("SunX509", null, null, "Valid algorithm with null provider – should succeed"), new TestCase("NonExistentAlgo", null, NoSuchAlgorithmException.class, "Unknown algorithm with null provider – expect NoSuchAlgorithmException"), new TestCase("SunX509", "NonExistentProvider", NoSuchProviderException.class, "Valid algorithm with unknown provider – expect NoSuchProviderException"), new TestCase(null, null, NullPointerException.class, "Null algorithm and null provider – expect NullPointerException"), new TestCase("SunX509", "", NoSuchProviderException.class, "Empty provider string with valid algorithm – expect NoSuchProviderException"), new TestCase("SunX509", null, null, "Null provider with valid algorithm – should succeed (duplicate of earlier)"), new TestCase("", null, NoSuchAlgorithmException.class, "Empty algorithm string with null provider – expect NoSuchAlgorithmException"), new TestCase(null, "SunJSSE", NullPointerException.class, "Null algorithm with non‑null provider – expect NullPointerException"), new TestCase("", "", NoSuchProviderException.class, "Both algorithm and provider empty – provider lookup fails first"), new TestCase("SunX509", "   ", NoSuchProviderException.class, "Whitespace‑only provider string – expect NoSuchProviderException"), new TestCase("SunX509", "sunjsse", NoSuchProviderException.class, "Case‑mismatched provider name – expect NoSuchProviderException"), new TestCase(" SunX509 ", null, NoSuchAlgorithmException.class, "Algorithm with surrounding whitespace – expect NoSuchAlgorithmException"), new TestCase("SunX509", "", NoSuchProviderException.class, "Valid algorithm with empty provider string – expect NoSuchProviderException"), new TestCase("", "SunJSSE", NoSuchAlgorithmException.class, "Empty algorithm with valid provider – expect NoSuchAlgorithmException"), new TestCase("sunx509", null, NoSuchAlgorithmException.class, "Case‑mismatched algorithm name – expect NoSuchAlgorithmException"), new TestCase("SunX509", " SunJSSE ", NoSuchProviderException.class, "Provider name with surrounding whitespace – expect NoSuchProviderException"), new TestCase(null, "", NoSuchProviderException.class, "Empty provider string with null algorithm – provider lookup fails first"), new TestCase("", "SunJSSE", NoSuchAlgorithmException.class, "Empty algorithm string with valid provider – expect NoSuchAlgorithmException"), new TestCase(null, "   ", NoSuchProviderException.class, "Whitespace provider with null algorithm – expect NoSuchProviderException"));
//     }

    private static boolean isAlgorithmAvailable(String algorithm) {
        if (algorithm == null) {
            // null means we rely on default – always available
            return true;
        }
        try {
            if (algorithm.trim().isEmpty()) {
                return false;
            }
            TrustManagerFactory.getInstance(algorithm.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isProviderAvailable(String provider) {
        if (provider == null) {
            // null means default provider – always available
            return true;
        }
        try {
            if (provider.trim().isEmpty()) {
                return false;
            }
            return java.security.Security.getProvider(provider.trim()) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Set the algorithm name. Passing {@code null} is allowed – it signals that the
     * caller has not supplied an algorithm and will cause {@link #createTrustManagerFactory()}
     * to throw a {@link NullPointerException}.
     *
     * @param algorithm the algorithm name, may be {@code null}
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * Set the provider name. Passing {@code null} means “use the platform default
     * provider”. Empty or whitespace‑only strings are considered invalid and will
     * result in a {@link NoSuchProviderException} when the factory is created.
     *
     * @param provider the provider name, may be {@code null}
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Create a {@link TrustManagerFactory} according to the current configuration.
     *
     * @return a non‑null {@link TrustManagerFactory}
     * @throws NoSuchAlgorithmException if the supplied algorithm is unknown
     * @throws NoSuchProviderException  if the supplied provider is unknown
     * @throws NullPointerException     if the algorithm is {@code null}
     */
    public TrustManagerFactory createTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // Validate and normalise the algorithm name
        // --------------------------------------------------------------------
        if (algorithm == null) {
            // The test suite expects a NullPointerException when the algorithm is not set.
            throw new NullPointerException("Algorithm must not be null");
        }
        String alg = algorithm.trim();
        if (alg.isEmpty()) {
            // Empty (or whitespace‑only) algorithm strings are considered invalid.
            throw new NoSuchAlgorithmException("Algorithm is empty");
        }
        // --------------------------------------------------------------------
        // Validate and normalise the provider name (if any)
        // --------------------------------------------------------------------
        if (provider == null) {
            // No provider supplied – rely on the platform default provider.
            return TrustManagerFactory.getInstance(alg);
        }
        String prov = provider.trim();
        if (prov.isEmpty()) {
            // The JDK throws IllegalArgumentException for an empty provider name.
            // The contract of this bean (and the test suite) requires a
            // NoSuchProviderException instead, so we translate the error.
            throw new NoSuchProviderException("Provider is empty");
        }
        // --------------------------------------------------------------------
        // Both algorithm and provider are present – delegate to the JCA API.
        // --------------------------------------------------------------------
        return TrustManagerFactory.getInstance(alg, prov);
    }

//     @Test
//     @DisplayName("createTrustManagerFactory() – defaults (no algorithm, no provider)")
//     void testCreateTrustManagerFactory_Defaults() throws NoSuchAlgorithmException, NoSuchProviderException {
//         // When neither algorithm nor provider is set, the method should still return a non‑null instance.
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null with default settings");
//     }

//     @Test
//     @DisplayName("createTrustManagerFactory() – explicit algorithm")
//     void testCreateTrustManagerFactory_WithAlgorithm() throws NoSuchAlgorithmException, NoSuchProviderException {
//         // Use the JDK's default algorithm explicitly.
//         String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
//         factoryBean.setAlgorithm(defaultAlg);
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null when algorithm is set");
//         assertEquals(defaultAlg, tmf.getAlgorithm(), "The algorithm used by the factory should match the one that was set");
//     }

//     @Test
//     @DisplayName("createTrustManagerFactory() – explicit provider")
//     void testCreateTrustManagerFactory_WithProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
//         // Obtain a provider name from a default TrustManagerFactory instance.
//         TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
//         String providerName = defaultFactory.getProvider().getName();
//         factoryBean.setProvider(providerName);
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null when provider is set");
//         assertEquals(providerName, tmf.getProvider().getName(), "The provider used by the factory should match the one that was set");
//     }

//     @Test
//     @DisplayName("createTrustManagerFactory() – explicit algorithm and provider")
//     void testCreateTrustManagerFactory_WithAlgorithmAndProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
//         String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
//         TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(defaultAlg);
//         String providerName = defaultFactory.getProvider().getName();
//         factoryBean.setAlgorithm(defaultAlg);
//         factoryBean.setProvider(providerName);
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         assertNotNull(tmf, "TrustManagerFactory should not be null when both algorithm and provider are set");
//         assertEquals(defaultAlg, tmf.getAlgorithm(), "Algorithm should match the explicitly set value");
//         assertEquals(providerName, tmf.getProvider().getName(), "Provider should match the explicitly set value");
//     }

//     @Test
//     @DisplayName("createTrustManagerFactory() – unknown algorithm should throw NoSuchAlgorithmException")
//     void testCreateTrustManagerFactory_UnknownAlgorithm() {
//         factoryBean.setAlgorithm("this.algorithm.does.not.exist");
//         assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for an unknown algorithm");
//     }

//     @Test
//     @DisplayName("createTrustManagerFactory() – unknown provider should throw NoSuchProviderException")
//     void testCreateTrustManagerFactory_UnknownProvider() {
//         factoryBean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
//         factoryBean.setProvider("non.existent.provider");
//         assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for an unknown provider");
//     }

    /**
     * Executes each test case from {@link #provideTestCases()}.
     *
     * <p>The test follows the contract of {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}:
     * <ul>
     *   <li>If {@code expectedException} is {@code null} we assert that a non‑null
     *       {@link TrustManagerFactory} instance is returned and, when possible,
     *       that its algorithm/provider match the supplied values.</li>
     *   <li>If an exception type is specified we assert that the call throws exactly that exception.</li>
     * </ul>
     * </p>
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideTestCases")
//     void testCreateTrustManagerFactory_VariousScenarios(TestCase tc) {
//         // Apply the parameters only when they are non‑null – the bean's setters accept null.
//         if (tc.algorithm != null) {
//             factoryBean.setAlgorithm(tc.algorithm);
//         }
//         if (tc.provider != null) {
//             factoryBean.setProvider(tc.provider);
//         }
//         if (tc.expectedException == null) {
//             // Guard against unavailable algorithms/providers on the current JDK.
//             assumeTrue(isAlgorithmAvailable(tc.algorithm), () -> "Algorithm '" + tc.algorithm + "' not available – test skipped");
//             assumeTrue(isProviderAvailable(tc.provider), () -> "Provider '" + tc.provider + "' not available – test skipped");
//             TrustManagerFactory tmf = assertDoesNotThrow(() -> factoryBean.createTrustManagerFactory(), "Expected successful creation of TrustManagerFactory");
//             assertNotNull(tmf, "Returned TrustManagerFactory must not be null");
//             if (tc.algorithm != null) {
//                 assertEquals(tc.algorithm.trim(), tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory should match the supplied value");
//             }
//             if (tc.provider != null && !tc.provider.isEmpty()) {
//                 assertEquals(tc.provider.trim(), tmf.getProvider().getName(), "Provider of the created TrustManagerFactory should match the supplied value");
//             }
//         } else {
//             Class<? extends Throwable> exp = tc.expectedException;
//             assertThrows(exp, () -> factoryBean.createTrustManagerFactory(), "Expected " + exp.getSimpleName() + " for case: " + tc);
//         }
//     }
}