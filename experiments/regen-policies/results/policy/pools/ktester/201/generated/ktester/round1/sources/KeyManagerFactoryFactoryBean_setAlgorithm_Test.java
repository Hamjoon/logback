package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_setAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        factoryBean = null;
    }

    /**
     * Supplies the different algorithm strings required by the parameterized test.
     *
     * <ul>
     *   <li>Standard non‑empty name</li>
     *   <li>Empty string</li>
     *   <li>Null (handled separately in a dedicated test)</li>
     *   <li>Typical PKI algorithm name</li>
     *   <li>Whitespace‑only string</li>
     *   <li>String containing a newline character</li>
     *   <li>Very long string (> 1000 characters)</li>
     *   <li>String with a wide range of special characters</li>
     * </ul>
     */
    private static Stream<Arguments> algorithmProvider() {
        // > 1000 characters
        String longString = "A".repeat(1200);
        String specialChars = "Alg!@#$%^&*()_+-=[]{}|;':\",.<>/?";
        return Stream.of(Arguments.of("SunX509"), Arguments.of(""), // null is not part of this parameterized test because the method signature expects a non‑null argument;
        // null handling is covered by setAlgorithmWithNullShouldResultInDefaultBehaviour().
        Arguments.of("PKIX"), Arguments.of("   "), Arguments.of("Alg\nName"), Arguments.of(longString), Arguments.of(specialChars));
    }

    /**
     * Verify that {@code setAlgorithm(String)} stores the supplied value and
     * that the getter returns the same value.
     */
    @Test
    void setAlgorithmShouldUpdateAlgorithmProperty() {
        // given
        String expectedAlgorithm = "SunX509";
        // when
        factoryBean.setAlgorithm(expectedAlgorithm);
        // then
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm");
    }

    /**
     * Verify that after setting an explicit algorithm, the factory bean can
     * successfully create a {@link KeyManagerFactory} instance.
     */
    @Test
    void setAlgorithmShouldInfluenceFactoryCreation() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(algorithm);
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created when a valid algorithm is set");
        assertEquals(algorithm, factoryBean.getAlgorithm(), "The algorithm stored in the bean should match the one used for creation");
    }

    /**
     * Verify that calling {@code setAlgorithm(null)} does not throw and the
     * internal state becomes {@code null}. Subsequent factory creation should
     * fall back to the default algorithm (as per the bean's contract).
     */
    @Test
    void setAlgorithmWithNullShouldResultInDefaultBehaviour() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        factoryBean.setAlgorithm(null);
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "Factory should still be created when algorithm is null (defaults applied)");
        assertNull(factoryBean.getAlgorithm(), "Getter should return null after setting null");
    }

    /**
     * Parameterized test that checks a wide range of input values for
     * {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
     *
     * <p>The test data mirrors the JSON test cases supplied in the task
     * description, ensuring that the setter does not perform any validation
     * or transformation of the supplied string.
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm(''{0}'') → getAlgorithm() = ''{0}''")
    @MethodSource("algorithmProvider")
    void setAlgorithmVariousInputsShouldBeReturnedAsIs(String input) {
        // when
        factoryBean.setAlgorithm(input);
        // then
        assertEquals(input, factoryBean.getAlgorithm(), () -> "Getter should return the exact value that was set (input: " + String.valueOf(input) + ")");
    }
}
