package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// kept for consistency with the provided template
@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        factoryBean = null;
    }

    /**
     * Supplies the data for {@link #getProtocolHandlesVariousValues}.
     *
     * @return a stream of arguments: expected result, value passed to {@code setProtocol},
     *         and a readable description.
     */
    private static Stream<Arguments> protocolScenarios() {
        return Stream.of(// Explicitly set a common protocol
        arguments("TLSv1.2", "TLSv1.2", "After setting \"TLSv1.2\", getProtocol() must return the same value."), // Empty string – the null‑check does not treat empty as null
        arguments("", "", "When the protocol is set to an empty string, getProtocol() should return the empty string."), // Whitespace string – no trimming is performed
        arguments("   ", "   ", "Whitespace-only string should be returned unchanged."), // Custom non‑standard identifier
        arguments("CustomProtocol-123", "CustomProtocol-123", "Custom alphanumeric protocol identifier must be returned as‑is."), // Explicit null – should be treated as “not set” and yield the default
        arguments(SSL.DEFAULT_PROTOCOL, null, "Explicitly setting null should make getProtocol() fall back to the default."));
    }

    @Test
    @DisplayName("getProtocol() returns default when protocol is not set")
    void returnsDefaultProtocolWhenUnset() {
        // Given: a newly created SSLContextFactoryBean with no protocol configured
        // (setup performed in @BeforeEach)
        // When
        String protocol = factoryBean.getProtocol();
        // Then
        assertNotNull(protocol, "Protocol should never be null");
        assertEquals(SSL.DEFAULT_PROTOCOL, protocol, "When no protocol is set, getProtocol() must return SSL.DEFAULT_PROTOCOL");
    }

    @Test
    @DisplayName("getProtocol() returns the value set via setProtocol()")
    void returnsConfiguredProtocol() {
        // Simple positive case – a typical TLS version.
        String expectedProtocol = "TLSv1.3";
        factoryBean.setProtocol(expectedProtocol);
        String actualProtocol = factoryBean.getProtocol();
        assertEquals(expectedProtocol, actualProtocol, "getProtocol() should return the protocol that was set via setProtocol()");
    }

    /**
     * Parameterized test covering a range of valid and edge‑case protocol strings.
     *
     * @param expected    the value that {@code getProtocol()} should return
     * @param toSet       the argument passed to {@code setProtocol()}
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("protocolScenarios")
    void getProtocolHandlesVariousValues(String expected, String toSet, String description) {
        // Arrange
        factoryBean.setProtocol(toSet);
        // Act
        String actual = factoryBean.getProtocol();
        // Assert
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("getProtocol() returns a very long protocol string unchanged")
    void getProtocolReturnsVeryLongString() {
        // Build a 1,000‑character string
        String longProtocol = "A".repeat(1000);
        factoryBean.setProtocol(longProtocol);
        String actual = factoryBean.getProtocol();
        assertEquals(longProtocol, actual, "A very long protocol string should be returned unchanged.");
    }

    @Test
    @DisplayName("getProtocol() reverts to default after resetting protocol to null")
    void getProtocolRevertsToDefaultAfterReset() {
        // Set a valid protocol first
        factoryBean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factoryBean.getProtocol(), "Initial set should be reflected.");
        // Reset to null and verify default is returned
        factoryBean.setProtocol(null);
        assertEquals(SSL.DEFAULT_PROTOCOL, factoryBean.getProtocol(), "After resetting to null, getProtocol() must return the default protocol.");
    }
}
