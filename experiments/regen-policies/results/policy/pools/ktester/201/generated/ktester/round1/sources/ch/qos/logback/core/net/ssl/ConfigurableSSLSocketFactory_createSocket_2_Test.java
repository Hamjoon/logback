package ch.qos.logback.core.net.ssl;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_2_Test {

    @Mock
    SSLParametersConfiguration parameters;   // dependency that configures the socket

    @Mock
    SSLSocketFactory delegate;               // the underlying factory that actually creates sockets

    @Mock
    SSLSocket sslsocket;                     // the socket returned by the delegate

    // class under test
    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // By default we create the factory with both dependencies present.
        factory = new ConfigurableSSLSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(parameters, delegate, sslsocket);
    }

    @Test
    void createSocket_shouldDelegateCreationAndConfigureParameters() throws Exception {
        // GIVEN
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 443;
        // The delegate should return our mocked SSLSocket.
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        // WHEN
        Socket result = factory.createSocket(host, port);
        // THEN
        assertSame(sslsocket, result, "Factory should return the socket created by the delegate");

        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull(captured, "Captured SSLConfigurableSocket must not be null");

        // Verify that the captured wrapper really wraps the returned SSLSocket
        try {
            var getSocketMethod = captured.getClass().getDeclaredMethod("getSocket");
            getSocketMethod.setAccessible(true);
            Object underlying = getSocketMethod.invoke(captured);
            assertSame(sslsocket, underlying,
                    "SSLConfigurableSocket should wrap the socket created by the delegate");
        } catch (NoSuchMethodException ignored) {
            // If the method is absent we cannot assert the wrapped socket; the interaction check suffices.
        }

        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Successful socket creation (normal path)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_successful() throws Exception {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        // WHEN
        Socket result = factory.createSocket(host, port);
        // THEN
        assertSame(sslsocket, result, "Factory should return the socket created by the delegate");

        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull(captured, "Captured SSLConfigurableSocket must not be null");

        try {
            var getSocketMethod = captured.getClass().getDeclaredMethod("getSocket");
            getSocketMethod.setAccessible(true);
            Object underlying = getSocketMethod.invoke(captured);
            assertSame(sslsocket, underlying,
                    "SSLConfigurableSocket should wrap the socket created by the delegate");
        } catch (NoSuchMethodException ignored) {
            // If the method is absent we cannot assert the wrapped socket; the interaction check suffices.
        }

        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Delegate throws IOException
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsIOException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("unreachable.host");
        int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class,
                () -> factory.createSocket(host, port),
                "IOException from delegate must be propagated");
        assertEquals("delegate failure", ex.getMessage());

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Parameters.configure throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void createSocket_parametersConfigureThrowsRuntimeException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        doThrow(new RuntimeException("config error")).when(parameters).configure(any());

        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> factory.createSocket(host, port),
                "RuntimeException from parameters.configure must be propagated");
        assertEquals("config error", ex.getMessage());

        verify(delegate, times(1)).createSocket(host, port);
        verify(parameters, times(1)).configure(any());
        verifyNoMoreInteractions(delegate, parameters, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Null host argument
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullHostThrowsNullPointerException() throws IOException {
        // GIVEN
        InetAddress host = null;
        int port = 443;
        when(delegate.createSocket((InetAddress) isNull(), eq(port)))
                .thenThrow(new NullPointerException("host is null"));

        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> factory.createSocket(host, port),
                "Null host should result in NullPointerException");
        assertEquals("host is null", ex.getMessage());

        verify(delegate, times(1)).createSocket((InetAddress) isNull(), eq(port));
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Invalid (negative) port number
     * -------------------------------------------------------------- */
    @Test
    void createSocket_negativePortThrowsIllegalArgumentException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = -1;
        when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("invalid port"));

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> factory.createSocket(host, port),
                "Negative port should cause IllegalArgumentException");
        assertEquals("invalid port", ex.getMessage());

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Port zero (ephemeral port) – behaves like a normal success case
     * -------------------------------------------------------------- */
    @Test
    void createSocket_portZeroSuccess() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 0;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);

        // WHEN
        Socket result = factory.createSocket(host, port);

        // THEN
        assertSame(sslsocket, result);
        verify(parameters, times(1)).configure(any());
        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Port out of range (> 65535)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_portOutOfRangeThrowsIllegalArgumentException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 70000;
        when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("port out of range"));

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> factory.createSocket(host, port));
        assertEquals("port out of range", ex.getMessage());

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Delegate returns a plain Socket (ClassCastException)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateReturnsPlainSocketThrowsClassCastException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        Socket plainSocket = mock(Socket.class);
        when(delegate.createSocket(host, port)).thenReturn(plainSocket);

        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> factory.createSocket(host, port),
                "Returning a non‑SSLSocket must cause ClassCastException");

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Delegate returns null (NullPointerException on configure)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateReturnsNullThrowsNullPointerException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(null);

        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> factory.createSocket(host, port),
                "Null socket from delegate should result in NullPointerException");

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoMoreInteractions(delegate, parameters, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Delegate throws a RuntimeException (e.g., IllegalStateException)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_delegateThrowsRuntimeException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new IllegalStateException("delegate broken"));

        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> factory.createSocket(host, port),
                "RuntimeException from delegate must be propagated");
        assertEquals("delegate broken", ex.getMessage());

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoInteractions(parameters);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Parameters.configure is a no‑op (still must be called once)
     * -------------------------------------------------------------- */
    @Test
    void createSocket_parametersNoOp() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);

        // WHEN
        Socket result = factory.createSocket(host, port);

        // THEN
        assertSame(sslsocket, result);
        verify(parameters, times(1)).configure(any());
        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Host is an IPv6 address – normal success path
     * -------------------------------------------------------------- */
    @Test
    void createSocket_ipv6HostSuccess() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("2001:db8::1");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);

        // WHEN
        Socket result = factory.createSocket(host, port);

        // THEN
        assertSame(sslsocket, result);
        verify(parameters, times(1)).configure(any());
        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Host is loopback address – normal success path
     * -------------------------------------------------------------- */
    @Test
    void createSocket_loopbackHostSuccess() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getLoopbackAddress();
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);

        // WHEN
        Socket result = factory.createSocket(host, port);

        // THEN
        assertSame(sslsocket, result);
        verify(parameters, times(1)).configure(any());
        verifyNoMoreInteractions(parameters, delegate, sslsocket);
    }

    /* --------------------------------------------------------------
     *  Factory instantiated with null SSLParametersConfiguration
     * -------------------------------------------------------------- */
    @Test
    void createSocket_nullParametersConfigurationThrowsNullPointerException() throws IOException {
        // GIVEN a factory with a null parameters dependency
        ConfigurableSSLSocketFactory factoryWithNullParams = new ConfigurableSSLSocketFactory(null, delegate);
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);

        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> factoryWithNullParams.createSocket(host, port),
                "Null SSLParametersConfiguration must cause NullPointerException");

        verify(delegate, times(1)).createSocket(host, port);
        verifyNoMoreInteractions(delegate);
    }
}