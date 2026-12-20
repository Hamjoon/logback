package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase and expects a context;
        // providing a simple ContextBase is sufficient for the unit‑test scope.
        configuration.setContext(new ContextBase());
    }

    /**
     * Supplies the data for {@link #getExcludedProtocols_variousScenarios}.
     */
    private static Stream<Arguments> excludedProtocolsProvider() {
        return Stream.of(// 1. Default state – already covered by a dedicated test, but kept for completeness
        Arguments.of(null, null, "When a new SSLParametersConfiguration instance is created and no excluded protocols are set, getExcludedProtocols() should return null."), // 2. Empty string
        Arguments.of("", "", "After calling setExcludedProtocols(\"\") on a fresh instance, getExcludedProtocols() should return an empty string."), // 3. Single protocol
        Arguments.of("TLSv1.2", "TLSv1.2", "When a single protocol value \"TLSv1.2\" is set via setExcludedProtocols, getExcludedProtocols() must return exactly that string."), // 4. Multiple protocols, comma‑separated
        Arguments.of("TLSv1,TLSv1.1", "TLSv1,TLSv1.1", "When multiple protocol names are provided as a comma‑separated list (\"TLSv1,TLSv1.1\"), the getter should return the same list unchanged."), // 5. Whitespace around tokens
        Arguments.of(" TLSv1 , TLSv1.1 ", " TLSv1 , TLSv1.1 ", "If the excluded protocols string contains leading/trailing spaces and spaces around commas, the getter should preserve the exact string that was set."), // 6. Reset to null
        Arguments.of(null, null, "Calling setExcludedProtocols(null) should reset the field to null, therefore getExcludedProtocols() must return null."));
    }

    @Test
    void getExcludedProtocols_returnsNullWhenNotSet() {
        // When the property has never been set, the getter should return null.
        assertNull(configuration.getExcludedProtocols(), "Expected excludedProtocols to be null before any configuration");
    }

    @Test
    void getExcludedProtocols_returnsValueAfterSet() {
        // Arrange
        String expected = "TLSv1,TLSv1.1";
        // Act
        configuration.setExcludedProtocols(expected);
        String actual = configuration.getExcludedProtocols();
        // Assert
        assertEquals(expected, actual, "The getter should return exactly the value supplied to the setter");
    }

    @Test
    void getExcludedProtocols_allowsEmptyString() {
        // An empty string is a valid value – the getter should return it unchanged.
        configuration.setExcludedProtocols("");
        assertEquals("", configuration.getExcludedProtocols(), "The getter should return an empty string when that is what was set");
    }

    @Test
    void getExcludedProtocols_allowsWhitespaceString() {
        // Whitespace should be preserved – the class does not trim the value.
        String whitespace = "   ";
        configuration.setExcludedProtocols(whitespace);
        assertEquals(whitespace, configuration.getExcludedProtocols(), "The getter should return the exact whitespace string that was set");
    }

    /**
     * Parameterized test that covers the exhaustive set of scenarios described
     * in the JSON test case list. Each argument consists of:
     * <ul>
     *   <li>value to pass to {@code setExcludedProtocols}</li>
     *   <li>expected result from {@code getExcludedProtocols}</li>
     *   <li>human‑readable description (used as the display name)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("excludedProtocolsProvider")
    void getExcludedProtocols_variousScenarios(String setValue, String expected, String description) {
        // Act: apply the setter (null is a valid argument)
        configuration.setExcludedProtocols(setValue);
        // Assert: the getter must return exactly what was set (including null)
        assertEquals(expected, configuration.getExcludedProtocols(), () -> "Failed scenario: " + description);
    }
}