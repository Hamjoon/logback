package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultProtocols_Test {

    @Mock
    SSLServerSocket // mocked dependency
    delegate;

    // class under test
    SSLConfigurableServerSocket serverSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked delegate.
        serverSocket = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to avoid cross‑test interference.
        clearInvocations(delegate);
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // GIVEN a typical non‑empty list of protocols
        String[] expected = { "TLSv1.2", "TLSv1.3" };
        when(delegate.getEnabledProtocols()).thenReturn(expected);
        // WHEN the method under test is invoked
        String[] actual = serverSocket.getDefaultProtocols();
        // THEN the exact same array is returned
        assertArrayEquals(expected, actual, "The returned protocols should match those provided by the delegate");
        verify(delegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        // GIVEN an empty array from the delegate
        String[] expected = new String[0];
        when(delegate.getEnabledProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = serverSocket.getDefaultProtocols();
        // THEN the empty array is forwarded unchanged
        assertArrayEquals(expected, actual, "An empty array from the delegate must be returned unchanged");
        verify(delegate).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_propagatesNullWhenDelegateReturnsNull() {
        // GIVEN the delegate returns null (allowed by the SSLServerSocket API)
        when(delegate.getEnabledProtocols()).thenReturn(null);
        // WHEN
        String[] actual = serverSocket.getDefaultProtocols();
        // THEN the null is propagated without alteration
        assertNull(actual, "The method should return null when the delegate returns null");
        verify(delegate).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_returnsSameReferenceAsDelegate() {
        // GIVEN a specific array instance from the delegate
        String[] delegateArray = { "TLSv1.2" };
        when(delegate.getEnabledProtocols()).thenReturn(delegateArray);
        // WHEN
        String[] result = serverSocket.getDefaultProtocols();
        // THEN the returned reference is exactly the same object
        assertSame(delegateArray, result, "The method must return the exact same array instance supplied by the delegate");
        verify(delegate).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_throwsNullPointerExceptionWhenDelegateIsNull() {
        // GIVEN a server socket constructed with a null delegate
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // WHEN / THEN a NullPointerException is thrown when invoking the method
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultProtocols, "Calling getDefaultProtocols on a socket with a null delegate should throw NPE");
    }

    @Test
    void getDefaultProtocols_propagatesIllegalStateExceptionFromDelegate() {
        // GIVEN the delegate throws IllegalStateException
        when(delegate.getEnabledProtocols()).thenThrow(new IllegalStateException("illegal state"));
        // WHEN / THEN the same exception propagates
        IllegalStateException ex = assertThrows(IllegalStateException.class, serverSocket::getDefaultProtocols, "The method should propagate IllegalStateException from the delegate");
        assertEquals("illegal state", ex.getMessage());
        verify(delegate).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_propagatesSecurityExceptionFromDelegate() {
        // GIVEN the delegate throws SecurityException
        when(delegate.getEnabledProtocols()).thenThrow(new SecurityException("security violation"));
        // WHEN / THEN the same exception propagates
        SecurityException ex = assertThrows(SecurityException.class, serverSocket::getDefaultProtocols, "The method should propagate SecurityException from the delegate");
        assertEquals("security violation", ex.getMessage());
        verify(delegate).getEnabledProtocols();
    }
}
