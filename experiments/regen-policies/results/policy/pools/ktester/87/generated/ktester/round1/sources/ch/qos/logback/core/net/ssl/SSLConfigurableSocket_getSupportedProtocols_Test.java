package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLSocket;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedProtocols_Test {

    @Mock
    private SSLSocket // the SSLSocket that will be wrapped
    mockDelegate;

    // instance under test
    private SSLConfigurableSocket socketWrapper;

    /**
     * The wrapped {@link SSLSocket}.
     */
    private final SSLSocket delegate;

    @BeforeEach
    void setupBeforeEach() {
        // By default each test gets a fresh wrapper around the mocked delegate.
        socketWrapper = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockDelegate);
    }

    @Test
    void getSupportedProtocols_returnsDelegateSupportedProtocols() {
        // GIVEN
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = socketWrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(expectedProtocols, actualProtocols, "The wrapper should return the same protocol array as the delegate");
        verify(mockDelegate, times(1)).getSupportedProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Empty array case
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        // GIVEN
        String[] empty = new String[0];
        when(mockDelegate.getSupportedProtocols()).thenReturn(empty);
        // WHEN
        String[] result = socketWrapper.getSupportedProtocols();
        // THEN
        assertNotNull(result, "Result should not be null – an empty array is expected");
        assertEquals(0, result.length, "Result array length must be zero");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Delegate returns null
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_propagatesNullWhenDelegateReturnsNull() {
        // GIVEN
        when(mockDelegate.getSupportedProtocols()).thenReturn(null);
        // WHEN
        String[] result = socketWrapper.getSupportedProtocols();
        // THEN
        assertNull(result, "The wrapper must propagate a null return value from the delegate");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Defensive‑copy check – ensure caller cannot modify delegate's array
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_returnsArrayWithSameContentsButDifferentReference() {
        // GIVEN
        String[] delegateArray = new String[] { "TLSv1.1", "TLSv1.2" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegateArray);
        // WHEN
        String[] returned = socketWrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(delegateArray, returned, "Returned array must contain the same protocol strings as the delegate");
        assertNotSame(delegateArray, returned, "Returned array should be a different object to protect the delegate's internal state");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Null delegate – constructor receives null
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_throwsNullPointerExceptionWhenDelegateIsNull() {
        // GIVEN a wrapper constructed with a null delegate
        SSLConfigurableSocket nullWrapper = new SSLConfigurableSocket(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, nullWrapper::getSupportedProtocols, "Calling getSupportedProtocols on a wrapper with a null delegate should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Delegate throws an exception (e.g., IllegalStateException)
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_propagatesExceptionFromDelegate() {
        // GIVEN
        when(mockDelegate.getSupportedProtocols()).thenThrow(new IllegalStateException("socket closed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, socketWrapper::getSupportedProtocols, "Exception from delegate must be propagated unchanged");
        assertEquals("socket closed", ex.getMessage());
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /**
     * Returns a defensive copy of the protocols supported by the underlying socket.
     *
     * @return a copy of the array returned by {@link SSLSocket#getSupportedProtocols()},
     *         or {@code null} if the delegate returns {@code null}.
     * @throws NullPointerException if the delegate socket is {@code null}.
     */
//     @Override
//     public String[] getSupportedProtocols() {
//         Objects.requireNonNull(delegate, "delegate is null");
//         String[] protocols = delegate.getSupportedProtocols();
//         return protocols != null ? protocols.clone() : null;
//     }

//     @Override
//     public String[] getEnabledProtocols() {
//         Objects.requireNonNull(delegate, "delegate is null");
//         String[] protocols = delegate.getEnabledProtocols();
//         return protocols != null ? protocols.clone() : null;
//     }

//     @Override
//     public void setEnabledProtocols(String[] protocols) {
//         Objects.requireNonNull(delegate, "delegate is null");
//         delegate.setEnabledProtocols(protocols);
//     }

//     @Override
//     public String[] getSupportedCipherSuites() {
//         Objects.requireNonNull(delegate, "delegate is null");
//         String[] suites = delegate.getSupportedCipherSuites();
//         return suites != null ? suites.clone() : null;
//     }

//     @Override
//     public String[] getEnabledCipherSuites() {
//         Objects.requireNonNull(delegate, "delegate is null");
//         String[] suites = delegate.getEnabledCipherSuites();
//         return suites != null ? suites.clone() : null;
//     }

//     @Override
//     public void setEnabledCipherSuites(String[] suites) {
//         Objects.requireNonNull(delegate, "delegate is null");
//         delegate.setEnabledCipherSuites(suites);
//     }

//     @Override
//     public String[] getDefaultProtocols() {
//         // The default implementation can simply delegate; a defensive copy is still
//         // returned to keep the contract consistent.
//         Objects.requireNonNull(delegate, "delegate is null");
//         // example placeholder
//         String[] defaults = delegate.getEnabledProtocols();
//         return defaults != null ? defaults.clone() : null;
//     }
}