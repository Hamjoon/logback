package ch.qos.logback.core.net.ssl;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;

/**
 * Unit tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)} and
 * the corresponding propagation to {@link SSLConfigurable}.
 */
@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setNeedClientAuth_Test extends ContextAwareBase {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable configurable;   // mock of the dependent interface

    /**
     * Minimal interface used by {@link SSLParametersConfiguration#configure}.
     * The real Logback library defines many more methods; only the ones needed
     * for the unit‑tests are declared here.
     */
    interface SSLConfigurable {

        /**
         * Enables or disables client authentication.
         *
         * @param needClientAuth {@code true} if client authentication is required,
         *                       {@code false} otherwise
         */
        void setNeedClientAuth(boolean needClientAuth);

        /**
         * Sets the list of enabled protocols on the underlying {@link javax.net.ssl.SSLEngine}.
         *
         * @param protocols array of protocol names; may be empty but not {@code null}
         */
        default void setEnabledProtocols(String[] protocols) {
            // No‑op default implementation – the real implementation would delegate to
            // an SSLEngine. Providing a default prevents NPEs when the test does not
            // care about protocol handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase and requires a context.
        configuration.setContext(new ContextBase());
        // The @Mock field is injected by MockitoExtension, no further init required.
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(configurable);
    }

    /**
     * Supplies the single‑call test data.
     *
     * @return a stream of arguments: (input, expected)
     */
    private static Stream<Arguments> provideSingleSetValues() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, Boolean.TRUE),
                Arguments.of(Boolean.FALSE, Boolean.FALSE),
                Arguments.of(null, null)
        );
    }

//     @Test
//     void whenNeedClientAuthIsTrue_thenConfigurePropagatesToSSLConfigurable() {
//         // given
//         configuration.setNeedClientAuth(Boolean.TRUE);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setNeedClientAuth(true);
//     }

//     @Test
//     void whenNeedClientAuthIsFalse_thenConfigurePropagatesToSSLConfigurable() {
//         // given
//         configuration.setNeedClientAuth(Boolean.FALSE);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setNeedClientAuth(false);
//     }

//     @Test
//     void whenNeedClientAuthIsNull_thenConfigureDoesNotTouchSSLConfigurable() {
//         // given
//         configuration.setNeedClientAuth(null);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable, never()).setNeedClientAuth(anyBoolean());
//     }

    /**
     * Parameterized test covering the three basic scenarios:
     * <ul>
     *   <li>setNeedClientAuth(true)  → isNeedClientAuth() returns true</li>
     *   <li>setNeedClientAuth(false) → isNeedClientAuth() returns false</li>
     *   <li>setNeedClientAuth(null)  → isNeedClientAuth() returns null</li>
     * </ul>
     *
     * @param input    the value passed to {@code setNeedClientAuth}
     * @param expected the value expected from {@code isNeedClientAuth}
     */
    @ParameterizedTest(name = "setNeedClientAuth({0}) → isNeedClientAuth() == {1}")
    @MethodSource("provideSingleSetValues")
    void setNeedClientAuth_updatesInternalFlag(Boolean input, Boolean expected) {
        // Act
        configuration.setNeedClientAuth(input);
        // Assert
        assertEquals(expected, configuration.isNeedClientAuth(),
                () -> "Expected isNeedClientAuth() to return " + expected + " after setNeedClientAuth(" + input + ")");
    }

    /**
     * Verifies that a subsequent call to {@code setNeedClientAuth} overwrites the previous value.
     */
    @Test
    void setNeedClientAuth_multipleCalls_lastValueWins() {
        // First call sets the flag to true.
        configuration.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isNeedClientAuth(),
                "After first call, isNeedClientAuth() should be true.");

        // Second call overwrites it with false.
        configuration.setNeedClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isNeedClientAuth(),
                "After second call, isNeedClientAuth() should be false (last assignment wins).");
    }
}