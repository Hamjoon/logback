package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.KeyManagerFactory;

class KeyManagerFactoryFactoryBean_getAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly necessary but keeps the pattern consistent
        factoryBean = null;
    }

    @Test
    void whenAlgorithmIsNotSet_thenReturnsKeyManagerFactoryDefaultAlgorithm() {
        // given: a freshly created factoryBean (algorithm == null)
        // when
        String actualAlgorithm = factoryBean.getAlgorithm();
        // then
        assertNotNull(actualAlgorithm, "Algorithm should never be null");
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), actualAlgorithm, "When no algorithm is set, the default algorithm must be returned");
    }

    @Test
    void whenAlgorithmIsSet_thenReturnsTheConfiguredAlgorithm() {
        // given
        String customAlgorithm = "MyCustomAlgorithm";
        factoryBean.setAlgorithm(customAlgorithm);
        // when
        String actualAlgorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(customAlgorithm, actualAlgorithm, "The getter should return the algorithm that was set via setAlgorithm()");
    }

    @Test
    void whenAlgorithmIsSetToNull_thenFallsBackToDefaultAlgorithm() {
        // given
        factoryBean.setAlgorithm("SomeAlgorithm");
        // reset to null explicitly
        factoryBean.setAlgorithm(null);
        // when
        String actualAlgorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), actualAlgorithm, "After resetting the algorithm to null, the default algorithm should be returned");
    }

    /**
     * An empty string is a perfectly valid non‑null value. The method should return it
     * unchanged, proving that empty strings are not treated specially.
     */
    @Test
    void whenAlgorithmIsSetToEmptyString_thenReturnsEmptyString() {
        // given
        factoryBean.setAlgorithm("");
        // when
        String actualAlgorithm = factoryBean.getAlgorithm();
        // then
        assertEquals("", actualAlgorithm, "Empty string should be returned unchanged when set as the algorithm");
    }
}
