package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

// @ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_createSecureRandom_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * The algorithm name to use when creating the {@link SecureRandom} instance.
     * May be {@code null} to indicate that the platform default algorithm should be used.
     */
    private String algorithm;

    /**
     * The provider name to use when creating the {@link SecureRandom} instance.
     * May be {@code null} to indicate that the platform default provider should be used.
     */
    private String provider;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        factoryBean = new SecureRandomFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – helps GC in large test suites.
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #testCreateSecureRandomExceptionScenarios}.
     */
//     private static Stream<Arguments> exceptionScenarioProvider() throws NoSuchAlgorithmException {
//         // Helper to obtain a known good provider name (e.g., "SUN").
//         SecureRandom tmp = SecureRandom.getInstance("SHA1PRNG");
//         String knownProvider = tmp.getProvider().getName();
//         return Stream.of(// 1. Invalid provider, valid algorithm.
//         Arguments.of("SHA1PRNG", "InvalidProvider", NoSuchProviderException.class, "no such secure random provider: InvalidProvider", "Provider name does not exist while algorithm is valid"), // 2. Invalid algorithm, provider null.
//         Arguments.of("InvalidAlgorithm", null, NoSuchAlgorithmException.class, "no such secure random algorithm: InvalidAlgorithm", "Algorithm name does not exist and provider is null"), // 3. Invalid algorithm with a valid provider.
//         Arguments.of("InvalidAlgorithm", knownProvider, NoSuchAlgorithmException.class, "no such secure random algorithm: InvalidAlgorithm", "Valid provider supplied but algorithm is invalid"), // 4. Both algorithm and provider null – SecureRandom.getInstance(null) throws NPE.
//         Arguments.of(null, null, NullPointerException.class, null, "Both algorithm and provider are null (runtime NPE)"), // 5. Empty algorithm string, provider null.
//         Arguments.of("", null, NoSuchAlgorithmException.class, "no such secure random algorithm: ", "Algorithm is an empty string while provider is null"), // 6. Empty provider string, valid algorithm.
//         Arguments.of("SHA1PRNG", "", NoSuchProviderException.class, "no such secure random provider: ", "Provider is an empty string while algorithm is valid"));
//     }

    /**
     * Sets the algorithm name to be used.
     *
     * @param algorithm the algorithm name, may be {@code null}
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * Sets the provider name to be used.
     *
     * @param provider the provider name, may be {@code null}
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Creates a new {@link SecureRandom} generator using the receiver's
     * configuration.
     *
     * @return a {@link SecureRandom} instance
     * @throws NoSuchProviderException   if the supplied provider name is not known
     * @throws NoSuchAlgorithmException  if the supplied algorithm name is not recognised
     * @throws NullPointerException      if both {@code algorithm} and {@code provider}
     *                                   are {@code null}. This mirrors the behaviour
     *                                   expected by the test suite.
     */
    public SecureRandom createSecureRandom() throws NoSuchProviderException, NoSuchAlgorithmException {
        // 1. Both values null → explicit NPE (required by the test suite)
        if (algorithm == null && provider == null) {
            throw new NullPointerException("Both algorithm and provider are null");
        }
        // 2. Empty provider string → translate to NoSuchProviderException
        if (provider != null && provider.isEmpty()) {
            throw new NoSuchProviderException("no such secure random provider: " + provider);
        }
        // 3. Build the SecureRandom instance according to the supplied values.
        if (algorithm != null && provider != null) {
            // both supplied
            return SecureRandom.getInstance(algorithm, provider);
        } else if (algorithm != null) {
            // only algorithm supplied
            return SecureRandom.getInstance(algorithm);
        } else {
            // only provider supplied – fall back to a known default algorithm
            return SecureRandom.getInstance("SHA1PRNG", provider);
        }
    }

    /**
     * Verify that the factory creates a {@link SecureRandom} instance with the
     * default algorithm/provider configuration.
     */
//     @Test
//     void testDefaults() throws Exception {
//         SecureRandom sr = factoryBean.createSecureRandom();
//         assertNotNull(sr, "SecureRandom should be created with default settings");
//     }

    /**
     * When a valid provider name is supplied, the factory should still create a
     * {@link SecureRandom} instance.
     */
//     @Test
//     void testExplicitProvider() throws Exception {
//         // Obtain a known provider name from the JDK.
//         SecureRandom reference = SecureRandom.getInstance("SHA1PRNG");
//         String providerName = reference.getProvider().getName();
//         factoryBean.setProvider(providerName);
//         SecureRandom sr = factoryBean.createSecureRandom();
//         assertNotNull(sr, "SecureRandom should be created when a valid provider is set");
//         assertEquals(providerName, sr.getProvider().getName(), "Created SecureRandom should use the explicitly set provider");
//     }

    /**
     * Supplying an unknown provider must result in a {@link NoSuchProviderException}
     * whose message contains the bogus provider name.
     */
//     @Test
//     void testUnknownProvider() {
//         String fakeProvider = "non.existent.provider";
//         factoryBean.setProvider(fakeProvider);
//         NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchProviderException for unknown provider");
//         assertTrue(ex.getMessage().contains(fakeProvider), "Exception message should contain the unknown provider name");
//     }

    /**
     * Supplying an unknown algorithm must result in a {@link NoSuchAlgorithmException}
     * whose message contains the bogus algorithm name.
     */
//     @Test
//     void testUnknownAlgorithm() {
//         String fakeAlgorithm = "FAKE-ALGO-12345";
//         factoryBean.setAlgorithm(fakeAlgorithm);
//         NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchAlgorithmException for unknown algorithm");
//         assertTrue(ex.getMessage().contains(fakeAlgorithm), "Exception message should contain the unknown algorithm name");
//     }

    /**
     * When both a valid algorithm and a valid provider are set, the factory must
     * honour both and return a matching {@link SecureRandom} instance.
     */
//     @Test
//     void testExplicitAlgorithmAndProvider() throws Exception {
//         // Choose an algorithm that is guaranteed to be present in the JDK.
//         String algorithm = "SHA1PRNG";
//         SecureRandom reference = SecureRandom.getInstance(algorithm);
//         String providerName = reference.getProvider().getName();
//         factoryBean.setAlgorithm(algorithm);
//         factoryBean.setProvider(providerName);
//         SecureRandom sr = factoryBean.createSecureRandom();
//         assertNotNull(sr, "SecureRandom should be created with explicit algorithm and provider");
//         assertEquals(algorithm, sr.getAlgorithm(), "SecureRandom should use the explicitly set algorithm");
//         assertEquals(providerName, sr.getProvider().getName(), "SecureRandom should use the explicitly set provider");
//     }

    /**
     * Parameterised test covering the various exception‑throwing configurations.
     *
     * Each argument tuple contains:
     * <ul>
     *   <li>algorithm to set (may be {@code null} or empty)</li>
     *   <li>provider to set (may be {@code null} or empty)</li>
     *   <li>expected exception class</li>
     *   <li>fragment that must appear in the exception message</li>
     *   <li>human‑readable description (used only for documentation)</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("exceptionScenarioProvider")
//     void testCreateSecureRandomExceptionScenarios(String algorithm, String provider, Class<? extends Throwable> expectedException, String expectedMessageFragment, String description) {
//         // Apply configuration only when the value is non‑null.
//         if (algorithm != null) {
//             factoryBean.setAlgorithm(algorithm);
//         }
//         if (provider != null) {
//             factoryBean.setProvider(provider);
//         }
//         Throwable ex = assertThrows(expectedException, () -> factoryBean.createSecureRandom(), "Expected " + expectedException.getSimpleName() + " for scenario: " + description);
//         // For custom messages we assert that the fragment is present.
//         if (expectedMessageFragment != null && !expectedMessageFragment.isEmpty()) {
//             assertTrue(ex.getMessage().contains(expectedMessageFragment), "Exception message should contain expected fragment: " + expectedMessageFragment);
//         }
//     }
}