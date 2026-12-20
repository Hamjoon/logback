package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.InetAddress;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_2_Test {

    // -------------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration // dependency to be configured
    parameters;

    @Mock
    SSLServerSocketFactory // delegate that actually creates sockets
    delegate;

    @Mock
    SSLServerSocket // socket returned by the delegate
    mockSocket;

    // class under test
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory with the mocked collaborators before each test
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(parameters, delegate, mockSocket);
    }

    @Test
    void createServerSocket_configuresSocketAndReturnsIt() throws IOException {
        // GIVEN
        int port = 12345;
        when(delegate.createServerSocket(port)).thenReturn(mockSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port);
        // THEN
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        // Verify that the parameters configuration method was invoked exactly once
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    @Test
    void createServerSocket_propagatesIOExceptionFromDelegate() throws IOException {
        // GIVEN
        int port = 0;
        IOException ioException = new IOException("delegate failure");
        when(delegate.createServerSocket(port)).thenThrow(ioException);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> factory.createServerSocket(port), "IOException from the delegate should be propagated");
        assertSame(ioException, thrown, "The thrown exception should be the same instance from the delegate");
        // No configuration should be attempted when socket creation fails
        verifyNoInteractions(parameters);
    }

    /**
     * Normal flow: the delegate creates an {@link SSLServerSocket},
     * the parameters are applied and the same socket instance is returned.
     *
     * Tested for a system‑assigned port (0) and a typical user port (8080).
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 8080 })
    void createServerSocket_normal_ports(int port) throws IOException {
        // GIVEN
        when(delegate.createServerSocket(port)).thenReturn(mockSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port);
        // THEN
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        // Verify that configure() was called exactly once with a wrapper around the socket
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        assertNotNull(captor.getValue(), "The wrapper passed to configure() must not be null");
        // The wrapper should hold the same underlying socket – we cannot rely on a
        // specific accessor, but we can at least ensure the captured wrapper is the
        // one that was passed to the configuration method.
        // (If the wrapper exposes the underlying socket via a method, an additional
        // assertion could be added here.)
    }

    /**
     * The delegate validates the port and throws {@link IllegalArgumentException}
     * for illegal values (negative or > 65535). The factory must let the exception bubble up.
     */
    @ParameterizedTest
    @ValueSource(ints = { -1, 70000 })
    void createServerSocket_invalidPort_propagatesIllegalArgumentException(int port) throws IOException {
        // GIVEN
        IllegalArgumentException iae = new IllegalArgumentException("invalid port");
        when(delegate.createServerSocket(port)).thenThrow(iae);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port), "IllegalArgumentException from the delegate should be propagated");
        assertSame(iae, thrown, "The thrown exception should be the same instance from the delegate");
        verifyNoInteractions(parameters);
    }

    /**
     * The delegate returns a plain {@link ServerSocket} that is *not* an {@link SSLServerSocket}.
     * The cast performed by the factory should fail with {@link ClassCastException}.
     */
    @Test
    void createServerSocket_nonSSLSocketCast_throwsClassCastException() throws IOException {
        // GIVEN
        int port = 0;
        // not an SSLServerSocket
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(delegate.createServerSocket(port)).thenReturn(plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port), "Casting a non‑SSL socket to SSLServerSocket should result in ClassCastException");
        // No configuration should be attempted because the cast fails first
        verifyNoInteractions(parameters);
    }

    /**
     * If the {@code SSLParametersConfiguration} dependency is {@code null},
     * invoking {@code createServerSocket} should result in a {@link NullPointerException}
     * when the factory tries to call {@code parameters.configure(...)}.
     */
    @Test
    void createServerSocket_nullParameters_throwsNullPointerException() throws IOException {
        // GIVEN
        ConfigurableSSLServerSocketFactory factoryWithNullParams = new ConfigurableSSLServerSocketFactory(null, delegate);
        int port = 0;
        when(delegate.createServerSocket(port)).thenReturn(mockSocket);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factoryWithNullParams.createServerSocket(port), "Calling configure on a null parameters reference should throw NPE");
        // The delegate should still have been called once
        verify(delegate, times(1)).createServerSocket(port);
    }

    /**
     * If the delegate {@code SSLServerSocketFactory} is {@code null},
     * the factory should throw a {@link NullPointerException} when trying to delegate the call.
     */
    @Test
    void createServerSocket_nullDelegate_throwsNullPointerException() throws IOException {
        // GIVEN
        ConfigurableSSLServerSocketFactory factoryWithNullDelegate = new ConfigurableSSLServerSocketFactory(parameters, null);
        int port = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factoryWithNullDelegate.createServerSocket(port), "Invoking.createServerSocket on a null delegate should throw NPE");
        // No interaction with parameters should happen because the delegate call fails first
        verifyNoInteractions(parameters);
    }

    /**
     * When the {@code SSLParametersConfiguration.configure(...)} method itself throws
     * an {@link IllegalStateException}, the factory must let this exception propagate.
     */
    @Test
    void createServerSocket_parametersConfigureException_propagatesIllegalStateException() throws IOException {
        // GIVEN
        int port = 0;
        when(delegate.createServerSocket(port)).thenReturn(mockSocket);
        doThrow(new IllegalStateException("configuration failure")).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> factory.createServerSocket(port), "Exception from parameters.configure should be propagated");
        assertEquals("configuration failure", thrown.getMessage(), "Exception message should be preserved");
        // Verify that the delegate was called exactly once before the failure
        verify(delegate, times(1)).createServerSocket(port);
    }
}
