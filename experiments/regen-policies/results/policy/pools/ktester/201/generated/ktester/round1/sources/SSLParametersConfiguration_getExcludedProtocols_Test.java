package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    /**
     * Supplies a series of (setValue, expectedResult, description) tuples.
     *
     * The description is used as the display name of the parameterized test.
     */
    private static Stream<Arguments> excludedProtocolsProvider() {
        return Stream.of(// set null → expect null
        Arguments.of(null, null, "After calling setExcludedProtocols(null), getter must return null"), // empty string
        Arguments.of("", "", "When the excluded protocols string is set to an empty string, the getter returns the empty string"), // single protocol
        Arguments.of("TLSv1.2", "TLSv1.2", "Setting a single protocol name should be returned unchanged"), // multiple protocols, comma‑separated
        Arguments.of("TLSv1,TLSv1.1,TLSv1.2", "TLSv1,TLSv1.1,TLSv1.2", "Multiple protocols are stored and returned verbatim"), // whitespace preservation
        Arguments.of(" TLSv1 , TLSv1.1 ", " TLSv1 , TLSv1.1 ", "Setter does not trim leading/trailing spaces or spaces around commas"), // leading/trailing commas
        Arguments.of(",TLSv1,", ",TLSv1,", "A string that begins or ends with a comma is stored verbatim"));
    }

    @Test
    void getExcludedProtocols_returnsNullWhenNotSet() {
        // Given: a fresh configuration (no call to setExcludedProtocols)
        // When:
        String result = configuration.getExcludedProtocols();
        // Then:
        assertNull(result, "Excluded protocols should be null when not configured");
    }

    @Test
    void getExcludedProtocols_returnsExactStringProvided() {
        // Given:
        String excluded = "TLSv1,TLSv1.2";
        configuration.setExcludedProtocols(excluded);
        // When:
        String result = configuration.getExcludedProtocols();
        // Then:
        assertEquals(excluded, result, "Getter should return exactly the string that was set via setExcludedProtocols");
    }

    @Test
    void getExcludedProtocols_isUnaffectedByConfigureCall() {
        // Given:
        String excluded = "TLSv1 , TLSv1.3";
        configuration.setExcludedProtocols(excluded);
        // A mock SSLConfigurable – the concrete type is irrelevant for this test
        SSLConfigurable mockConfigurable = mock(SSLConfigurable.class);
        // When:
        configuration.configure(mockConfigurable);
        String result = configuration.getExcludedProtocols();
        // Then:
        assertEquals(excluded, result, "Getter should still return the original value after configure() is invoked");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("excludedProtocolsProvider")
    void getExcludedProtocols_variousValues(String setValue, String expected, String _description) {
        // When: set the value (may be null) and retrieve it
        configuration.setExcludedProtocols(setValue);
        String actual = configuration.getExcludedProtocols();
        // Then: the getter must return exactly what was set (or null)
        assertEquals(expected, actual, () -> "Expected getter to return [" + expected + "] after setting [" + setValue + "]");
    }

    @Test
    void getExcludedProtocols_overwritesPreviousValue() {
        // First assignment
        configuration.setExcludedProtocols("TLSv1");
        // Overwrite with a new value
        configuration.setExcludedProtocols("TLSv1.2");
        // Verify that the latest value is reflected
        assertEquals("TLSv1.2", configuration.getExcludedProtocols(), "Getter should reflect the most recent assignment after overwriting");
    }
}