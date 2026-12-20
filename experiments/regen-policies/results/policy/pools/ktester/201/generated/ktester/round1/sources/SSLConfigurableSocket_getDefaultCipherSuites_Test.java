package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultCipherSuites_Test {

    /**
     * Mocked delegate socket used in all tests.
     */
    @Mock
    private SSLSocket delegateMock;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The @Mock annotation together with MockitoExtension already creates the mock.
        // Define default behaviour for the delegate – can be overridden in individual tests.
        when(delegateMock.getEnabledCipherSuites()).thenReturn(new String[] { "TLS_AES_128_GCM_SHA256" });
        sslConfigurableSocket = new SSLConfigurableSocket(delegateMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(delegateMock);
        sslConfigurableSocket = null;
    }

    /**
     * Supplies the data for {@link #getDefaultCipherSuites_normalBehavior(String[], String[])}.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// Normal case – two typical cipher suite names
        Arguments.of(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }), // Edge case – empty array
        Arguments.of(new String[0], new String[0]));
    }

    @Test
    void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        // GIVEN – the delegate mock is already configured in @BeforeEach
        // (the "given" phase is handled by the setup method).
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(new String[] { "TLS_AES_128_GCM_SHA256" }, result, "The returned cipher suites should match those from the delegate socket");
        // Verify that the wrapper really delegated the call.
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_propagatesEmptyArray() {
        // GIVEN
        when(delegateMock.getEnabledCipherSuites()).thenReturn(new String[0]);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Result should be an empty array");
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_propagatesMultipleSuites() {
        // GIVEN
        String[] suites = { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256" };
        when(delegateMock.getEnabledCipherSuites()).thenReturn(suites);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(suites, result);
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    /**
     * Parameterised test covering:
     * <ul>
     *   <li>delegate returns a populated array</li>
     *   <li>delegate returns an empty array</li>
     * </ul>
     */
    @ParameterizedTest(name = "delegate returns {0}")
    @MethodSource("normalBehaviorProvider")
    void getDefaultCipherSuites_normalBehavior(String[] delegateReturn, String[] expected) {
        // GIVEN – configure the mock for this particular case
        when(delegateMock.getEnabledCipherSuites()).thenReturn(delegateReturn);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN – the result must be exactly the array supplied by the delegate
        assertArrayEquals(expected, result, "The returned cipher suites should match those from the delegate socket");
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    /**
     * Verifies that constructing the wrapper with a {@code null} delegate
     * leads to a {@link NullPointerException} when {@code getDefaultCipherSuites()}
     * is invoked.
     */
    @Test
    void getDefaultCipherSuites_nullDelegate_throwsNPE() {
        // GIVEN – a wrapper with a null delegate
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // WHEN / THEN – calling the method must throw NPE
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultCipherSuites, "Calling getDefaultCipherSuites() on a wrapper with a null delegate should throw NullPointerException");
    }

    @Test
    void getDefaultCipherSuites_delegateThrowsSecurityException_propagates() {
        // GIVEN – mock configured to throw SecurityException
        when(delegateMock.getEnabledCipherSuites()).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN – the exception must propagate unchanged
        assertThrows(SecurityException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "SecurityException from the delegate should be propagated");
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_delegateThrowsIllegalArgumentException_propagates() {
        // GIVEN – mock configured to throw IllegalArgumentException
        when(delegateMock.getEnabledCipherSuites()).thenThrow(new IllegalArgumentException("invalid state"));
        // WHEN / THEN – the exception must propagate unchanged
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "IllegalArgumentException from the delegate should be propagated");
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_delegateReturnsNull_returnsNull() {
        // GIVEN – mock returns null instead of a String[]
        when(delegateMock.getEnabledCipherSuites()).thenReturn(null);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN – the wrapper forwards the null without throwing
        assertNull(result, "When the delegate returns null, getDefaultCipherSuites() should also return null");
        verify(delegateMock, times(1)).getEnabledCipherSuites();
    }
}
