package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class KeyManagerFactoryFactoryBean_setAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
    }

    /**
     * Supplies a stream of algorithm names, including typical, custom and
     * edge‑case values.
     */
    private static Stream<Arguments> provideAlgorithmNames() {
        return Stream.of(// common default on many JDKs
        Arguments.of("SunX509"), // user‑defined name
        Arguments.of("MyCustomAlgorithm"), // single whitespace
        Arguments.of(" "), // other whitespace characters
        Arguments.of("\t\n"), // alphanumeric with dash
        Arguments.of("Algorithm-123"));
    }

    @Test
    void setAlgorithmShouldStoreTheProvidedValue() {
        // given
        String expectedAlgorithm = "MyCustomAlgorithm";
        // when
        factoryBean.setAlgorithm(expectedAlgorithm);
        // then
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm");
    }

    @Test
    void createKeyManagerFactoryUsesExplicitAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(algorithm);
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created when a valid algorithm is set");
        assertEquals(algorithm, kmf.getAlgorithm(), "The created KeyManagerFactory should use the algorithm that was set");
    }

    @Test
    void createKeyManagerFactoryThrowsWhenAlgorithmIsInvalid() {
        // given
        String bogusAlgorithm = "non.existent.Algorithm";
        factoryBean.setAlgorithm(bogusAlgorithm);
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyManagerFactory(), "Creating a KeyManagerFactory with an unknown algorithm should throw NoSuchAlgorithmException");
    }

    @Test
    void setAlgorithmWithNullFallsBackToDefaultAlgorithm() {
        // given
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        // when: explicitly set null
        factoryBean.setAlgorithm(null);
        // then: getter should return the platform default algorithm
        assertEquals(defaultAlg, factoryBean.getAlgorithm(), "When null is supplied, getAlgorithm should return the default algorithm");
    }

    @Test
    void setAlgorithmWithEmptyStringIsReturnedUnmodified() {
        // given
        String empty = "";
        // when
        factoryBean.setAlgorithm(empty);
        // then
        assertEquals(empty, factoryBean.getAlgorithm(), "An empty string should be stored and returned unchanged");
    }

    @Test
    void setAlgorithmCanBeOverwritten() {
        // given
        String first = "FirstAlg";
        String second = "SecondAlg";
        // when: set first value, then overwrite with second
        factoryBean.setAlgorithm(first);
        factoryBean.setAlgorithm(second);
        // then: the latest value wins
        assertEquals(second, factoryBean.getAlgorithm(), "The most recent call to setAlgorithm should overwrite the previous value");
    }

    /**
     * Parameterised test that verifies a variety of algorithm strings are
     * stored and retrieved without alteration.
     *
     * @param algorithm the algorithm name to test
     */
    @ParameterizedTest(name = "setAlgorithm should store and return \"{0}\"")
    @MethodSource("provideAlgorithmNames")
    void setAlgorithmStoresVariousValues(String algorithm) {
        // when
        factoryBean.setAlgorithm(algorithm);
        // then
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Getter should return the exact value supplied to the setter");
    }
}
