package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    /**
     * Supplies arguments for {@link #setAlgorithmParameterized(String, String)}.
     */
    private static Stream<Arguments> setAlgorithmArguments() {
        return Stream.of(
                // Typical usage: standard algorithm name
                Arguments.of("TLS", "TLS"),
                // Edge case: empty string should be stored unchanged
                Arguments.of("", ""),
                // Whitespace‑only string should be preserved
                Arguments.of("   ", "   "),
                // Null input – internal field becomes null
                Arguments.of(null, null)
        );
    }

    @Test
    void setAlgorithmShouldStoreProvidedValue() {
        // given
        String expectedAlgorithm = "MyCustomAlgorithm";
        // when
        factoryBean.setAlgorithm(expectedAlgorithm);
        // then
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(),
                "The algorithm set via setAlgorithm should be returned by getAlgorithm");
    }

    @Test
    void createTrustManagerFactoryShouldUseExplicitAlgorithm()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        // given
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(algorithm);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "Factory should produce a non‑null TrustManagerFactory");
        assertEquals(algorithm, tmf.getAlgorithm(),
                "The TrustManagerFactory should be created with the algorithm supplied via setAlgorithm");
    }

    /**
     * Parameterised test covering the JSON‑driven scenarios for {@code setAlgorithm}.
     *
     * <ul>
     *   <li>Typical algorithm name (e.g., {@code TLS})</li>
     *   <li>Empty string – the method does not validate, so the empty value is stored as‑is</li>
     *   <li>Whitespace‑only string – whitespace must be preserved</li>
     *   <li>{@code null} – no null‑check, the internal field becomes {@code null}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm(''{0}'') => expected ''{1}''")
    @MethodSource("setAlgorithmArguments")
    void setAlgorithmParameterized(String input, String expected) {
        // when
        factoryBean.setAlgorithm(input);
        // then
        if (expected == null) {
            assertNull(factoryBean.getAlgorithm(),
                    "When null is supplied, getAlgorithm() should return null");
        } else {
            assertEquals(expected, factoryBean.getAlgorithm(),
                    "The value returned by getAlgorithm() should match the value supplied to setAlgorithm");
        }
    }
}