package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledCipherSuites_Test {

    /**
     * Mocked delegate that the wrapper will forward calls to.
     */
    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableServerSocket socketWrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and create the wrapper.
        socketWrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_forwardsArrayToDelegate() {
        // GIVEN
        String[] expectedSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        // WHEN
        socketWrapper.setEnabledCipherSuites(expectedSuites);
        // THEN
        // Verify that the delegate received exactly the same array reference.
        verify(mockDelegate, times(1)).setEnabledCipherSuites(expectedSuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withEmptyArray_isForwarded() {
        // GIVEN
        String[] emptySuites = new String[0];
        // WHEN
        socketWrapper.setEnabledCipherSuites(emptySuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(emptySuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withNullArray_isForwarded() {
        // GIVEN
        String[] nullSuites = null;
        // WHEN
        socketWrapper.setEnabledCipherSuites(nullSuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(nullSuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_duplicateEntries_forwardedUnchanged() {
        // GIVEN
        String[] dupSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA" };
        // WHEN
        socketWrapper.setEnabledCipherSuites(dupSuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(dupSuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_largeArray_forwardedWithoutIssues() {
        // GIVEN a 20‑element array (stress test)
        String[] largeArray = Stream.iterate(1, i -> i + 1).limit(20).map(i -> "TLS_RSA_WITH_AES_128_CBC_SHA" + i).toArray(String[]::new);
        // WHEN
        socketWrapper.setEnabledCipherSuites(largeArray);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(largeArray);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_arrayReferenceIsPreserved() {
        // GIVEN
        String[] suite = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        // Capture the reference before the call
        String[] beforeRef = suite;
        // WHEN
        socketWrapper.setEnabledCipherSuites(suite);
        // THEN
        // Verify the same reference was passed
        verify(mockDelegate, times(1)).setEnabledCipherSuites(beforeRef);
        // Ensure the caller's array has not been altered
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" }, suite, "The method must not mutate the supplied array");
    }

    @Test
    void setEnabledCipherSuites_nullElement_delegatesAndPropagatesNPE() {
        // GIVEN an array containing a null element
        String[] arrayWithNull = new String[] { null, "TLS_RSA_WITH_AES_128_CBC_SHA" };
        doThrow(new NullPointerException("null element")).when(mockDelegate).setEnabledCipherSuites(arrayWithNull);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> socketWrapper.setEnabledCipherSuites(arrayWithNull));
        assertEquals("null element", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(arrayWithNull);
    }

    @Test
    void setEnabledCipherSuites_unsupportedSuite_throwsIllegalArgumentException() {
        // GIVEN an array with an unsupported suite
        String[] unsupported = new String[] { "UNSUPPORTED_SUITE" };
        doThrow(new IllegalArgumentException("unsupported suite")).when(mockDelegate).setEnabledCipherSuites(unsupported);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(unsupported));
        assertEquals("unsupported suite", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(unsupported);
    }

    @Test
    void setEnabledCipherSuites_mixedSupportedAndUnsupported_throwsIllegalArgumentException() {
        // GIVEN a mixed array
        String[] mixed = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "UNSUPPORTED_SUITE", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        doThrow(new IllegalArgumentException("mixed unsupported")).when(mockDelegate).setEnabledCipherSuites(mixed);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(mixed));
        assertEquals("mixed unsupported", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(mixed);
    }

    @Test
    void setEnabledCipherSuites_delegateThrowsIllegalStateException() {
        // GIVEN an array that triggers a generic runtime exception
        String[] suite = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        doThrow(new IllegalStateException("illegal state")).when(mockDelegate).setEnabledCipherSuites(suite);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> socketWrapper.setEnabledCipherSuites(suite));
        assertEquals("illegal state", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suite);
    }

    @Test
    void setEnabledCipherSuites_emptyString_throwsIllegalArgumentException() {
        // GIVEN an array with an empty string
        String[] emptyString = new String[] { "" };
        doThrow(new IllegalArgumentException("empty string")).when(mockDelegate).setEnabledCipherSuites(emptyString);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(emptyString));
        assertEquals("empty string", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(emptyString);
    }

    @Test
    void setEnabledCipherSuites_whitespaceString_throwsIllegalArgumentException() {
        // GIVEN an array with leading/trailing whitespace
        String[] whitespace = new String[] { " TLS_RSA_WITH_AES_128_CBC_SHA " };
        doThrow(new IllegalArgumentException("whitespace not allowed")).when(mockDelegate).setEnabledCipherSuites(whitespace);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(whitespace));
        assertEquals("whitespace not allowed", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(whitespace);
    }

    @Test
    void setEnabledCipherSuites_delegateThrowsSecurityException() {
        // GIVEN an array that triggers a SecurityException
        String[] suite = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        doThrow(new SecurityException("not allowed")).when(mockDelegate).setEnabledCipherSuites(suite);
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> socketWrapper.setEnabledCipherSuites(suite));
        assertEquals("not allowed", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suite);
    }

    @Test
    void setEnabledCipherSuites_emptyArrayUnsupported_throwsIllegalArgumentException() {
        // GIVEN an empty array that the delegate rejects
        String[] empty = new String[0];
        doThrow(new IllegalArgumentException("empty not supported")).when(mockDelegate).setEnabledCipherSuites(empty);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(empty));
        assertEquals("empty not supported", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(empty);
    }

    @Test
    void setEnabledCipherSuites_excessiveArraySize_throwsIllegalArgumentException() {
        // GIVEN a 100‑element array (exceeds typical limits)
        String[] hugeArray = Stream.iterate(1, i -> i + 1).limit(100).map(i -> "SUITE_" + i).toArray(String[]::new);
        doThrow(new IllegalArgumentException("too many suites")).when(mockDelegate).setEnabledCipherSuites(hugeArray);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledCipherSuites(hugeArray));
        assertEquals("too many suites", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(hugeArray);
    }

    @Test
    void setEnabledCipherSuites_withNullDelegate_throwsNullPointerException() {
        // GIVEN a wrapper constructed with a null delegate
        SSLConfigurableServerSocket wrapperWithNull = new SSLConfigurableServerSocket(null);
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> wrapperWithNull.setEnabledCipherSuites(suites), "Calling setEnabledCipherSuites on a wrapper with a null delegate should NPE");
    }
}
