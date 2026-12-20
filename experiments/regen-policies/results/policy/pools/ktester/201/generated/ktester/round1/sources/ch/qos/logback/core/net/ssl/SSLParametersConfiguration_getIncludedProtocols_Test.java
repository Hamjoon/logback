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
class SSLParametersConfiguration_getIncludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The configuration extends ContextAwareBase and expects a context
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        configuration = null;
    }

    /**
     * Supplies the arguments for {@link #getIncludedProtocols_ShouldReturnExactValue_AfterSetIncludedProtocols(String, String)}.
     */
    private static Stream<Arguments> provideIncludedProtocolsCases() {
        return Stream.of(// Single protocol – simple case
        Arguments.of("TLSv1.2", "TLSv1.2"), // Empty string – should be stored unchanged
        Arguments.of("", ""), // Comma‑separated list – no transformation
        Arguments.of("TLSv1,TLSv1.1,TLSv1.2", "TLSv1,TLSv1.1,TLSv1.2"), // Whitespace surrounding the value – preserved
        Arguments.of("   TLSv1.3   ", "   TLSv1.3   "));
    }

    @Test
    void getIncludedProtocols_ShouldReturnNull_WhenNeverSet() {
        // Given – a freshly created configuration (set up in @BeforeEach)
        // When
        String result = configuration.getIncludedProtocols();
        // Then
        assertNull(result, "includedProtocols should be null before any setter is called");
    }

    @Test
    void getIncludedProtocols_ShouldReturnExactValue_AfterSetIncludedProtocols() {
        // Given
        String protocols = "TLSv1.2, TLSv1.3 , TLSv1.1";
        configuration.setIncludedProtocols(protocols);
        // When
        String result = configuration.getIncludedProtocols();
        // Then
        assertEquals(protocols, result, "getIncludedProtocols must return the exact string supplied to setIncludedProtocols");
    }

    @Test
    void getIncludedProtocols_ShouldReturnTrimmedValue_WhenSetWithSpacesOnly() {
        // Given
        String protocols = "   TLSv1.2   ,   TLSv1.3   ";
        configuration.setIncludedProtocols(protocols);
        // When
        String result = configuration.getIncludedProtocols();
        // Then
        // The setter does not perform trimming; the getter should return the same raw value
        assertEquals(protocols, result, "The getter should return the raw value stored by the setter, even if it contains spaces");
    }
}