package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.KeyManagerFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_getAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    @Test
    void getAlgorithm_returnsDefaultWhenAlgorithmIsNull() {
        // Given: a newly constructed bean with no algorithm set (algorithm == null)
        // When: getAlgorithm() is invoked
        String actual = factoryBean.getAlgorithm();
        // Then: it should return the JSE default algorithm
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), actual, "When algorithm is not set, getAlgorithm() should return the default algorithm.");
    }

    @Test
    void getAlgorithm_returnsExplicitlySetValue() {
        // Given: a bean with an explicit algorithm set
        String expected = "MyCustomAlgorithm";
        factoryBean.setAlgorithm(expected);
        // When: getAlgorithm() is invoked
        String actual = factoryBean.getAlgorithm();
        // Then: it should return the value that was set
        assertEquals(expected, actual, "When algorithm is explicitly set, getAlgorithm() should return that value.");
    }
}
