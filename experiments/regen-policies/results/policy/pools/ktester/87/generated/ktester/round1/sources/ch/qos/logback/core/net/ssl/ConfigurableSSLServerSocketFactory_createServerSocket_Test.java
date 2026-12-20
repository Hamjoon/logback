package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.net.InetAddress;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.ServerSocket;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    SSLParametersConfiguration // configuration to be applied
    parameters;

    @Mock
    SSLServerSocketFactory // underlying factory
    delegate;

    @Mock
    SSLServerSocket // socket created by the delegate
    sslServerSocket;

    // ----- System under test ------------------------------------------------
    ConfigurableSSLServerSocketFactory factory;

    // ----- Test data --------------------------------------------------------
    static final int PORT = 12345;

    static final int BACKLOG = 50;

    static InetAddress ADDRESS;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // a non‑null InetAddress is required for the test; use loopback address
        ADDRESS = InetAddress.getLoopbackAddress();
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // default construction – most tests use a fully initialised factory
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // default behaviour – delegate returns a mocked SSLServerSocket.
        // The stub is marked as lenient because not every test uses these exact arguments.
        lenient().when(delegate.createServerSocket(PORT, BACKLOG, ADDRESS)).thenReturn(sslServerSocket);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mock interactions to keep each test isolated
        clearInvocations(parameters, delegate, sslServerSocket);
    }

    private static Stream<Arguments> provideSuccessfulCombinations() {
        return Stream.of(// standard case (already covered by the non‑parameterised test)
        Arguments.of(PORT, BACKLOG, ADDRESS), // null InetAddress (bind to all interfaces)
        Arguments.of(PORT, BACKLOG, null), // zero backlog – implementation default
        Arguments.of(PORT, 0, ADDRESS), // negative backlog – also treated as default by many implementations
        Arguments.of(PORT, -1, ADDRESS), // port zero – OS selects an ephemeral port
        Arguments.of(0, BACKLOG, null));
    }

    @Test
    void createServerSocket_configuresParametersAndReturnsSocket() throws IOException {
        // ----- When ---------------------------------------------------------
        ServerSocket result = factory.createServerSocket(PORT, BACKLOG, ADDRESS);
        // ----- Then ---------------------------------------------------------
        // the socket returned by the factory should be the same instance the delegate created
        assertSame(sslServerSocket, result, "Factory should return the delegate's socket");
        // verify that the delegate was called with the exact arguments
        verify(delegate).createServerSocket(PORT, BACKLOG, ADDRESS);
        // verify that the configuration was applied exactly once
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters).configure(captor.capture());
        // the captured SSLConfigurableServerSocket should wrap the socket we supplied.
        // We cannot call private methods, but we can at least assert that the captured
        // instance is not null.
        assertNotNull(captor.getValue(), "configure should be called with a non‑null SSLConfigurableServerSocket");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] port={0}, backlog={1}, address={2}")
    @MethodSource("provideSuccessfulCombinations")
    void createServerSocket_successfulVariants(int port, int backlog, InetAddress address) throws IOException {
        // arrange – make the delegate return the mocked SSLServerSocket for the given args
        when(delegate.createServerSocket(port, backlog, address)).thenReturn(sslServerSocket);
        // act
        ServerSocket result = factory.createServerSocket(port, backlog, address);
        // assert
        assertSame(sslServerSocket, result);
        verify(delegate).createServerSocket(port, backlog, address);
        verify(parameters).configure(any(SSLConfigurableServerSocket.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateThrowsIOException_propagates() throws IOException {
        IOException ioException = new IOException("delegate failure");
        when(delegate.createServerSocket(PORT, BACKLOG, ADDRESS)).thenThrow(ioException);
        IOException thrown = assertThrows(IOException.class, () -> factory.createServerSocket(PORT, BACKLOG, ADDRESS), "IOException from delegate must be propagated");
        assertSame(ioException, thrown);
        verify(delegate).createServerSocket(PORT, BACKLOG, ADDRESS);
        verifyNoInteractions(parameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_delegateReturnsNonSSLServerSocket_throwsClassCastException() throws IOException {
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(delegate.createServerSocket(PORT, BACKLOG, ADDRESS)).thenReturn(plainSocket);
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(PORT, BACKLOG, ADDRESS), "A non‑SSLServerSocket should cause a ClassCastException");
        verify(delegate).createServerSocket(PORT, BACKLOG, ADDRESS);
        verifyNoInteractions(parameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        RuntimeException runtimeEx = new IllegalStateException("bad config");
        doThrow(runtimeEx).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.createServerSocket(PORT, BACKLOG, ADDRESS), "Exception from parameters.configure must propagate");
        assertSame(runtimeEx, thrown);
        verify(delegate).createServerSocket(PORT, BACKLOG, ADDRESS);
        verify(parameters).configure(any(SSLConfigurableServerSocket.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_nullParametersObject_throwsNullPointerException() throws IOException {
        // construct factory with a null parameters reference
        factory = new ConfigurableSSLServerSocketFactory(null, delegate);
        when(delegate.createServerSocket(PORT, BACKLOG, ADDRESS)).thenReturn(sslServerSocket);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> factory.createServerSocket(PORT, BACKLOG, ADDRESS), "Calling configure on a null parameters field must throw NPE");
        // the delegate should still have been called
        verify(delegate).createServerSocket(PORT, BACKLOG, ADDRESS);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_nullDelegateObject_throwsNullPointerException() {
        // construct factory with a null delegate
        factory = new ConfigurableSSLServerSocketFactory(parameters, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> factory.createServerSocket(PORT, BACKLOG, ADDRESS), "Calling delegate.createServerSocket on a null delegate must throw NPE");
        // parameters should never be touched because we fail before that point
        verifyNoInteractions(parameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_invalidNegativePort_propagatesIllegalArgumentException() throws IOException {
        int invalidPort = -1;
        IllegalArgumentException iae = new IllegalArgumentException("illegal port");
        when(delegate.createServerSocket(invalidPort, BACKLOG, ADDRESS)).thenThrow(iae);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(invalidPort, BACKLOG, ADDRESS), "IllegalArgumentException from delegate must propagate");
        assertSame(iae, thrown);
        verify(delegate).createServerSocket(invalidPort, BACKLOG, ADDRESS);
        verifyNoInteractions(parameters);
    }
}
