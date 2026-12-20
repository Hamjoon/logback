package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_3_Test {

    // Mocks for the collaborators
    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SSLSocketFactory mockDelegate;

    @Mock
    SSLSocket mockSocket;

    // System under test
    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory with the mocked collaborators
        factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockParameters, mockDelegate, mockSocket);
    }

    @Test
    void createSocket_configuresParametersAndReturnsDelegateSocket() throws IOException {
        // GIVEN
        String host = "example.com";
        int port = 443;
        // The delegate should return the mocked SSLSocket
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        // We capture the SSLConfigurableSocket passed to the configuration
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        // WHEN
        var result = factory.createSocket(host, port);
        // THEN
        // The returned socket must be the same instance that the delegate created
        assertSame(mockSocket, result, "Factory should return the socket created by the delegate");
        // Verify that the parameters configuration was invoked exactly once with a wrapper
        verify(mockParameters, times(1)).configure(captor.capture());
        // The captured argument must wrap the same underlying SSLSocket
        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull(wrapper, "Wrapper passed to configure must not be null");
        // For safety we just assert that the wrapper is an instance of SSLConfigurableSocket
        assertTrue(wrapper instanceof SSLConfigurableSocket, "Argument passed to configure should be an SSLConfigurableSocket");
    }

    @Test
    void createSocket_propagatesIOExceptionFromDelegate() throws IOException {
        // GIVEN
        String host = "badhost";
        int port = 1234;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> factory.createSocket(host, port), "IOException from delegate should be propagated");
        assertEquals("delegate failure", thrown.getMessage());
        // Ensure that configure is never called when socket creation fails
        verifyNoInteractions(mockParameters);
    }

    @Test
    void createSocket_propagatesUnknownHostExceptionFromDelegate() throws IOException {
        // GIVEN
        String host = "unknown.host";
        int port = 80;
        when(mockDelegate.createSocket(host, port)).thenThrow(new UnknownHostException("unknown host"));
        // WHEN / THEN
        UnknownHostException thrown = assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port), "UnknownHostException from delegate should be propagated");
        assertEquals("unknown host", thrown.getMessage());
        // Ensure that configure is never called when socket creation fails
        verifyNoInteractions(mockParameters);
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_propagatesRuntimeExceptionFromDelegate() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new SecurityException("security violation"));
        SecurityException thrown = assertThrows(SecurityException.class, () -> factory.createSocket(host, port), "Unchecked exception from delegate must bubble up");
        assertEquals("security violation", thrown.getMessage());
        verifyNoInteractions(mockParameters);
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_propagatesRuntimeExceptionFromConfiguration() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        doThrow(new IllegalArgumentException("bad config")).when(mockParameters).configure(any());
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Exception from parameters.configure must be propagated");
        assertEquals("bad config", thrown.getMessage());
        // The socket was still created, verify that the delegate was called
        verify(mockDelegate, times(1)).createSocket(host, port);
    }

    @Test
    void createSocket_propagatesErrorFromConfiguration() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        doThrow(new AssertionError("assertion failure")).when(mockParameters).configure(any());
        AssertionError thrown = assertThrows(AssertionError.class, () -> factory.createSocket(host, port), "Error from parameters.configure must be propagated");
        assertEquals("assertion failure", thrown.getMessage());
        verify(mockDelegate, times(1)).createSocket(host, port);
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_nullHostPropagatesExceptionFromDelegate() throws IOException {
        String host = null;
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new NullPointerException("host is null"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "Null host should result in NullPointerException from delegate");
        assertEquals("host is null", thrown.getMessage());
        verifyNoInteractions(mockParameters);
    }

    @Test
    void createSocket_emptyHostPropagatesExceptionFromDelegate() throws IOException {
        String host = "";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("empty host"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Empty host should result in IllegalArgumentException from delegate");
        assertEquals("empty host", thrown.getMessage());
        verifyNoInteractions(mockParameters);
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest
    @ValueSource(ints = { 0, -1, 65536 })
    void createSocket_invalidPortPropagatesExceptionFromDelegate(int port) throws IOException {
        String host = "example.com";
        when(mockDelegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("bad port"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Invalid port should be propagated as IllegalArgumentException");
        assertEquals("bad port", thrown.getMessage());
        verifyNoInteractions(mockParameters);
    }

    @Test
    void createSocket_portUpperBoundaryWorks() throws IOException {
        String host = "example.com";
        int port = 65535;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        var result = factory.createSocket(host, port);
        assertSame(mockSocket, result);
        verify(mockParameters).configure(captor.capture());
        assertNotNull(captor.getValue());
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_delegateReturnsPlainSocketCausesClassCastException() throws IOException {
        String host = "example.com";
        int port = 443;
        // not an SSLSocket
        Socket plainSocket = mock(Socket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(plainSocket);
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port), "Returning a non‑SSLSocket should cause ClassCastException");
        // configuration must never be invoked
        verifyNoInteractions(mockParameters);
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_delegateReturnsNullCausesNullPointerException() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "Null return from delegate should cause NullPointerException");
        verifyNoInteractions(mockParameters);
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_configurationMutatesSocketAndIsVisibleToCaller() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        // Simulate a configure implementation that enables TLSv1.2 on the socket.
        // We directly act on the mockSocket because we cannot safely cast the wrapper to SSLSocket.
        doAnswer(invocation -> {
            // The wrapper is ignored; we directly manipulate the mock socket.
            mockSocket.setEnabledProtocols(new String[] { "TLSv1.2" });
            return null;
        }).when(mockParameters).configure(any());
        var result = factory.createSocket(host, port);
        assertSame(mockSocket, result, "Returned socket must be the delegate's socket");
        // Verify that the protocol was set – because mockSocket is a mock, we verify the interaction
        verify(mockSocket).setEnabledProtocols(new String[] { "TLSv1.2" });
    }

    // -------------------------------------------------------------------------
    @Test
    void createSocket_verifyConfigureCalledExactlyOnce() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        var result = factory.createSocket(host, port);
        assertSame(mockSocket, result);
        verify(mockParameters, times(1)).configure(captor.capture());
        assertNotNull(captor.getValue());
    }
}
