package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isNeedClientAuth_Test {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable // mock of the configurable object used by configure()
    socket;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Lenient stubbings – they are required only for the configure() tests.
        lenient().when(socket.getSupportedProtocols()).thenReturn(new String[0]);
        lenient().when(socket.getDefaultProtocols()).thenReturn(new String[0]);
        lenient().when(socket.getSupportedCipherSuites()).thenReturn(new String[0]);
        lenient().when(socket.getDefaultCipherSuites()).thenReturn(new String[0]);
    }

    private static Stream<Arguments> needClientAuthValuesProvider() {
        return Stream.of(Arguments.of(null, null, "Default state – null"), Arguments.of(true, true, "Set to true"), Arguments.of(false, false, "Set to false"), Arguments.of(null, null, "Explicitly reset to null"));
    }

    @Test
    void whenNeedClientAuthNotSet_isNeedClientAuthReturnsNull() {
        // Default state – the field has never been initialised.
        assertNull(configuration.isNeedClientAuth(), "isNeedClientAuth() should return null when the flag has not been set");
    }

    @Test
    void whenNeedClientAuthSetToTrue_isNeedClientAuthReturnsTrue() {
        configuration.setNeedClientAuth(true);
        assertTrue(configuration.isNeedClientAuth(), "isNeedClientAuth() should return true after setNeedClientAuth(true)");
    }

    @Test
    void configureCallsSetNeedClientAuthWhenFlagIsTrue() {
        configuration.setNeedClientAuth(true);
        configuration.configure(socket);
        // Verify that configure() propagates the flag to the socket.
        verify(socket, times(1)).setNeedClientAuth(true);
    }

    @Test
    void configureDoesNotCallSetNeedClientAuthWhenFlagIsNull() {
        // Do NOT set need‑client‑auth – it stays null.
        configuration.configure(socket);
        // The socket should never receive a call to setNeedClientAuth().
        verify(socket, never()).setNeedClientAuth(anyBoolean());
    }

    @Test
    void whenNeedClientAuthSetToFalse_isNeedClientAuthReturnsFalse() {
        configuration.setNeedClientAuth(false);
        assertFalse(configuration.isNeedClientAuth(), "isNeedClientAuth() should return false after setNeedClientAuth(false)");
    }

    @Test
    void whenNeedClientAuthSetToNull_isNeedClientAuthReturnsNull() {
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(), "isNeedClientAuth() should return null after explicit setNeedClientAuth(null)");
    }

    @Test
    void configureCallsSetNeedClientAuthWhenFlagIsFalse() {
        configuration.setNeedClientAuth(false);
        configuration.configure(socket);
        verify(socket, times(1)).setNeedClientAuth(false);
    }

    @Test
    void stateTransitions_sequenceTrueThenFalse_thenTrue() {
        configuration.setNeedClientAuth(true);
        configuration.setNeedClientAuth(false);
        configuration.setNeedClientAuth(true);
        assertTrue(configuration.isNeedClientAuth(), "Final state should be true after true → false → true sequence");
    }

    @Test
    void stateTransitions_setTrueThenResetToNull() {
        configuration.setNeedClientAuth(true);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(), "After resetting to null, isNeedClientAuth() must return null");
    }

    @Test
    void stateTransitions_setFalseThenResetToNull() {
        configuration.setNeedClientAuth(false);
        configuration.setNeedClientAuth(null);
        assertNull(configuration.isNeedClientAuth(), "After resetting to null from false, isNeedClientAuth() must return null");
    }

    @Test
    void wantClientAuthDoesNotAffectNeedClientAuth() {
        // Set want‑client‑auth first; need‑client‑auth stays untouched.
        configuration.setWantClientAuth(true);
        assertNull(configuration.isNeedClientAuth(), "Setting wantClientAuth must not change needClientAuth (should stay null)");
        // Now set needClientAuth and verify it is independent.
        configuration.setNeedClientAuth(true);
        assertTrue(configuration.isNeedClientAuth(), "needClientAuth should be true after explicit set, independent of wantClientAuth");
    }

    @Test
    void needClientAuthRemainsTrueWhenWantClientAuthSetLater() {
        configuration.setNeedClientAuth(true);
        // change the other flag
        configuration.setWantClientAuth(false);
        assertTrue(configuration.isNeedClientAuth(), "needClientAuth must stay true when wantClientAuth is changed");
    }

    @Test
    void needClientAuthStoresNewBooleanInstanceUnchanged() {
        // deliberately using constructor
        Boolean bool = new Boolean(true);
        configuration.setNeedClientAuth(bool);
        assertSame(bool, configuration.isNeedClientAuth(), "The same Boolean instance should be stored and returned");
    }

    @ParameterizedTest(name = "{index}: setNeedClientAuth({0}) → isNeedClientAuth() == {1} ({2})")
    @MethodSource("needClientAuthValuesProvider")
    void parameterisedSetAndGetNeedClientAuth(Boolean setValue, Boolean expected, String description) {
        configuration.setNeedClientAuth(setValue);
        assertEquals(expected, configuration.isNeedClientAuth(), "isNeedClientAuth() should match the value set (" + description + ")");
    }
}
