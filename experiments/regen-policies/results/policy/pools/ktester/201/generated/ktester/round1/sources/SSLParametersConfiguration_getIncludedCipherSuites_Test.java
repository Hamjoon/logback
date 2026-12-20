package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getIncludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase and requires a context.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test resources to clean up.
        configuration = null;
    }

    /**
     * Provides the arguments for {@link #getIncludedCipherSuites_parameterised(...)}.
     *
     * @return a stream of {@link Arguments} – each one represents a test case.
     */
    private static Stream<Arguments> includedCipherSuitesProvider() {
        return Stream.of(// 1️⃣ Default – no setter call.
        Arguments.of(// no‑op
        (Consumer<SSLParametersConfiguration>) cfg -> {
        }, null, "When the SSLParametersConfiguration instance is newly created and no included cipher suites have been set, the getter should return null."), // 2️⃣ Non‑empty valid cipher suite string.
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> cfg.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"), "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "After invoking setIncludedCipherSuites with a non‑empty, valid cipher suite string, getIncludedCipherSuites should return the exact same string."), // 3️⃣ Empty string.
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> cfg.setIncludedCipherSuites(""), "", "When an empty string is supplied to setIncludedCipherSuites, the getter should return an empty string (not null)."), // 4️⃣ Explicit null.
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> cfg.setIncludedCipherSuites(null), null, "If setIncludedCipherSuites is called with null, the getter should return null, reflecting that no cipher suites are included."));
    }

    @Test
    void getIncludedCipherSuites_returnsNullByDefault() {
        // When no value has been set, the getter should return null.
        assertNull(configuration.getIncludedCipherSuites(), "Expected includedCipherSuites to be null before any setter call");
    }

    @Test
    void getIncludedCipherSuites_returnsValueSetViaSetter() {
        // Given
        String cipherSuites = "TLS_AES_128_GCM_SHA256, TLS_AES_256_GCM_SHA384 , TLS_CHACHA20_POLY1305_SHA256";
        configuration.setIncludedCipherSuites(cipherSuites);
        // When
        String result = configuration.getIncludedCipherSuites();
        // Then
        assertEquals(cipherSuites, result, "The getter should return exactly the string supplied to the setter");
    }

    @Test
    void getIncludedCipherSuites_allowsEmptyString() {
        // Empty string is a valid value – the getter should return it unchanged.
        configuration.setIncludedCipherSuites("");
        assertEquals("", configuration.getIncludedCipherSuites(), "Getter should return empty string when it has been set");
    }

    @Test
    void getIncludedCipherSuites_allowsWhitespaceOnlyString() {
        // Whitespace‑only strings are accepted as‑is.
        String whitespace = "   ";
        configuration.setIncludedCipherSuites(whitespace);
        assertEquals(whitespace, configuration.getIncludedCipherSuites(), "Getter should return the whitespace‑only string that was set");
    }

    /**
     * Parameterised test that executes every case described in the JSON input.
     *
     * <ul>
     *   <li>When no setter is called the getter must return {@code null}.</li>
     *   <li>When a non‑empty string is supplied via the setter the same
     *       string must be returned.</li>
     *   <li>When an empty string is supplied the getter must return an empty
     *       string (not {@code null}).</li>
     *   <li>When {@code null} is supplied the getter must return {@code null}.</li>
     * </ul>
     *
     * @param configurator a {@link Consumer} that optionally invokes
     *                     {@code setIncludedCipherSuites(...)} on the
     *                     configuration instance.
     * @param expected     the expected result of {@code getIncludedCipherSuites()}.
     * @param description  a short description used as the assertion message.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("includedCipherSuitesProvider")
    void getIncludedCipherSuites_parameterised(Consumer<SSLParametersConfiguration> configurator, String expected, String description) {
        // Apply the configuration step (may be a no‑op).
        configurator.accept(configuration);
        // Exercise the method under test.
        String actual = configuration.getIncludedCipherSuites();
        // Verify the outcome.
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
