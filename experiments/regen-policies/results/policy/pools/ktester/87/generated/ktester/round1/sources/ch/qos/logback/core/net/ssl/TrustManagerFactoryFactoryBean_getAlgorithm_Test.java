package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.TrustManagerFactory;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_getAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for memory‑leak detection tools.
        factoryBean = null;
    }

    @Test
    @DisplayName("getAlgorithm() returns default algorithm when none is set")
    void whenAlgorithmIsNull_returnsDefaultAlgorithm() {
        // Given: a newly constructed bean (algorithm == null)
        // When
        String result = factoryBean.getAlgorithm();
        // Then
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), result, "Expected the default algorithm to be returned when no algorithm is configured");
    }

    @Test
    @DisplayName("getAlgorithm() returns the explicitly configured algorithm")
    void whenAlgorithmIsSet_returnsConfiguredAlgorithm() {
        // Given
        String customAlgorithm = "PKIX";
        factoryBean.setAlgorithm(customAlgorithm);
        // When
        String result = factoryBean.getAlgorithm();
        // Then
        assertEquals(customAlgorithm, result, "Expected the configured algorithm to be returned");
    }

    @Test
    @DisplayName("getAlgorithm() returns empty string when it is set")
    void whenAlgorithmIsEmptyString_returnsEmptyString() {
        // Given: set an empty string as the algorithm
        String emptyAlgorithm = "";
        factoryBean.setAlgorithm(emptyAlgorithm);
        // When
        String result = factoryBean.getAlgorithm();
        // Then
        assertEquals(emptyAlgorithm, result, "Expected an empty string to be returned unchanged when it is set as the algorithm");
    }
}
