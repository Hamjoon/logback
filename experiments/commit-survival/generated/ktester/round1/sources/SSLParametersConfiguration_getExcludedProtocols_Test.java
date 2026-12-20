package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        configuration = null;
    }

    /**
     * Provides a stream of arguments for the simple (single‑set) cases.
     *
     * Each argument consists of:
     *   1. The value passed to {@code setExcludedProtocols}.
     *   2. The expected value returned by {@code getExcludedProtocols}
     *      (null is represented by {@code null}).
     */
    private static Stream<Arguments> excludedProtocolsProvider() {
        return Stream.of(// Empty string
        Arguments.of("", ""), // Normal comma‑separated list
        Arguments.of("TLSv1,TLSv1.1", "TLSv1,TLSv1.1"), // Null value
        Arguments.of(null, null), // Whitespace only
        Arguments.of("   ", "   "), // Leading and trailing commas
        Arguments.of(",TLSv1,TLSv1.2,", ",TLSv1,TLSv1.2,"), // Spaces around commas
        Arguments.of("TLSv1 , TLSv1.1 ,TLSv1.2", "TLSv1 , TLSv1.1 ,TLSv1.2"), // Duplicate entries
        Arguments.of("TLSv1,TLSv1,TLSv1.1", "TLSv1,TLSv1,TLSv1.1"), // Single protocol value
        Arguments.of("TLSv1.3", "TLSv1.3"), // Very long list of protocols
        Arguments.of("TLSv1,TLSv1.1,TLSv1.2,TLSv1.3,SSLv2,SSLv3,DTLSv1,DTLSv1.2,DTLSv1.3", "TLSv1,TLSv1.1,TLSv1.2,TLSv1.3,SSLv2,SSLv3,DTLSv1,DTLSv1.2,DTLSv1.3"));
    }

    @Test
    void getExcludedProtocols_returnsNullWhenNotSet() {
        // Given: a fresh configuration (no call to setExcludedProtocols)
        // When: we retrieve the excluded protocols
        String result = configuration.getExcludedProtocols();
        // Then: the result should be null
        assertNull(result, "Excluded protocols should be null when not configured");
    }

    @Test
    void getExcludedProtocols_returnsValueAfterSet() {
        // Given: a configuration with a specific excluded protocols string
        String expected = "TLSv1,TLSv1.1";
        configuration.setExcludedProtocols(expected);
        // When: we retrieve the excluded protocols
        String actual = configuration.getExcludedProtocols();
        // Then: the getter should return exactly what was set
        assertEquals(expected, actual, "Getter should return the value set via setExcludedProtocols");
    }

    @Test
    void getExcludedProtocols_isUnaffectedByConfigureCall() {
        // Given: a configuration with excluded protocols set
        String expected = "SSLv3";
        configuration.setExcludedProtocols(expected);
        // Create a Mockito mock of SSLConfigurable – the configure method only needs
        // an instance; no specific behavior is required for this test.
        SSLConfigurable mockConfigurable = mock(SSLConfigurable.class);
        // When: we invoke configure (which may internally use the excluded protocols)
        configuration.configure(mockConfigurable);
        // Then: the getter should still return the original value
        assertEquals(expected, configuration.getExcludedProtocols(), "Getter should retain its value after configure() is called");
    }

    @ParameterizedTest(name = "[{index}] setExcludedProtocols(''{0}'') → expected ''{1}''")
    @MethodSource("excludedProtocolsProvider")
    void getExcludedProtocols_variousInputs(String input, String expected) {
        // When: set the value (null is allowed)
        configuration.setExcludedProtocols(input);
        // Then: the getter must return exactly what was stored
        if (expected == null) {
            assertNull(configuration.getExcludedProtocols(), "Expected null when setExcludedProtocols(null) is invoked");
        } else {
            assertEquals(expected, configuration.getExcludedProtocols(), "Getter should return the exact string that was set");
        }
    }

    /**
     * Test the scenario where the property is set twice – the second call must overwrite
     * the first one.
     */
    @Test
    void getExcludedProtocols_overwritesPreviousValue() {
        // First set
        configuration.setExcludedProtocols("TLSv1,TLSv1.1");
        // Overwrite with a new value
        configuration.setExcludedProtocols("TLSv1.2");
        // The getter should reflect the most recent value only
        assertEquals("TLSv1.2", configuration.getExcludedProtocols(), "The second call to setExcludedProtocols should replace the previous value");
    }
}
