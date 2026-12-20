package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.extension.ExtendWith;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.*;
import org.mockito.Mock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_4_Test {

    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    parameters;

    @Mock
    SSLSocketFactory // delegate that actually creates the socket
    delegate;

    @Mock
    SSLSocket // socket returned by the delegate
    mockSocket;

    @Test
    void createSocket_configuresParametersAndReturnsDelegateSocket() throws IOException, UnknownHostException {
        // ---------- given ----------
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        // the delegate should return our mocked SSLSocket
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        // the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        // ---------- when ----------
        Socket result = factory.createSocket(host, port, localHost, localPort);
        // ---------- then ----------
        // the socket returned by the factory must be the exact socket the delegate created
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        // the configuration object must have been asked to configure the socket exactly once
        verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }

    /* --------------------------------------------------------------
     *  Delegate returns a plain Socket → ClassCastException.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateReturnsPlainSocket_throwsClassCastException() throws IOException {
        String host = "plain-socket.com";
        int port = 80;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        Socket plainSocket = mock(Socket.class);
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(plainSocket);
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port, localHost, localPort), "Casting a non‑SSLSocket should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Delegate throws IOException → propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsIOException_propagates() throws IOException {
        String host = "io-error.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IOException("delegate IO error"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        IOException ex = assertThrows(IOException.class, () -> factory.createSocket(host, port, localHost, localPort));
        assertEquals("delegate IO error", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Delegate throws UnknownHostException → propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsUnknownHostException_propagates() throws IOException {
        String host = "unknown.host";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new UnknownHostException("unknown host"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  parameters.configure throws RuntimeException → propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        String host = "config-failure.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        doThrow(new RuntimeException("config failure")).when(parameters).configure(any());
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createSocket(host, port, localHost, localPort));
        assertEquals("config failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Negative port → IllegalArgumentException from delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_negativePort_delegateThrowsIllegalArgumentException() throws IOException {
        String host = "example.com";
        int port = -1;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("negative port"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Port > 65535 → IllegalArgumentException from delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_portTooLarge_delegateThrowsIllegalArgumentException() throws IOException {
        String host = "example.com";
        int port = 70000;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("port out of range"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Null host → UnknownHostException from delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullHost_delegateThrowsUnknownHostException() throws IOException {
        String host = null;
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(isNull(String.class), eq(port), eq(localHost), eq(localPort))).thenThrow(new UnknownHostException("host is null"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Null localHost → successful creation and configuration.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullLocalHost_successful() throws IOException, UnknownHostException {
        String host = "example.com";
        int port = 443;
        InetAddress localHost = null;
        int localPort = 0;
        when(delegate.createSocket(host, port, null, localPort)).thenReturn(mockSocket);
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        Socket result = factory.createSocket(host, port, null, localPort);
        assertSame(mockSocket, result);
        verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }

    /* --------------------------------------------------------------
     *  Delegate returns null → NullPointerException when configuring.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateReturnsNull_throwsNullPointerException() throws IOException {
        String host = "null-socket.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(null);
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Parameters field is null → NullPointerException on configure().
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullParameters_throwsNullPointerException() throws IOException, UnknownHostException {
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(null, delegate);
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Delegate field is null → NullPointerException when invoking delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullDelegate_throwsNullPointerException() throws IOException, UnknownHostException {
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, null);
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Delegate throws unchecked IllegalStateException → propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsUncheckedRuntimeException_propagates() throws IOException {
        String host = "runtime-error.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalStateException("illegal state"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.createSocket(host, port, localHost, localPort));
        assertEquals("illegal state", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Delegate throws SecurityException → propagate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsSecurityException_propagates() throws IOException {
        String host = "secure.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new SecurityException("security violation"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(SecurityException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Negative localPort → IllegalArgumentException from delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_negativeLocalPort_delegateThrowsIllegalArgumentException() throws IOException {
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = -5;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("negative localPort"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  Empty host string → UnknownHostException from delegate.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_emptyHostString_delegateThrowsUnknownHostException() throws IOException {
        String host = "";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(eq(host), eq(port), eq(localHost), eq(localPort))).thenThrow(new UnknownHostException("empty host"));
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port, localHost, localPort));
    }

    /* --------------------------------------------------------------
     *  parameters.configure is a no‑op – ensure the same socket instance is returned.
     * -------------------------------------------------------------- */
    @Test
    void createSocket_parametersNoOp_returnsSameSocket() throws IOException, UnknownHostException {
        String host = "noop-config.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        // configure does nothing (default Mockito behaviour)
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        Socket result = factory.createSocket(host, port, localHost, localPort);
        assertSame(mockSocket, result);
        verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }
}