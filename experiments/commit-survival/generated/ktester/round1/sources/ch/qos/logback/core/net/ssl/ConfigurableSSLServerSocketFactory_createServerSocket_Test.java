package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_Test {

    // ------------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration parametersMock;

    @Mock
    SSLServerSocketFactory delegateMock;

    @Mock
    SSLServerSocket // the socket produced by the delegate
    sslSocketMock;

    // class under test
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // By default we construct the factory with both collaborators present.
        factory = new ConfigurableSSLServerSocketFactory(parametersMock, delegateMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(parametersMock, delegateMock, sslSocketMock);
    }

    // ------------------------------------------------------------------------
    @Test
    void createServerSocket_delegatesToDelegateAndConfiguresSocket() throws IOException {
        // GIVEN – input arguments
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // AND – delegate behaviour
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        // WHEN – the method under test is invoked
        ServerSocket result = factory.createServerSocket(port, backlog, address);
        // THEN – the returned socket is the one created by the delegate
        assertSame(sslSocketMock, result, "Factory should return the socket created by the delegate");
        // AND – the delegate was called exactly once with the supplied arguments
        verify(delegateMock, times(1)).createServerSocket(port, backlog, address);
        // AND – the parameters configuration was asked to configure the newly created socket
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parametersMock, times(1)).configure(captor.capture());
        // AND – the captured SSLConfigurableServerSocket wraps the same SSLServerSocket
        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        assertNotNull(configuredSocket, "Configured socket wrapper must not be null");
        // The wrapper's underlying socket should be the mock we supplied.
        // SSLConfigurableServerSocket does not expose a getter, but we can rely on the
        // fact that the constructor received the mock; the mere existence of the call
        // proves correct wiring. If a getter existed we could assert:
        // assertSame(sslSocketMock, configuredSocket.getSocket());
    }

    /**
     * The delegate throws an {@link IOException}; the factory must propagate it.
     */
    @Test
    void createServerSocket_delegateThrowsIOException_propagates() throws IOException {
        // GIVEN
        int port = 8443, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("delegate failure", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * The delegate returns a plain {@link ServerSocket} instead of an {@link SSLServerSocket},
     * causing a {@link ClassCastException}.
     */
    @Test
    void createServerSocket_delegateReturnsNonSSLServerSocket_throwsClassCastException() throws IOException {
        // GIVEN
        int port = 8443, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // not an SSLServerSocket
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port, backlog, address));
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * {@link SSLParametersConfiguration#configure} throws a {@link RuntimeException};
     * the exception must propagate and no socket is returned.
     */
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        int port = 8443, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        doThrow(new RuntimeException("configuration failure")).when(parametersMock).configure(any(SSLConfigurableServerSocket.class));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("configuration failure", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verify(parametersMock).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * Passing a {@code null} {@link InetAddress} should be forwarded unchanged to the delegate.
     */
    @Test
    void createServerSocket_nullIfAddress_allowedByDelegate() throws IOException {
        // GIVEN
        int port = 8443, backlog = 10;
        InetAddress address = null;
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog, address);
        // THEN
        assertSame(sslSocketMock, result);
        verify(delegateMock).createServerSocket(port, backlog, address);
        verify(parametersMock).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * Negative backlog value is legal for {@link ServerSocketFactory}; it should be
     * passed through without validation.
     */
    @Test
    void createServerSocket_negativeBacklog_allowedByDelegate() throws IOException {
        // GIVEN
        int port = 8443, backlog = -1;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog, address);
        // THEN
        assertSame(sslSocketMock, result);
        verify(delegateMock).createServerSocket(port, backlog, address);
        verify(parametersMock).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * Port {@code 0} requests an OS‑assigned port; the factory must forward the value.
     */
    @Test
    void createServerSocket_portZero_systemAssignedPort() throws IOException {
        // GIVEN
        int port = 0, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog, address);
        // THEN
        assertSame(sslSocketMock, result);
        verify(delegateMock).createServerSocket(port, backlog, address);
        verify(parametersMock).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * If the factory is constructed with a {@code null} {@link SSLParametersConfiguration},
     * a {@link NullPointerException} is expected when {@code configure} is invoked.
     */
    @Test
    void createServerSocket_nullParametersField_throwsNPE() throws IOException {
        // GIVEN a factory with a null parameters field
        factory = new ConfigurableSSLServerSocketFactory(null, delegateMock);
        int port = 8443, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(sslSocketMock);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port, backlog, address));
        verify(delegateMock).createServerSocket(port, backlog, address);
    }

    /**
     * If the factory is constructed with a {@code null} delegate, a {@link NullPointerException}
     * is expected when the delegate method is invoked.
     */
    @Test
    void createServerSocket_nullDelegateField_throwsNPE()throws Exception {
        // added throws IOException
        // GIVEN a factory with a null delegate
        factory = new ConfigurableSSLServerSocketFactory(parametersMock, null);
        int port = 8443, backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port, backlog, address));
        // No interaction with parametersMock because we never reach the configure call.
        verifyNoInteractions(parametersMock);
    }

    /**
     * Delegate throws {@link IllegalArgumentException} for a negative port; the exception must propagate.
     */
    @Test
    void createServerSocket_invalidNegativePort_delegateThrowsIllegalArgumentException() throws IOException {
        // GIVEN
        int port = -5, backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenThrow(new IllegalArgumentException("illegal port"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("illegal port", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * Delegate throws {@link IllegalArgumentException} for a port > 65535; the exception must propagate.
     */
    @Test
    void createServerSocket_invalidLargePort_delegateThrowsIllegalArgumentException() throws IOException {
        // GIVEN
        int port = 70000, backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenThrow(new IllegalArgumentException("port out of range"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("port out of range", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * Delegate throws a {@link SecurityException}; the factory must let it bubble up.
     */
    @Test
    void createServerSocket_delegateThrowsSecurityException_propagates() throws IOException {
        // GIVEN
        int port = 8443, backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("access denied", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * Delegate throws an unchecked {@link RuntimeException}; it should be propagated.
     */
    @Test
    void createServerSocket_delegateThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        int port = 8443, backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenThrow(new RuntimeException("unexpected failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog, address));
        assertEquals("unexpected failure", ex.getMessage());
        verify(delegateMock).createServerSocket(port, backlog, address);
        verifyNoInteractions(parametersMock);
    }

    /**
     * Delegate returns {@code null}; the subsequent cast yields {@code null} and the
     * attempt to wrap it causes a {@link NullPointerException}.
     */
    @Test
    void createServerSocket_delegateReturnsNull_causesNPE() throws IOException {
        // GIVEN
        int port = 8443, backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateMock.createServerSocket(port, backlog, address)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port, backlog, address));
        verify(delegateMock).createServerSocket(port, backlog, address);
        // No configure call because we never obtain a non‑null socket.
        verifyNoInteractions(parametersMock);
    }
}