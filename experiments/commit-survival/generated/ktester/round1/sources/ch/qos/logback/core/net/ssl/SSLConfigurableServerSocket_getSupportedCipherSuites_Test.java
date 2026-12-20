package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getSupportedCipherSuites_Test {

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket sslConfigurableServerSocket;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and create the object under test.
        mocks = MockitoAnnotations.openMocks(this);
        sslConfigurableServerSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        // Help GC (not strictly required).
        sslConfigurableServerSocket = null;
        mockDelegate = null;
    }

    /**
     * Supplies the different delegate return values for the parameterized test.
     */
    private static Stream<Arguments> cipherSuiteProvider() {
        return Stream.of(Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, "non‑empty list"), Arguments.of(new String[] {}, new String[] {}, "empty list"), Arguments.of(null, null, "null list"));
    }

    @Test
    void getSupportedCipherSuites_returnsDelegateValues() {
        // GIVEN
        String[] expectedCipherSuites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);
        // WHEN
        String[] actualCipherSuites = sslConfigurableServerSocket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The returned cipher suites should match those provided by the delegate.");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * Verifies that a {@code null} element inside the array is preserved.
     */
    @Test
    void getSupportedCipherSuites_preservesNullElements() {
        // GIVEN
        String[] delegateArray = new String[] { null, "TLS_AES_128_GCM_SHA256" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(delegateArray);
        // WHEN
        String[] actual = sslConfigurableServerSocket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(delegateArray, actual, "The array should be returned unchanged, including null entries.");
        assertNull(actual[0], "First element should be null.");
        assertEquals("TLS_AES_128_GCM_SHA256", actual[1], "Second element should match the delegate's value.");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * Ensures that the method does **not** create a defensive copy.
     * Modifying the returned array must affect the original delegate array.
     */
    @Test
    void getSupportedCipherSuites_returnsSameInstance() {
        // GIVEN
        String[] delegateArray = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(delegateArray);
        // WHEN
        String[] actual = sslConfigurableServerSocket.getSupportedCipherSuites();
        // THEN
        assertSame(delegateArray, actual, "The method should return the exact same array instance supplied by the delegate.");
        // Mutate the returned array and verify the delegate's view changes as well.
        actual[0] = "MODIFIED";
        assertEquals("MODIFIED", delegateArray[0], "Changing the returned array should reflect in the delegate's original array.");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * When the {@code SSLConfigurableServerSocket} is constructed with a {@code null}
     * delegate, invoking {@code getSupportedCipherSuites()} must throw a
     * {@link NullPointerException}.
     */
    @Test
    void getSupportedCipherSuites_delegateNull_throwsNPE() {
        // Construct with a null delegate – no mocking needed.
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // Expect NPE when the method is called.
        assertThrows(NullPointerException.class, socketWithNullDelegate::getSupportedCipherSuites, "Calling getSupportedCipherSuites() with a null delegate should throw NullPointerException.");
    }
}