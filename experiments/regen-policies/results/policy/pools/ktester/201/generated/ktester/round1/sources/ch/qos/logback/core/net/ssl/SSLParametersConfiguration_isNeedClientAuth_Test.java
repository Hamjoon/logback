package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link SSLParametersConfiguration#isNeedClientAuth()} and related behaviour.
 */
@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isNeedClientAuth_Test {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable mockConfigurable;   // a mock of the dependent interface

    /**
     * Minimal interface used by the tests. In the real Logback code‑base this
     * interface contains many more SSL‑related setters.
     */
    interface SSLConfigurable {
        void setNeedClientAuth(Boolean needClientAuth);
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // required by the base class
//         configuration.setContext(new ContextBase());
    }

    private static Stream<Arguments> provideNeedClientAuthValues() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(Boolean.TRUE, Boolean.TRUE),
                Arguments.of(Boolean.FALSE, Boolean.FALSE)
        );
    }

    @Test
    void isNeedClientAuth_returnsNullWhenNotSet() {
        // Given: a freshly created configuration (no needClientAuth set)
        // When:
        Boolean result = configuration.isNeedClientAuth();
        // Then:
        assertNull(result, "Expected needClientAuth to be null when not set");
    }

    @Test
    void isNeedClientAuth_returnsTrueWhenSetToTrue() {
        // Given:
        configuration.setNeedClientAuth(Boolean.TRUE);
        // When:
        Boolean result = configuration.isNeedClientAuth();
        // Then:
        assertEquals(Boolean.TRUE, result, "Expected needClientAuth to be true");
    }

    @Test
    void isNeedClientAuth_returnsFalseWhenSetToFalse() {
        // Given:
        configuration.setNeedClientAuth(Boolean.FALSE);
        // When:
        Boolean result = configuration.isNeedClientAuth();
        // Then:
        assertEquals(Boolean.FALSE, result, "Expected needClientAuth to be false");
    }

//     @Test
//     void configure_callsSetNeedClientAuthWhenValueIsTrue() {
//         // Given:
//         configuration.setNeedClientAuth(Boolean.TRUE);
//         // When:
//         configuration.configure(mockConfigurable);
//         // Then:
//         verify(mockConfigurable, times(1)).setNeedClientAuth(Boolean.TRUE);
//     }

//     @Test
//     void configure_doesNotCallSetNeedClientAuthWhenValueIsNull() {
//         // Given: needClientAuth left as null (default)
//         // When:
//         configuration.configure(mockConfigurable);
//         // Then:
//         verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
//     }

//     @Test
//     void configure_callsSetNeedClientAuthWhenValueIsFalse() {
//         // Given:
//         configuration.setNeedClientAuth(Boolean.FALSE);
//         // When:
//         configuration.configure(mockConfigurable);
//         // Then:
//         verify(mockConfigurable, times(1)).setNeedClientAuth(Boolean.FALSE);
//     }

    @Test
    void resetToNullAfterPreviousTrue() {
        configuration.setNeedClientAuth(Boolean.TRUE);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(),
                "After resetting to null, needClientAuth should be null");
    }

    @Test
    void resetToNullAfterPreviousFalse() {
        configuration.setNeedClientAuth(Boolean.FALSE);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(),
                "After resetting to null, needClientAuth should be null");
    }

    @Test
    void repeatedNullAssignmentsLeaveStateUnspecified() {
        configuration.setNeedClientAuth(null);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(),
                "Multiple null assignments should keep needClientAuth unspecified");
    }

    @Test
    void toggleNeedClientAuthMultipleTimes() {
        configuration.setNeedClientAuth(Boolean.TRUE);
        configuration.setNeedClientAuth(Boolean.FALSE);
        configuration.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isNeedClientAuth(),
                "The final value after toggling should be true");
    }

    @Test
    void wantClientAuthDoesNotAffectNeedClientAuth_nullAfterWant() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(),
                "Clearing needClientAuth after setting wantClientAuth should still be null");
    }

    @Test
    void wantClientAuthDoesNotAffectNeedClientAuth_trueWhenSet() {
        configuration.setWantClientAuth(Boolean.FALSE);
        configuration.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isNeedClientAuth(),
                "needClientAuth should be true regardless of wantClientAuth being false");
    }

    @Test
    void setNeedClientAuthAfterWantClientAuthTrue() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setNeedClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isNeedClientAuth(),
                "needClientAuth should reflect the value set after wantClientAuth");
    }

    @Test
    void distinctBooleanInstanceTrueIsStoredCorrectly() {
        configuration.setNeedClientAuth(new Boolean(true));
        assertEquals(Boolean.TRUE, configuration.isNeedClientAuth(),
                "A distinct Boolean(true) instance should be stored as true");
    }

    @Test
    void distinctBooleanInstanceFalseIsStoredCorrectly() {
        configuration.setNeedClientAuth(new Boolean(false));
        assertEquals(Boolean.FALSE, configuration.isNeedClientAuth(),
                "A distinct Boolean(false) instance should be stored as false");
    }

    @ParameterizedTest(name = "[{index}] setNeedClientAuth({0}) → expected {1}")
    @MethodSource("provideNeedClientAuthValues")
    void parameterizedNeedClientAuth(Boolean input, Boolean expected) {
        configuration.setNeedClientAuth(input);
        assertEquals(expected, configuration.isNeedClientAuth(),
                "isNeedClientAuth should return the value that was set");
    }
}