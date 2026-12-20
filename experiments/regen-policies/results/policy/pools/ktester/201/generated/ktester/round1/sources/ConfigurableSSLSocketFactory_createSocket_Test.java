package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_Test {

    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    parameters;

    @Mock
    SSLSocketFactory // the underlying factory that actually creates the socket
    delegate;

    @Mock
    SSLSocket // socket returned by the delegate
    socket;

    // class under test
    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create the factory with the mocked collaborators before each test
        factory = new ConfigurableSSLSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions remain
        verifyNoMoreInteractions(parameters, delegate, socket);
    }

    private static Stream<Arguments> provideSuccessfulCases() throws Exception {
        return Stream.of(// Normal behaviour – all arguments non‑null
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), 0), // Both remote and local address are null
        Arguments.of(null, 443, null, 0), // Remote address null, local address non‑null
        Arguments.of(null, 443, InetAddress.getByName("127.0.0.1"), 0), // Local address null, remote address non‑null
        Arguments.of(InetAddress.getByName("example.com"), 443, null, 0), // Remote port 0 (system‑assigned)
        Arguments.of(InetAddress.getByName("example.com"), 0, InetAddress.getByName("127.0.0.1"), 0), // Remote port max value 65535
        Arguments.of(InetAddress.getByName("example.com"), 65535, InetAddress.getByName("127.0.0.1"), 0), // Local port max value 65535
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), 65535));
    }

    private static Stream<Arguments> provideDelegateExceptionCases() throws Exception {
        return Stream.of(// IOException (already covered by a dedicated test but kept for completeness)
        Arguments.of(InetAddress.getLoopbackAddress(), 1, InetAddress.getLoopbackAddress(), 2, new IOException("simulated failure")), // IllegalArgumentException for negative remote port
        Arguments.of(InetAddress.getByName("example.com"), -1, InetAddress.getByName("127.0.0.1"), 0, new IllegalArgumentException("negative port")), // IllegalArgumentException for negative local port
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), -1, new IllegalArgumentException("negative local port")), // IllegalArgumentException for remote port > 65535
        Arguments.of(InetAddress.getByName("example.com"), 70000, InetAddress.getByName("127.0.0.1"), 0, new IllegalArgumentException("port out of range")), // IllegalArgumentException for local port > 65535
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), 70000, new IllegalArgumentException("local port out of range")), // SecurityException from delegate
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), 0, new SecurityException("access denied")), // Unchecked NullPointerException from delegate
        Arguments.of(InetAddress.getByName("example.com"), 443, InetAddress.getByName("127.0.0.1"), 0, new NullPointerException("delegate bug")));
    }

    @Test
    void createsSocketAndConfiguresParameters() throws Exception {
        // given
        InetAddress remote = InetAddress.getByName("1.2.3.4");
        InetAddress local = InetAddress.getByName("5.6.7.8");
        int remotePort = 443;
        int localPort = 1234;
        when(delegate.createSocket(remote, remotePort, local, localPort)).thenReturn(socket);
        // when
        Socket result = factory.createSocket(remote, remotePort, local, localPort);
        // then
        assertSame(socket, result, "Factory should return the socket created by the delegate");
        // Verify that the delegate was called exactly once with the supplied arguments
        verify(delegate).createSocket(remote, remotePort, local, localPort);
        // Verify that the parameters configuration was invoked with a wrapper around the socket
        verify(parameters).configure(any(SSLConfigurableSocket.class));
    }

    @Test
    void propagatesIOExceptionFromDelegate() throws Exception {
        // given
        InetAddress remote = InetAddress.getLoopbackAddress();
        InetAddress local = InetAddress.getLoopbackAddress();
        int remotePort = 1;
        int localPort = 2;
        when(delegate.createSocket(remote, remotePort, local, localPort)).thenThrow(new IOException("simulated failure"));
        // when / then
        assertThrows(IOException.class, () -> factory.createSocket(remote, remotePort, local, localPort), "IOException from the delegate should be propagated");
        // Verify that the delegate was invoked and that no configuration attempt was made
        verify(delegate).createSocket(remote, remotePort, local, localPort);
        verifyNoInteractions(parameters);
    }

    @ParameterizedTest(name = "[{index}] remote={0}, port={1}, local={2}, localPort={3}")
    @MethodSource("provideSuccessfulCases")
    void createsSocketAndConfiguresParameters_success(InetAddress remote, int port, InetAddress local, int localPort) throws Exception {
        // arrange
        when(delegate.createSocket(remote, port, local, localPort)).thenReturn(socket);
        // act
        Socket result = factory.createSocket(remote, port, local, localPort);
        // assert
        assertSame(socket, result, "Factory must return the socket supplied by the delegate");
        verify(delegate).createSocket(remote, port, local, localPort);
        verify(parameters).configure(any(SSLConfigurableSocket.class));
    }

    @ParameterizedTest(name = "[{index}] remote={0}, port={1}, local={2}, localPort={3} ⇒ {4}")
    @MethodSource("provideDelegateExceptionCases")
    void delegateExceptions_arePropagated(InetAddress remote, int port, InetAddress local, int localPort, Throwable toThrow)throws Exception {
        // arrange
        when(delegate.createSocket(remote, port, local, localPort)).thenThrow(toThrow);
        // act & assert
        assertThrows(toThrow.getClass(), () -> factory.createSocket(remote, port, local, localPort), "Exception from delegate should propagate unchanged");
        verify(delegate).createSocket(remote, port, local, localPort);
        verifyNoInteractions(parameters);
    }

    @Test
    void delegateReturnsPlainSocket_causesClassCastException() throws Exception {
        // arrange – a generic Socket mock (not an SSLSocket)
        Socket plainSocket = mock(Socket.class);
        InetAddress remote = InetAddress.getByName("example.com");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        when(delegate.createSocket(remote, 443, local, 0)).thenReturn(plainSocket);
        // act & assert
        assertThrows(ClassCastException.class, () -> factory.createSocket(remote, 443, local, 0), "Casting a non‑SSLSocket should result in ClassCastException");
        verify(delegate).createSocket(remote, 443, local, 0);
        verifyNoInteractions(parameters);
    }

    @Test
    void parametersConfigureThrowsRuntimeException_propagates() throws Exception {
        // arrange
        InetAddress remote = InetAddress.getByName("example.com");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        when(delegate.createSocket(remote, 443, local, 0)).thenReturn(socket);
        doThrow(new IllegalStateException("bad configuration")).when(parameters).configure(any(SSLConfigurableSocket.class));
        // act & assert
        assertThrows(IllegalStateException.class, () -> factory.createSocket(remote, 443, local, 0), "Exception from parameters.configure must propagate");
        verify(delegate).createSocket(remote, 443, local, 0);
        verify(parameters).configure(any(SSLConfigurableSocket.class));
    }

    @Test
    void nullDelegate_causesNullPointerException() throws Exception {
        // create a factory with a null delegate (parameters stay non‑null)
        ConfigurableSSLSocketFactory nullDelegateFactory = new ConfigurableSSLSocketFactory(parameters, null);
        InetAddress remote = InetAddress.getByName("example.com");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        assertThrows(NullPointerException.class, () -> nullDelegateFactory.createSocket(remote, 443, local, 0), "Calling createSocket with a null delegate should throw NPE");
    }

    @Test
    void nullParametersConfiguration_causesNullPointerException() throws Exception {
        // factory with null parameters (delegate stays non‑null)
        ConfigurableSSLSocketFactory nullParamsFactory = new ConfigurableSSLSocketFactory(null, delegate);
        InetAddress remote = InetAddress.getByName("example.com");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        when(delegate.createSocket(remote, 443, local, 0)).thenReturn(socket);
        assertThrows(NullPointerException.class, () -> nullParamsFactory.createSocket(remote, 443, local, 0), "Calling configure on a null parameters object should throw NPE");
        verify(delegate).createSocket(remote, 443, local, 0);
        // No interaction with the (null) parameters mock – verification is handled by @AfterEach
    }

    @Test
    void delegateReturnsNull_causesNullPointerException() throws Exception {
        // arrange
        InetAddress remote = InetAddress.getByName("example.com");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        when(delegate.createSocket(remote, 443, local, 0)).thenReturn(null);
        // act & assert
        assertThrows(NullPointerException.class, () -> factory.createSocket(remote, 443, local, 0), "A null socket from the delegate should cause NPE when configuring");
        verify(delegate).createSocket(remote, 443, local, 0);
        // parameters.configure is never reached because the socket is null,
        // but the verification of 'no more interactions' still passes.
    }
}