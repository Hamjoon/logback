package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_3_Test {

    // ----- Mocks -----------------------------------------------------------
    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    parameters;

    @Mock
    SSLServerSocketFactory // the real factory we delegate to
    delegate;

    @Mock
    SSLServerSocket // the socket produced by the delegate
    socket;

    // ----- Test subject -----------------------------------------------------
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create the factory with the mocked collaborators before each test.
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
    }

    private static Stream<Arguments> ioExceptionArguments() {
        return Stream.of(// port = 0 (any free port) is actually valid, but we test a negative port case
        // negative port
        Arguments.of(-1, 10), // port > 65535
        Arguments.of(70000, 10), // negative backlog
        Arguments.of(8080, -5), // generic delegate IOException scenario
        Arguments.of(12345, 100));
    }

    @Test
    void createServerSocket_configuresReturnedSocket() throws IOException {
        // ----- given --------------------------------------------------------
        int port = 1234;
        int backlog = 50;
        // The delegate should return our mocked SSLServerSocket.
        when(delegate.createServerSocket(port, backlog)).thenReturn(socket);
        // ----- when ---------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog);
        // ----- then ---------------------------------------------------------
        // The factory should return exactly the socket supplied by the delegate.
        assertSame(socket, result, "Factory should return the delegate's socket");
        // Verify that the delegate was invoked with the correct arguments.
        verify(delegate, times(1)).createServerSocket(port, backlog);
        // Verify that the parameters configuration was applied to the socket.
        // We only need to check that configure() was called with *some* SSLConfigurableServerSocket.
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] port={0}, backlog={1}")
    @MethodSource("ioExceptionArguments")
    void createServerSocket_delegateThrowsIOException_propagates(int port, int backlog) throws IOException {
        // given: delegate is set up to throw IOException for the supplied args
        when(delegate.createServerSocket(port, backlog)).thenThrow(new IOException("delegate failure"));
        // when / then: the factory must propagate the same exception type
        IOException ex = assertThrows(IOException.class, () -> factory.createServerSocket(port, backlog), "Expected IOException to be propagated");
        assertEquals("delegate failure", ex.getMessage());
        verify(delegate, times(1)).createServerSocket(port, backlog);
        // parameters.configure must never be invoked when delegate fails
        verifyNoInteractions(parameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        // given: delegate returns a proper SSLServerSocket
        int port = 443;
        int backlog = 200;
        when(delegate.createServerSocket(port, backlog)).thenReturn(socket);
        // configure throws a RuntimeException
        doThrow(new RuntimeException("configuration error")).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog), "RuntimeException from parameters.configure should propagate");
        assertEquals("configuration error", ex.getMessage());
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateReturnsNonSSLServerSocket_throwsClassCastException() throws IOException {
        // given: a plain ServerSocket mock (not an SSLServerSocket)
        ServerSocket plainSocket = mock(ServerSocket.class);
        int port = 8443;
        int backlog = 50;
        when(delegate.createServerSocket(port, backlog)).thenReturn(plainSocket);
        // when / then
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port, backlog), "Casting a non‑SSL ServerSocket to SSLServerSocket should throw ClassCastException");
        verify(delegate, times(1)).createServerSocket(port, backlog);
        // parameters.configure must never be called because the cast fails first
        verifyNoInteractions(parameters);
    }
}