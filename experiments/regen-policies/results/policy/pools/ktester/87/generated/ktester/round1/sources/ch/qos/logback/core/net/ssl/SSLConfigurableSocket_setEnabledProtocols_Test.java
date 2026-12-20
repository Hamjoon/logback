package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledProtocols_Test {

    /**
     * Mocked delegate socket used by the wrapper.
     */
    private SSLSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockDelegate = mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to ensure a clean state for the next test.
        reset(mockDelegate);
    }

//     private static Stream<Arguments> validProtocolArraysProvider() {
//         return Stream.of(// typical list
//         new String[] { "TLSv1.2", "TLSv1.3" }, // empty array
//         new String[0], // duplicate entries
//         new String[] { "TLSv1.2", "TLSv1.2" });
//     }

    @Test
    void setEnabledProtocols_delegatesCallToUnderlyingSocket() {
        // given
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        // when
        sslConfigurableSocket.setEnabledProtocols(protocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    void setEnabledProtocols_withEmptyArray_delegatesCall() {
        // given
        String[] empty = new String[0];
        // when
        sslConfigurableSocket.setEnabledProtocols(empty);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(empty);
    }

    @Test
    void setEnabledProtocols_withNullArray_throwsNullPointerException() {
        // given
        String[] nullArray = null;
        // Simulate the real SSLSocket behaviour.
        doThrow(new NullPointerException("protocols is null")).when(mockDelegate).setEnabledProtocols(nullArray);
        // when / then
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setEnabledProtocols(nullArray));
        // The call *was* made, but the exception is the expected outcome.
        verify(mockDelegate, times(1)).setEnabledProtocols(nullArray);
    }

    @Test
    void setEnabledProtocols_duplicateEntries_forwardedUnchanged() {
        // given
        String[] duplicate = new String[] { "TLSv1.2", "TLSv1.2" };
        // when
        sslConfigurableSocket.setEnabledProtocols(duplicate);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(duplicate);
    }

    @Test
    void setEnabledProtocols_unsupportedProtocol_throwsIllegalArgumentException() {
        // given
        String[] protocols = new String[] { "SSLv2" };
        doThrow(new IllegalArgumentException("Unsupported protocol")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_mixedSupportedAndUnsupported_throwsIllegalArgumentException() {
        // given
        String[] protocols = new String[] { "TLSv1.2", "SSLv3" };
        doThrow(new IllegalArgumentException("Mixed protocols not allowed")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_delegateThrowsRuntimeException_propagates() {
        // given
        String[] protocols = new String[] { "TLSv1.2" };
        doThrow(new RuntimeException("Internal error")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        assertEquals("Internal error", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_socketClosed_throwsIllegalStateException() {
        // given
        String[] protocols = new String[] { "TLSv1.2" };
        doThrow(new IllegalStateException("Socket is closed")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_arrayWithNullElement_throwsNullPointerException() {
        // given
        String[] protocols = new String[] { null, "TLSv1.2" };
        doThrow(new NullPointerException("null element in array")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_arrayWithEmptyString_throwsIllegalArgumentException() {
        // given
        String[] protocols = new String[] { "" };
        doThrow(new IllegalArgumentException("Empty protocol name")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_securityException_propagates() {
        // given
        String[] protocols = new String[] { "TLSv1.2" };
        doThrow(new SecurityException("Operation not permitted")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        // when / then
        assertThrows(SecurityException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    /**
     * Groups {@code setEnabledProtocols_validProtocols},
     * {@code setEnabledProtocols_duplicateEntries} and
     * {@code setEnabledProtocols_emptyArray} – all expect a successful
     * delegation without an exception.
     */
    @ParameterizedTest(name = "{index} => protocols={0}")
    @MethodSource("validProtocolArraysProvider")
    void setEnabledProtocols_successfulDelegation(String[] protocols) {
        // when
        sslConfigurableSocket.setEnabledProtocols(protocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
        // reset mock for the next iteration
        reset(mockDelegate);
    }
}