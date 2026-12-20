package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getIncludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase and requires a Context
        configuration.setContext(new ContextBase());
    }

    private static Stream<Arguments> includedCipherSuitesProvider() {
        return Stream.of(// default null (handled separately above, but kept for completeness)
        Arguments.of(null, null), // single valid suite
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA"), // empty string
        Arguments.of("", ""), // comma‑separated list
        Arguments.of("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_AES_128_GCM_SHA256"));
    }

    @Test
    void getIncludedCipherSuites_returnsNullByDefault() {
        // When the configuration is newly created, the field is not set
        assertNull(configuration.getIncludedCipherSuites(), "includedCipherSuites should be null before any setter is invoked");
    }

    @Test
    void getIncludedCipherSuites_returnsValueSetViaSetter() {
        // Arrange
        String expected = "TLS_AES_128_GCM_SHA256, TLS_AES_256_GCM_SHA384";
        configuration.setIncludedCipherSuites(expected);
        // Act
        String actual = configuration.getIncludedCipherSuites();
        // Assert
        assertEquals(expected, actual, "getIncludedCipherSuites should return the exact string supplied to setIncludedCipherSuites");
    }

    @Test
    void getIncludedCipherSuites_allowsEmptyString() {
        // Arrange
        String expected = "";
        configuration.setIncludedCipherSuites(expected);
        // Act
        String actual = configuration.getIncludedCipherSuites();
        // Assert
        assertEquals(expected, actual, "Empty string set via setIncludedCipherSuites should be returned unchanged");
    }

    @Test
    void getIncludedCipherSuites_returnsNullWhenSetterCalledWithNull() {
        // Arrange: explicitly set null (the setter accepts null)
        configuration.setIncludedCipherSuites(null);
        // Act
        String actual = configuration.getIncludedCipherSuites();
        // Assert
        assertNull(actual, "When setIncludedCipherSuites(null) is called, getter should return null");
    }

    @Test
    void getIncludedCipherSuites_returnsExactCommaSeparatedList() {
        // Arrange
        String expected = "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_AES_128_GCM_SHA256";
        configuration.setIncludedCipherSuites(expected);
        // Act
        String actual = configuration.getIncludedCipherSuites();
        // Assert
        assertEquals(expected, actual, "Getter must return the exact comma‑separated list supplied to the setter");
    }

    /**
     * Parameterized version that demonstrates handling of several typical inputs.
     * This is not strictly required because the above individual tests already cover
     * the same scenarios, but it shows how to consolidate similar cases.
     */
    @ParameterizedTest(name = "[{index}] setIncludedCipherSuites({0}) => getIncludedCipherSuites() == {1}")
    @MethodSource("includedCipherSuitesProvider")
    void getIncludedCipherSuites_parameterized(String input, String expected) {
        configuration.setIncludedCipherSuites(input);
        assertEquals(expected, configuration.getIncludedCipherSuites(), "Parameterized test failed for input: " + input);
    }
}