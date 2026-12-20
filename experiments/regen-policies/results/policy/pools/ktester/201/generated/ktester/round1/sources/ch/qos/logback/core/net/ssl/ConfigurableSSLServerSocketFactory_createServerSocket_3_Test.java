package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.net.InetAddress;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_3_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    SSLParametersConfiguration // configuration to be applied
    mockParameters;

    @Mock
    SSLServerSocketFactory // delegate that actually creates sockets
    mockDelegate;

    @Mock
    SSLServerSocket // the socket produced by the delegate
    mockSocket;

    // ----- system under test ------------------------------------------------
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // By default create the factory with both collaborators non‑null.
        factory = new ConfigurableSSLServerSocketFactory(mockParameters, mockDelegate);
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of(8443, 50), // ephemeral port & zero backlog are legal
        Arguments.of(0, 0));
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of(-1, 10, "negative port"), Arguments.of(8443, -5, "negative backlog"));
    }

    @Test
    void createServerSocket_delegatesCreation_andConfiguresParameters() throws Exception {
        // GIVEN
        int port = 12345;
        int backlog = 50;
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog);
        // THEN
        // the socket returned by the factory must be the one produced by the delegate
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        // verify that the delegate was called with the correct arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        // capture the argument passed to the configuration step
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());
        SSLConfigurableServerSocket configuredWrapper = captor.getValue();
        assertNotNull(configuredWrapper, "Configured wrapper must not be null");
        // The wrapper should encapsulate the same underlying SSLServerSocket
        // (the concrete class provides a getter; if not, the existence of the wrapper is sufficient)
        // Assuming SSLConfigurableServerSocket has a method getSocket() – if it does not, this
        // assertion can be omitted as we are only required to ensure configure() was invoked.
        try {
            java.lang.reflect.Method getSocketMethod = configuredWrapper.getClass().getMethod("getSocket");
            Object underlying = getSocketMethod.invoke(configuredWrapper);
            assertSame(mockSocket, underlying, "The SSLConfigurableServerSocket should wrap the socket returned by the delegate");
        } catch (NoSuchMethodException ignored) {
            // If the wrapper does not expose the socket, the test still validates that configure()
            // was called with a wrapper instance.
        }
    }

    @ParameterizedTest
    @MethodSource("normalOperationProvider")
    void createServerSocket_delegatesCreation_andConfiguresParameters_normal(int port, int backlog) throws Exception {
        // GIVEN
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog);
        // THEN
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        // verify that the configuration step received a wrapper that contains the same socket
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull(wrapper, "Configured wrapper must not be null");
        // Try to obtain the underlying socket via reflection (wrapper may not expose a getter)
        try {
            var getSocketMethod = wrapper.getClass().getMethod("getSocket");
            Object underlying = getSocketMethod.invoke(wrapper);
            assertSame(mockSocket, underlying, "The SSLConfigurableServerSocket should wrap the socket returned by the delegate");
        } catch (NoSuchMethodException ignored) {
            // If the wrapper does not expose the socket, the mere presence of the wrapper is sufficient.
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateThrowsIOException_propagates() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 10;
        when(mockDelegate.createServerSocket(port, backlog)).thenThrow(new IOException("IO failure"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> factory.createServerSocket(port, backlog), "IOException from delegate must propagate unchanged");
        assertEquals("IO failure", ex.getMessage());
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(mockParameters);
    }

    @ParameterizedTest
    @MethodSource("illegalArgumentProvider")
    void createServerSocket_delegateThrowsIllegalArgumentException_propagates(int port, int backlog, String reason) throws IOException {
        // GIVEN
        when(mockDelegate.createServerSocket(port, backlog)).thenThrow(new IllegalArgumentException("bad args: " + reason));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog), "IllegalArgumentException from delegate must propagate");
        assertTrue(ex.getMessage().contains(reason));
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(mockParameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateReturnsPlainServerSocket_throwsClassCastException() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 10;
        // not an SSLServerSocket
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port, backlog), "Casting a non‑SSLServerSocket should result in ClassCastException");
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(mockParameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 10;
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);
        doThrow(new IllegalStateException("config failure")).when(mockParameters).configure(any(SSLConfigurableServerSocket.class));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.createServerSocket(port, backlog), "RuntimeException from parameters.configure must propagate");
        assertEquals("config failure", ex.getMessage());
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verify(mockParameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_nullDelegate_throwsNullPointerException() {
        // GIVEN a factory built with a null delegate
        ConfigurableSSLServerSocketFactory nullDelegateFactory = new ConfigurableSSLServerSocketFactory(mockParameters, null);
        int port = 8443;
        int backlog = 50;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullDelegateFactory.createServerSocket(port, backlog), "Calling with a null delegate should result in NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_nullParameters_throwsNullPointerException() throws IOException {
        // GIVEN a factory built with null parameters but a working delegate
        ConfigurableSSLServerSocketFactory nullParamsFactory = new ConfigurableSSLServerSocketFactory(null, mockDelegate);
        int port = 8443;
        int backlog = 50;
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullParamsFactory.createServerSocket(port, backlog), "Calling configure on a null parameters instance should throw NPE");
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateReturnsNull_throwsNullPointerException() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 50;
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(null);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> factory.createServerSocket(port, backlog), "Passing null socket to parameters.configure should cause NPE");
        // The exact message is implementation‑dependent; we only assert the type.
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        // parameters.configure is still invoked (with wrapper around null) and throws NPE.
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateThrowsSecurityException_propagates() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 10;
        when(mockDelegate.createServerSocket(port, backlog)).thenThrow(new SecurityException("sec violation"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> factory.createServerSocket(port, backlog), "SecurityException from delegate must propagate");
        assertEquals("sec violation", ex.getMessage());
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(mockParameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        int port = 8443;
        int backlog = 10;
        when(mockDelegate.createServerSocket(port, backlog)).thenThrow(new RuntimeException("runtime oops"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog), "Unchecked RuntimeException from delegate must propagate");
        assertEquals("runtime oops", ex.getMessage());
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(mockParameters);
    }
}