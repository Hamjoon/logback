package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.net.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_4_Test {

    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SSLSocketFactory mockDelegate;

    @Mock
    SSLSocket mockSocket;

    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create the factory under test with the mocked dependencies.
        factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockParameters, mockDelegate, mockSocket);
    }

    @Test
    void createSocket_ConfiguresParametersAndReturnsCreatedSocket() throws IOException, UnknownHostException {
        // given
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 1234;
        // delegate returns the mocked SSLSocket
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        // when
        java.net.Socket result = factory.createSocket(host, port, localHost, localPort);
        // then
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verify(mockParameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }

    @Test
    @DisplayName("Delegate throws IOException – exception is propagated")
    void createSocket_DelegateThrowsIOException() throws IOException {
        // given
        String host = "unreachable.example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenThrow(new IOException("delegate I/O failure"));
        // when / then
        IOException thrown = assertThrows(IOException.class, () -> factory.createSocket(host, port, localHost, localPort), "IOException from delegate must propagate");
        assertEquals("delegate I/O failure", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }

    @Test
    @DisplayName("Delegate throws UnknownHostException – exception is propagated")
    void createSocket_DelegateThrowsUnknownHostException() throws IOException {
        // given
        String host = "unknown.host.example";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenThrow(new UnknownHostException("unknown host"));
        // when / then
        UnknownHostException thrown = assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port, localHost, localPort), "UnknownHostException from delegate must propagate");
        assertEquals("unknown host", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }

    @Test
    @DisplayName("Delegate returns a plain Socket – ClassCastException is thrown")
    void createSocket_DelegateReturnsNonSSLSocket() throws IOException {
        // given
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        Socket plainSocket = mock(Socket.class);
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenReturn(plainSocket);
        // when / then
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port, localHost, localPort), "Casting a non‑SSLSocket to SSLSocket must cause ClassCastException");
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }

    @Test
    @DisplayName("Factory constructed with null parameters – NullPointerException on configure")
    void createSocket_NullParametersThrowsNPE() throws IOException {
        // given a factory with a null SSLParametersConfiguration
        ConfigurableSSLSocketFactory nullParamFactory = new ConfigurableSSLSocketFactory(null, mockDelegate);
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> nullParamFactory.createSocket(host, port, localHost, localPort), "Calling configure on a null parameters object must throw NPE");
        // The delegate should have been called, but configure never.
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
    }

    @Test
    @DisplayName("Null host argument – delegate throws NullPointerException which propagates")
    void createSocket_NullHostThrowsException() throws IOException {
        // given
        String host = null;
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenThrow(new NullPointerException("host is null"));
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> factory.createSocket(host, port, localHost, localPort), "Null host should cause NullPointerException from delegate");
        assertEquals("host is null", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }

    @Test
    @DisplayName("Invalid (negative) port – IllegalArgumentException is propagated")
    void createSocket_InvalidPortThrowsIllegalArgumentException() throws IOException {
        // given
        String host = "example.com";
        // illegal
        int port = -1;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("port out of range"));
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Negative port should cause IllegalArgumentException from delegate");
        assertEquals("port out of range", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }

    @Test
    @DisplayName("Invalid (negative) localPort – IllegalArgumentException is propagated")
    void createSocket_InvalidLocalPortThrowsIllegalArgumentException() throws IOException {
        // given
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        // illegal
        int localPort = -5;
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("localPort out of range"));
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Negative localPort should cause IllegalArgumentException from delegate");
        assertEquals("localPort out of range", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port, localHost, localPort);
        verifyNoInteractions(mockParameters);
    }
}