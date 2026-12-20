package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SecureRandomFactoryBean_getAlgorithm_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    @Test
    @DisplayName("When algorithm is not set, getAlgorithm() should return the default")
    void shouldReturnDefaultAlgorithmWhenNotSet() {
        // given: a freshly created SecureRandomFactoryBean (algorithm == null)
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "Expected the default secure random algorithm when none is configured");
    }

    @Test
    @DisplayName("When algorithm is set, getAlgorithm() should return the configured value")
    void shouldReturnConfiguredAlgorithm() {
        // given
        final String customAlgorithm = "SHA1PRNG";
        factoryBean.setAlgorithm(customAlgorithm);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(customAlgorithm, algorithm, "Expected the algorithm that was explicitly set via setAlgorithm()");
    }

    @Test
    @DisplayName("When algorithm is explicitly set to null, getAlgorithm() should fall back to default")
    void shouldFallBackToDefaultWhenAlgorithmSetToNull() {
        // given
        // simulate a user clearing the value
        factoryBean.setAlgorithm(null);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "Expected the default algorithm when algorithm is set to null");
    }
}
