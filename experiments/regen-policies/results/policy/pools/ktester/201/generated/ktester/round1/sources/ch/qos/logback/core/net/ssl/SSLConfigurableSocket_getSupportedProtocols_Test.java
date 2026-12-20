package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedProtocols_Test {

    /**
     * The wrapper under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    /**
     * Mocked {@link SSLSocket} that acts as the delegate.
     */
    @Mock
    private SSLSocket delegate;

    @BeforeEach
    void setupBeforeEach() {
        // By default each test works with a fresh wrapper that uses the mocked delegate.
        sslConfigurableSocket = new SSLConfigurableSocket(delegate);
    }

    @Test
    void getSupportedProtocols_ShouldReturnDelegateValue() {
        // given: the delegate returns a specific array of protocol names
        String[] expected = { "TLSv1.2", "TLSv1.3" };
        given(delegate.getSupportedProtocols()).willReturn(expected);
        // when: the wrapper method is invoked
        String[] actual = sslConfigurableSocket.getSupportedProtocols();
        // then: the result is exactly the same array (reference equality is not required,
        //       but the contents must match)
        assertArrayEquals(expected, actual, "The returned protocol array should match the delegate's array");
    }

    @Test
    void getSupportedProtocols_ShouldHandleEmptyArray() {
        // given: the delegate returns an empty array
        String[] expected = new String[0];
        given(delegate.getSupportedProtocols()).willReturn(expected);
        // when
        String[] actual = sslConfigurableSocket.getSupportedProtocols();
        // then
        assertArrayEquals(expected, actual, "An empty array from the delegate should be propagated unchanged");
    }

    @Test
    void getSupportedProtocols_ShouldPropagateNull() {
        // given: the delegate returns null (unlikely in practice but possible)
        given(delegate.getSupportedProtocols()).willReturn(null);
        // when
        String[] actual = sslConfigurableSocket.getSupportedProtocols();
        // then
        assertNull(actual, "A null return from the delegate should be propagated as null");
    }

    @Test
    void getSupportedProtocols_NullDelegate_ShouldThrowNullPointerException() {
        // given: a wrapper instantiated with a null delegate
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // when / then: invoking the method must throw NPE because the delegate field is null
        assertThrows(NullPointerException.class, socketWithNullDelegate::getSupportedProtocols, "Calling getSupportedProtocols() with a null internal delegate should throw NullPointerException");
    }

    @Test
    void getSupportedProtocols_DelegateThrowsException_ShouldPropagate() {
        // given: the mocked delegate throws an IllegalStateException when queried
        given(delegate.getSupportedProtocols()).willThrow(new IllegalStateException("delegate failure"));
        // when / then: the exception must propagate unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, sslConfigurableSocket::getSupportedProtocols, "Exceptions from the delegate should be propagated without alteration");
        assertEquals("delegate failure", thrown.getMessage(), "The propagated exception should retain the original message");
    }
}
