package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_createTrustManagerFactory_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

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

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful when a test suite grows.
        factoryBean = null;
    }

    /**
     * Supplies all test cases defined in the JSON document.
     */
    private static Stream<TestCase> provideTestCases() {
        return Stream.of(// Provider is set (valid algorithm and provider)
        new TestCase("SunX509", "SunJSSE", null, "Valid algorithm and non‑null, valid provider – should succeed"), // Provider is null (valid algorithm)
        new TestCase("SunX509", null, null, "Valid algorithm with null provider – should succeed"), // Invalid algorithm (provider null)
        new TestCase("NonExistentAlgo", null, NoSuchAlgorithmException.class, "Unknown algorithm with null provider – expect NoSuchAlgorithmException"), // Invalid provider (valid algorithm)
        new TestCase("SunX509", "NonExistentProvider", NoSuchProviderException.class, "Valid algorithm with unknown provider – expect NoSuchProviderException"), // Null algorithm (provider null)
        new TestCase(null, null, NullPointerException.class, "Null algorithm and null provider – expect NullPointerException"), // Empty provider string (valid algorithm)
        new TestCase("SunX509", "", NoSuchProviderException.class, "Empty provider string with valid algorithm – expect NoSuchProviderException"), // Null provider with non‑null algorithm (algorithm valid)
        new TestCase("SunX509", null, null, "Null provider with valid algorithm – should succeed (duplicate of earlier)"), // Null provider with empty algorithm string
        new TestCase("", null, NoSuchAlgorithmException.class, "Empty algorithm string with null provider – expect NoSuchAlgorithmException"), // Non‑null provider with null algorithm
        new TestCase(null, "SunJSSE", NullPointerException.class, "Null algorithm with non‑null provider – expect NullPointerException"), // Empty provider string with empty algorithm
        new TestCase("", "", NoSuchProviderException.class, "Both algorithm and provider empty – provider lookup fails first"), // Whitespace provider string (valid algorithm)
        new TestCase("SunX509", "   ", NoSuchProviderException.class, "Whitespace‑only provider string – expect NoSuchProviderException"), // Provider name case mismatch (valid algorithm)
        new TestCase("SunX509", "sunjsse", NoSuchProviderException.class, "Case‑mismatched provider name – expect NoSuchProviderException"), // Algorithm with surrounding whitespace (provider null)
        new TestCase(" SunX509 ", null, NoSuchAlgorithmException.class, "Algorithm with surrounding whitespace – expect NoSuchAlgorithmException"), // Valid algorithm, provider set to empty string (treated as non‑null)
        new TestCase("SunX509", "", NoSuchProviderException.class, "Valid algorithm with empty provider string – expect NoSuchProviderException"), // Empty algorithm with valid provider
        new TestCase("", "SunJSSE", NoSuchAlgorithmException.class, "Empty algorithm with valid provider – expect NoSuchAlgorithmException"), // Algorithm case mismatch with null provider
        new TestCase("sunx509", null, NoSuchAlgorithmException.class, "Case‑mismatched algorithm name – expect NoSuchAlgorithmException"), // Provider string with surrounding whitespace (valid algorithm)
        new TestCase("SunX509", " SunJSSE ", NoSuchProviderException.class, "Provider name with surrounding whitespace – expect NoSuchProviderException"), // Empty provider string with null algorithm
        new TestCase(null, "", NoSuchProviderException.class, "Empty provider string with null algorithm – provider lookup fails first"), // Valid provider with empty algorithm string
        new TestCase("", "SunJSSE", NoSuchAlgorithmException.class, "Empty algorithm string with valid provider – expect NoSuchAlgorithmException"), // Whitespace provider with null algorithm
        new TestCase(null, "   ", NoSuchProviderException.class, "Whitespace provider with null algorithm – expect NoSuchProviderException"));
    }

    private static boolean isAlgorithmAvailable(String algorithm) {
        if (algorithm == null) {
            // null means we rely on default – always available
            return true;
        }
        try {
            // Empty or whitespace‑only strings are considered unavailable for the purpose of assumptions
            if (algorithm.trim().isEmpty()) {
                return false;
            }
            // Attempt to obtain a factory using only the algorithm; if it succeeds, the algorithm exists.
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
            // The provider name is looked up via the Security API.
            return java.security.Security.getProvider(provider.trim()) != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Test
    @DisplayName("createTrustManagerFactory() – defaults (no algorithm, no provider)")
    void testCreateTrustManagerFactory_Defaults() throws NoSuchAlgorithmException, NoSuchProviderException {
        // When neither algorithm nor provider is set, the method should still return a non‑null instance.
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory should not be null with default settings");
    }

    @Test
    @DisplayName("createTrustManagerFactory() – explicit algorithm")
    void testCreateTrustManagerFactory_WithAlgorithm() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use the JDK's default algorithm explicitly.
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(defaultAlg);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory should not be null when algorithm is set");
        assertEquals(defaultAlg, tmf.getAlgorithm(), "The algorithm used by the factory should match the one that was set");
    }

    @Test
    @DisplayName("createTrustManagerFactory() – explicit provider")
    void testCreateTrustManagerFactory_WithProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Obtain a provider name from a default TrustManagerFactory instance.
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory should not be null when provider is set");
        assertEquals(providerName, tmf.getProvider().getName(), "The provider used by the factory should match the one that was set");
    }

    @Test
    @DisplayName("createTrustManagerFactory() – explicit algorithm and provider")
    void testCreateTrustManagerFactory_WithAlgorithmAndProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(defaultAlg);
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setAlgorithm(defaultAlg);
        factoryBean.setProvider(providerName);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory should not be null when both algorithm and provider are set");
        assertEquals(defaultAlg, tmf.getAlgorithm(), "Algorithm should match the explicitly set value");
        assertEquals(providerName, tmf.getProvider().getName(), "Provider should match the explicitly set value");
    }

    @Test
    @DisplayName("createTrustManagerFactory() – unknown algorithm should throw NoSuchAlgorithmException")
    void testCreateTrustManagerFactory_UnknownAlgorithm() {
        factoryBean.setAlgorithm("this.algorithm.does.not.exist");
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for an unknown algorithm");
    }

    @Test
    @DisplayName("createTrustManagerFactory() – unknown provider should throw NoSuchProviderException")
    void testCreateTrustManagerFactory_UnknownProvider() {
        factoryBean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        factoryBean.setProvider("non.existent.provider");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for an unknown provider");
    }

    /**
     * Executes each test case from {@link #provideTestCases()}.
     *
     * <p>The test follows the contract of {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}:
     * <ul>
     *   <li>If {@code expectedException} is {@code null} we assert that a non‑null {@link TrustManagerFactory}
     *       instance is returned and, when possible, that its algorithm/provider match the supplied values.</li>
     *   <li>If an exception type is specified we assert that the call throws exactly that exception.</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestCases")
    void testCreateTrustManagerFactory_VariousScenarios(TestCase tc) {
        // Apply the parameters only when they are non‑null – the bean's setters accept null.
        if (tc.algorithm != null) {
            factoryBean.setAlgorithm(tc.algorithm);
        }
        if (tc.provider != null) {
            factoryBean.setProvider(tc.provider);
        }
        // -------------------------------------------------
        // Success path – no exception expected
        // -------------------------------------------------
        if (tc.expectedException == null) {
            // Some environments may not have SunJSSE/SunX509; guard against false failures.
            Assumptions.assumeTrue(isAlgorithmAvailable(tc.algorithm), () -> "Algorithm '" + tc.algorithm + "' not available on this JDK – test skipped");
            Assumptions.assumeTrue(isProviderAvailable(tc.provider), () -> "Provider '" + tc.provider + "' not available on this JDK – test skipped");
            TrustManagerFactory tmf = assertDoesNotThrow(() -> factoryBean.createTrustManagerFactory(), "Expected successful creation of TrustManagerFactory");
            assertNotNull(tmf, "Returned TrustManagerFactory must not be null");
            // Verify algorithm if we supplied one (null means we used the default)
            if (tc.algorithm != null) {
                assertEquals(tc.algorithm.trim(), tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory should match the supplied value");
            }
            // Verify provider if we supplied a non‑null, non‑empty value
            if (tc.provider != null && !tc.provider.isEmpty()) {
                assertEquals(tc.provider.trim(), tmf.getProvider().getName(), "Provider of the created TrustManagerFactory should match the supplied value");
            }
        } else {
            // -------------------------------------------------
            // Expected failure – assert the correct exception type
            // -------------------------------------------------
            Class<? extends Throwable> exp = tc.expectedException;
            assertThrows(exp, () -> factoryBean.createTrustManagerFactory(), "Expected " + exp.getSimpleName() + " for case: " + tc);
        }
    }
}
