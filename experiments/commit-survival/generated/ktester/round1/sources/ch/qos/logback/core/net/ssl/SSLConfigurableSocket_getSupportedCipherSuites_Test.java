package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedCipherSuites_Test {

    @Mock
    private SSLSocket // mocked SSLSocket used as delegate
    mockDelegate;

    // instance under test
    private SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises @Mock fields, we only need to create the wrapper.
        socket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockDelegate);
    }

    @Test
    void getSupportedCipherSuites_returnsDelegateValues() {
        // GIVEN
        String[] expectedSuites = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedSuites);
        // WHEN
        String[] actualSuites = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expectedSuites, actualSuites, "The cipher suites returned by SSLConfigurableSocket should match those from the delegate SSLSocket");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_returnsTypicalNonEmptyArray() {
        // GIVEN a typical non‑empty list of cipher suites
        String[] expected = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expected, actual, "The method should return exactly the array provided by the delegate");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_returnsEmptyArray() {
        // GIVEN an empty array from the delegate
        String[] expected = new String[0];
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expected, actual, "An empty array from the delegate must be forwarded unchanged");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_returnsNullWhenDelegateReturnsNull() {
        // GIVEN the delegate returns null
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(null);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertNull(actual, "The method should forward a null result without alteration");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_invokesDelegateExactlyOnce() {
        // GIVEN a delegate that returns a simple array
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_FAKE" });
        // WHEN
        socket.getSupportedCipherSuites();
        // THEN
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_returnsSingleElementArray() {
        // GIVEN a single‑element array from the delegate
        String[] expected = { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expected, actual, "A single‑element array must be forwarded unchanged");
    }

    @Test
    void getSupportedCipherSuites_preservesNullElementInArray() {
        // GIVEN an array that contains a null entry
        String[] expected = { null, "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expected, actual, "The null element should be preserved in the returned array");
    }

    @Test
    void getSupportedCipherSuites_propagatesSecurityException() {
        // GIVEN the delegate throws a SecurityException
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        assertThrows(SecurityException.class, () -> socket.getSupportedCipherSuites(), "SecurityException must be propagated unchanged");
    }

    @Test
    void getSupportedCipherSuites_returnsSameArrayInstance() {
        // GIVEN a pre‑created array object returned by the delegate
        String[] delegateArray = { "TLS_SAME_INSTANCE" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(delegateArray);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        assertSame(delegateArray, actual, "The method should return the exact same array instance (no cloning)");
    }

    @Test
    void getSupportedCipherSuites_throwsNPEWhenDelegateIsNull() {
        // GIVEN a socket constructed with a null delegate
        SSLConfigurableSocket nullDelegateSocket = new SSLConfigurableSocket(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, nullDelegateSocket::getSupportedCipherSuites, "Calling the method with a null delegate should result in NullPointerException");
    }

    @Test
    void getSupportedCipherSuites_propagatesIllegalStateException() {
        // GIVEN the delegate throws IllegalStateException (e.g., socket closed)
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(new IllegalStateException("socket closed"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> socket.getSupportedCipherSuites(), "IllegalStateException must be propagated unchanged");
    }

    @Test
    void getSupportedCipherSuites_propagatesRuntimeException() {
        // GIVEN the delegate throws a generic RuntimeException
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(new RuntimeException("unexpected error"));
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> socket.getSupportedCipherSuites(), "RuntimeException must be propagated unchanged");
    }
}
