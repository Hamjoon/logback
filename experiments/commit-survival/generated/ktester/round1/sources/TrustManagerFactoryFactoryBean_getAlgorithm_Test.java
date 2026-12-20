package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.TrustManagerFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.security.Permission;
import java.util.stream.Stream;

class TrustManagerFactoryFactoryBean_getAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; helps GC and makes the test intent explicit.
        factoryBean = null;
    }

    private static Stream<Arguments> algorithmValuesProvider() {
        String longString = "A".repeat(1000);
        String specialChars = "Alg!@# $%^&*()_+|~`{}[]\\:\";<>?,./'";
        String spaces = "   ";
        String unicode = "Unicode-测试-🚀";
        return Stream.of(Arguments.of("", "empty string (still non‑null)"), Arguments.of(longString, "very long string (1000 chars)"), Arguments.of(specialChars, "string with whitespace & special characters"), Arguments.of(spaces, "string consisting solely of spaces"), Arguments.of(unicode, "Unicode string with emoji"));
    }

    @Test
    @DisplayName("getAlgorithm() returns default algorithm when none is set")
    void testGetAlgorithmReturnsDefaultWhenNull() {
        // Given: a newly constructed factory bean (algorithm == null)
        // When: getAlgorithm() is invoked
        String result = factoryBean.getAlgorithm();
        // Then: result should be the default algorithm supplied by TrustManagerFactory
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), result, "Expected the default TrustManagerFactory algorithm when none is configured");
    }

    @Test
    @DisplayName("getAlgorithm() returns the explicitly set algorithm")
    void testGetAlgorithmReturnsExplicitValue() {
        // Given: an explicit algorithm is set on the bean
        String explicitAlgorithm = "SunX509";
        factoryBean.setAlgorithm(explicitAlgorithm);
        // When: getAlgorithm() is invoked
        String result = factoryBean.getAlgorithm();
        // Then: the returned value should match the one we set
        assertEquals(explicitAlgorithm, result, "Expected the explicitly set algorithm to be returned");
    }

    @ParameterizedTest(name = "algorithm = \"{0}\" → getAlgorithm() returns same value ({1})")
    @MethodSource("algorithmValuesProvider")
    @DisplayName("getAlgorithm() returns exact non‑null strings")
    void testGetAlgorithmReturnsVariousNonNullStrings(String algorithm, String description) {
        // Given
        factoryBean.setAlgorithm(algorithm);
        // When
        String result = factoryBean.getAlgorithm();
        // Then
        assertEquals(algorithm, result, "Expected the algorithm to be returned unchanged for case: " + description);
    }

    @Test
    @DisplayName("getAlgorithm() returns default after explicit null set")
    void testExplicitNullAfterNonNullFallsBackToDefault() {
        // Given a non‑null value first
        factoryBean.setAlgorithm("SomeAlgo");
        // When we explicitly set null
        factoryBean.setAlgorithm(null);
        // Then the method should behave as if never set
        String result = factoryBean.getAlgorithm();
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), result, "Explicit null should be treated like an unset value and return the default algorithm");
    }

    @Test
    @DisplayName("Repeated calls without setting algorithm always return default")
    void testRepeatedDefaultCallsAreConsistent() {
        // When called multiple times on a fresh bean
        String first = factoryBean.getAlgorithm();
        String second = factoryBean.getAlgorithm();
        // Then both results must be identical and equal to the JDK default
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), first, "First call should return the default algorithm");
        assertEquals(first, second, "Subsequent calls should return the same default algorithm");
    }

    @Test
    @DisplayName("Repeated calls after setting a value are idempotent")
    void testRepeatedCallsAfterSettingValueAreIdempotent() {
        // Given
        String algo = "Algo1";
        factoryBean.setAlgorithm(algo);
        // When
        String first = factoryBean.getAlgorithm();
        String second = factoryBean.getAlgorithm();
        // Then
        assertEquals(algo, first, "First call should return the set algorithm");
        assertEquals(first, second, "Second call should return the same algorithm unchanged");
    }

    @Test
    @DisplayName("getAlgorithm() propagates SecurityException when default algorithm access is denied")
    void testGetAlgorithmPropagatesSecurityException() {
        // Preserve the original SecurityManager so we can restore it afterwards.
        SecurityManager originalSm = System.getSecurityManager();
        // Install a SecurityManager that denies reading the security property used by
        // TrustManagerFactory.getDefaultAlgorithm().
        SecurityManager denyingSm = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("ssl.TrustManagerFactory.algorithm".equals(key) || "ssl.TrustManagerFactory.provider".equals(key) || "ssl.TrustManagerFactory.algorithm".equals(key) || "ssl.TrustManagerFactory.provider".equals(key) || "ssl.TrustManagerFactory.algorithm".equals(key)) {
                    throw new SecurityException("Access to property '" + key + "' denied by test SecurityManager");
                }
                // otherwise allow
            }
        };
        try {
            System.setSecurityManager(denyingSm);
            // The bean has never had an algorithm set, so it will delegate to the JDK default.
            assertThrows(SecurityException.class, () -> factoryBean.getAlgorithm(), "Expected a SecurityException when the default algorithm property cannot be accessed");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
