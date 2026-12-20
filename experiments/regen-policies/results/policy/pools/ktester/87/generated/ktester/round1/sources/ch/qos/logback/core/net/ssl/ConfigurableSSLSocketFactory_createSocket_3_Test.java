package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_3_Test {

    // -----------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration parameters;

    @Mock
    SSLSocketFactory delegate;

    @Mock
    SSLSocket sslsocket;

    ConfigurableSSLSocketFactory factory;

    @Nested
    @DisplayName("Invalid input validation")
    class InvalidInputTests {

        @Test
        void createSocket_nullHost_propagatesNullPointerException()throws Exception {
            // GIVEN
            final String host = null;
            final int port = 443;
            when(delegate.createSocket(host, port)).thenThrow(new NullPointerException("host is null"));
            // WHEN / THEN
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "Null host should result in NullPointerException from delegate");
            assertEquals("host is null", thrown.getMessage());
            verifyNoInteractions(parameters);
        }

        @Test
        void createSocket_emptyHost_propagatesIllegalArgumentException()throws Exception {
            // GIVEN
            final String host = "";
            final int port = 443;
            when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("empty host"));
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Empty host should result in IllegalArgumentException from delegate");
            assertEquals("empty host", thrown.getMessage());
            verifyNoInteractions(parameters);
        }

        @Test
        void createSocket_negativePort_propagatesIllegalArgumentException()throws Exception {
            // GIVEN
            final String host = "example.com";
            final int port = -1;
            when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("illegal port"));
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Negative port should result in IllegalArgumentException from delegate");
            assertEquals("illegal port", thrown.getMessage());
            verifyNoInteractions(parameters);
        }

        @Test
        void createSocket_portAboveRange_propagatesIllegalArgumentException()throws Exception {
            // GIVEN
            final String host = "example.com";
            final int port = 65536;
            when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("illegal port"));
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Port > 65535 should result in IllegalArgumentException from delegate");
            assertEquals("illegal port", thrown.getMessage());
            verifyNoInteractions(parameters);
        }

        @Test
        void createSocket_portZero_isAllowed_andConfiguresSocket() throws IOException {
            // GIVEN
            final String host = "example.com";
            final int port = 0;
            when(delegate.createSocket(host, port)).thenReturn(sslsocket);
            // WHEN
            var result = factory.createSocket(host, port);
            // THEN
            assertSame(sslsocket, result, "Socket should be returned for port 0");
            verify(delegate, times(1)).createSocket(host, port);
            verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The factory under test is created fresh for each test case.
        factory = new ConfigurableSSLSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        clearInvocations(parameters, delegate, sslsocket);
    }

    /**
     * Extracts the underlying {@link SSLSocket} from a {@link SSLConfigurableSocket}
     * instance using reflection. The exact field name is not part of the public API,
     * so we look for the first field of type {@link SSLSocket} (or a subclass) and
     * return its value.
     *
     * @param wrapper the SSLConfigurableSocket instance
     * @return the wrapped SSLSocket
     */
    private static SSLSocket extractUnderlyingSSLSocket(SSLConfigurableSocket wrapper) {
        Class<?> clazz = wrapper.getClass();
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (SSLSocket.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    try {
                        return (SSLSocket) field.get(wrapper);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("Unable to access underlying SSLSocket", e);
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        throw new IllegalStateException("No SSLSocket field found in SSLConfigurableSocket implementation");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_shouldDelegateCreation_andConfigureParameters() throws IOException {
        // GIVEN
        final String host = "example.com";
        final int port = 443;
        // The delegate returns a mock SSLSocket.
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        // WHEN
        var result = factory.createSocket(host, port);
        // THEN
        // The socket returned by the factory is the one supplied by the delegate.
        assertSame(sslsocket, result, "Factory should return the socket created by the delegate");
        // Verify that the delegate was invoked exactly once with the supplied host/port.
        verify(delegate, times(1)).createSocket(host, port);
        // Verify that the parameters configuration was applied to the socket.
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        // The captured SSLConfigurableSocket must wrap the same SSLSocket instance.
        SSLConfigurableSocket wrapped = captor.getValue();
        assertNotNull(wrapped, "Wrapped socket should not be null");
        // Use reflection to obtain the underlying SSLSocket from the wrapper.
        SSLSocket underlying = extractUnderlyingSSLSocket(wrapped);
        assertSame(sslsocket, underlying, "SSLConfigurableSocket should wrap the socket returned by the delegate");
    }

    @Test
    void createSocket_whenDelegateThrowsIOException_propagatesException() throws IOException {
        // GIVEN
        final String host = "example.com";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> factory.createSocket(host, port), "IOException from delegate should be propagated");
        assertEquals("delegate failure", thrown.getMessage());
        // No configuration should be attempted when socket creation fails.
        verifyNoInteractions(parameters);
    }

    @Test
    void createSocket_whenDelegateThrowsUnknownHostException_propagatesException() throws IOException {
        // GIVEN
        final String host = "unknown.host";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new UnknownHostException("unknown host"));
        // WHEN / THEN
        UnknownHostException thrown = assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port), "UnknownHostException from delegate should be propagated");
        assertEquals("unknown host", thrown.getMessage());
        // No configuration should be attempted when socket creation fails.
        verifyNoInteractions(parameters);
    }

    @Test
    void createSocket_whenParametersConfigureThrowsRuntimeException_propagatesException() throws IOException {
        // GIVEN
        final String host = "example.com";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        doThrow(new RuntimeException("bad cipher suite")).when(parameters).configure(any());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.createSocket(host, port), "RuntimeException from parameters.configure should propagate");
        assertEquals("bad cipher suite", thrown.getMessage());
        // The delegate must have been called before the exception.
        verify(delegate, times(1)).createSocket(host, port);
        // The configure method was indeed invoked.
        verify(parameters, times(1)).configure(any());
    }

    @Test
    void createSocket_nullDelegate_throwsNullPointerException() {
        // GIVEN a factory constructed with a null delegate
        ConfigurableSSLSocketFactory nullDelegateFactory = new ConfigurableSSLSocketFactory(parameters, null);
        final String host = "example.com";
        final int port = 443;
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> nullDelegateFactory.createSocket(host, port), "Calling createSocket with a null delegate should throw NPE");
        // No further verification needed – the NPE occurs before any interaction.
    }

    @Test
    void createSocket_nullParameters_throwsNullPointerException() throws IOException {
        // GIVEN a factory constructed with null parameters
        ConfigurableSSLSocketFactory nullParamsFactory = new ConfigurableSSLSocketFactory(null, delegate);
        final String host = "example.com";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(sslsocket);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> nullParamsFactory.createSocket(host, port), "Null SSLParametersConfiguration should cause NPE when configure is invoked");
        // Verify that the delegate was still called – the NPE originates from the
        // attempt to call parameters.configure(...).
        verify(delegate, times(1)).createSocket(host, port);
    }

    @Test
    void createSocket_delegateReturnsNonSSLSocket_throwsClassCastException() throws IOException {
        // GIVEN a delegate that returns a plain Socket (not an SSLSocket)
        Socket plainSocket = mock(Socket.class);
        final String host = "example.com";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(plainSocket);
        // WHEN / THEN
        ClassCastException thrown = assertThrows(ClassCastException.class, () -> factory.createSocket(host, port), "Casting a non‑SSLSocket to SSLSocket should throw ClassCastException");
        // No configuration should have been attempted.
        verifyNoInteractions(parameters);
    }

    @Test
    void createSocket_delegateThrowsSecurityException_propagatesException() throws IOException {
        // GIVEN a delegate that throws SecurityException
        final String host = "example.com";
        final int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> factory.createSocket(host, port), "SecurityException from delegate should propagate");
        assertEquals("access denied", thrown.getMessage());
        verifyNoInteractions(parameters);
    }
}