package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the template, though not strictly needed
@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getHostnameVerification_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase, which requires a context.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        configuration = null;
    }

    /**
     * Provides a set of state‑transition scenarios.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a {@link Consumer} that performs a series of {@code setHostnameVerification}
     *       calls on the supplied {@link SSLParametersConfiguration} instance, and</li>
     *   <li>the expected boolean result of {@code getHostnameVerification()} after the
     *       sequence.</li>
     * </ul>
     */
    private static Stream<Arguments> hostnameVerificationStateTransitions() {
        return Stream.of(// true → false → get => false
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> {
            cfg.setHostnameVerification(true);
            cfg.setHostnameVerification(false);
        }, false, "Set true then false, expect false"), // false → true → get => true
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> {
            cfg.setHostnameVerification(false);
            cfg.setHostnameVerification(true);
        }, true, "Set false then true, expect true"), // true → true → get => true (idempotent)
        Arguments.of((Consumer<SSLParametersConfiguration>) cfg -> {
            cfg.setHostnameVerification(true);
            cfg.setHostnameVerification(true);
        }, true, "Set true twice, expect true"));
    }

    @Test
    void whenHostnameVerificationNotSet_thenReturnsFalse() {
        // Given: a freshly created configuration (hostnameVerification == null)
        // When
        boolean result = configuration.getHostnameVerification();
        // Then
        assertFalse(result, "Expected false when hostnameVerification is not explicitly set");
    }

    @Test
    void whenHostnameVerificationSetToTrue_thenReturnsTrue() {
        // Given
        configuration.setHostnameVerification(true);
        // When
        boolean result = configuration.getHostnameVerification();
        // Then
        assertTrue(result, "Expected true after setting hostnameVerification to true");
    }

    @Test
    void whenHostnameVerificationSetToFalse_thenReturnsFalse() {
        // Given
        configuration.setHostnameVerification(false);
        // When
        boolean result = configuration.getHostnameVerification();
        // Then
        assertFalse(result, "Expected false after setting hostnameVerification to false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("hostnameVerificationStateTransitions")
    void whenHostnameVerificationStateTransitions_thenReflectsLastSetValue(Consumer<SSLParametersConfiguration> stateChanger, boolean expected, String description) {
        // Apply the sequence of set calls defined by the test case
        stateChanger.accept(configuration);
        // Retrieve the value after the state changes
        boolean actual = configuration.getHostnameVerification();
        // Verify that the method reflects the last value that was set
        assertEquals(expected, actual, () -> "State transition failed: " + description);
    }
}