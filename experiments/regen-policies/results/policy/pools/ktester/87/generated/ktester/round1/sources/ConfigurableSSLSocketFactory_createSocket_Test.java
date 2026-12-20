package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.net.Socket;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_Test {

    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SSLSocketFactory mockDelegate;

    @Mock
    SSLSocket mockSocket;

    ConfigurableSSLSocketFactory factory;

    @Mock
    SSLSocket mockSslSocket;

    @Mock
    Socket // used for the “delegate returns non‑SSLSocket” case
    mockPlainSocket;

    @BeforeEach
    void setupBeforeEach() {
        // By default the factory is created with both collaborators mocked.
        factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(mockParameters, mockDelegate, mockSslSocket, mockPlainSocket);
    }

//     @Test
//     void createSocket_configuresReturnedSocket() throws IOException {
//         // GIVEN
//         InetAddress remoteAddress = InetAddress.getByName("127.0.0.1");
//         int remotePort = 8443;
//         InetAddress localAddress = InetAddress.getByName("127.0.0.1");
//         int localPort = 0;
//         // The delegate creates the mocked SSLSocket.
//         when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenReturn(mockSocket);
//         // WHEN
//         var result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);
//         // THEN
//         // The socket returned by the factory must be the one produced by the delegate.
//         assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
//         // Verify that the SSLParametersConfiguration was asked to configure the socket.
//         ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
//         verify(mockParameters, times(1)).configure(captor.capture());
//         // The captured SSLConfigurableSocket must wrap the same underlying SSLSocket.
//         SSLConfigurableSocket captured = captor.getValue();
//         assertNotNull(captured, "Captured SSLConfigurableSocket should not be null");
//         // Use reflection to obtain the underlying SSLSocket from the wrapper.
//         Field socketField = Arrays.stream(captured.getClass().getDeclaredFields()).filter(f -> SSLSocket.class.isAssignableFrom(f.getType())).findFirst().orElseThrow(() -> new AssertionError("No SSLSocket field found in SSLConfigurableSocket"));
//         socketField.setAccessible(true);
//         Object underlying = socketField.get(captured);
//         assertSame(mockSocket, underlying, "SSLConfigurableSocket should wrap the socket returned by the delegate");
//     }

    /* --------------------------------------------------------------
     *  Remote address is null – delegate should reject the call.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullRemoteAddress_propagatesException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = null;
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new NullPointerException("address is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort), "Expected NullPointerException when remote address is null");
        // No configuration should have been attempted.
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Null local address – accepted by the delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullLocalAddress_configurationApplied() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenReturn(mockSslSocket);
        // WHEN
        var result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);
        // THEN
        assertSame(mockSslSocket, result);
        verify(mockParameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }

    /* --------------------------------------------------------------
     *  Invalid remote port (negative) – delegate throws.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_negativeRemotePort_propagatesException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = -1;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IllegalArgumentException("port out of range"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Invalid remote port (exceeds 65535) – delegate throws.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_remotePortTooLarge_propagatesException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 70000;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IllegalArgumentException("port out of range"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Invalid local port (negative) – delegate throws.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_negativeLocalPort_propagatesException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = -5;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IllegalArgumentException("localPort out of range"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Invalid local port (exceeds 65535) – delegate throws.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_localPortTooLarge_propagatesException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 70000;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IllegalArgumentException("localPort out of range"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Delegate throws IOException – should be propagated.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsIOException_propagates() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("unreachable.host");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IOException("network error"));
        // WHEN / THEN
        assertThrows(IOException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Delegate returns a plain Socket (not an SSLSocket) – ClassCastException.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateReturnsNonSSLSocket_throwsClassCastException() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).// plain Socket, not SSLSocket
        thenReturn(mockPlainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        // No configuration should happen because we never reach the configure call.
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  parameters.configure throws an unchecked exception – should bubble up.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenReturn(mockSslSocket);
        doThrow(new RuntimeException("configuration failed")).when(mockParameters).configure(any(SSLConfigurableSocket.class));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        assertEquals("configuration failed", ex.getMessage());
        // The delegate was called, but the exception prevented normal return.
        verify(mockDelegate, times(1)).createSocket(remoteAddress, remotePort, localAddress, localPort);
    }

    /* --------------------------------------------------------------
     *  Factory constructed with a null delegate – NPE on delegate call.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullDelegate_throwsNullPointerException() throws IOException {
        // Re‑create factory with a null delegate.
        factory = new ConfigurableSSLSocketFactory(mockParameters, null);
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        // No interaction with parameters because we never reach the configure step.
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Factory constructed with null parameters – NPE during configure().
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullParameters_throwsNullPointerExceptionDuringConfigure() throws IOException {
        // Re‑create factory with null parameters.
        factory = new ConfigurableSSLSocketFactory(null, mockDelegate);
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenReturn(mockSslSocket);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        // Verify that delegate was indeed called.
        verify(mockDelegate, times(1)).createSocket(remoteAddress, remotePort, localAddress, localPort);
    }

    /* --------------------------------------------------------------
     *  Delegate throws SecurityException – should propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsSecurityException_propagates() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        assertThrows(SecurityException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }

    /* --------------------------------------------------------------
     *  Delegate rejects null local address with IllegalArgumentException.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateRejectsNullLocalAddress_propagates() throws IOException {
        // GIVEN
        InetAddress remoteAddress = InetAddress.getByName("example.com");
        int remotePort = 443;
        InetAddress localAddress = null;
        int localPort = 0;
        when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort)).thenThrow(new IllegalArgumentException("localAddress may not be null"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(remoteAddress, remotePort, localAddress, localPort));
        verifyNoInteractions(mockParameters);
    }
}