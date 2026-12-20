package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledProtocols_Test {

    @Mock
    private SSLSocket // mocked SSLSocket used by the wrapper
    delegate;

    // instance under test
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh wrapper for each test, using the mocked delegate.
        sslConfigurableSocket = new SSLConfigurableSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the mock so that each test starts clean.
        reset(delegate);
    }

    @Test
    void setEnabledProtocols_delegatesCallToDelegate() {
        // given
        String[] protocols = { "TLSv1.2", "TLSv1.3" };
        // when
        sslConfigurableSocket.setEnabledProtocols(protocols);
        // then
        verify(delegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    void setEnabledProtocols_withEmptyArray_delegatesCall() {
        // given
        String[] empty = new String[0];
        // when
        sslConfigurableSocket.setEnabledProtocols(empty);
        // then
        verify(delegate, times(1)).setEnabledProtocols(empty);
    }

    @Test
    void setEnabledProtocols_withNull_delegatesCall() {
        // given
        String[] nullArray = null;
        // when
        sslConfigurableSocket.setEnabledProtocols(nullArray);
        // then
        verify(delegate, times(1)).setEnabledProtocols(nullArray);
    }

    @Test
    void setEnabledProtocols_nullInput_propagatesNullPointerException() {
        // given
        String[] nullArray = null;
        doThrow(new NullPointerException("protocols is null")).when(delegate).setEnabledProtocols(nullArray);
        // when / then
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setEnabledProtocols(nullArray));
        verify(delegate, times(1)).setEnabledProtocols(nullArray);
    }

    @Test
    void setEnabledProtocols_unsupportedProtocol_propagatesIllegalArgumentException() {
        // given
        String[] protocols = { "UNSUPPORTED_PROTOCOL" };
        doThrow(new IllegalArgumentException("unsupported protocol")).when(delegate).setEnabledProtocols(protocols);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(delegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    void setEnabledProtocols_emptyArray_propagatesIllegalArgumentException() {
        // given
        String[] empty = new String[0];
        doThrow(new IllegalArgumentException("empty protocol array")).when(delegate).setEnabledProtocols(empty);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(empty));
        verify(delegate, times(1)).setEnabledProtocols(empty);
    }

    @Test
    void setEnabledProtocols_arrayWithNullElement_propagatesNullPointerException() {
        // given
        String[] protocols = { null };
        doThrow(new NullPointerException("null element in array")).when(delegate).setEnabledProtocols(protocols);
        // when / then
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(delegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    void setEnabledProtocols_arrayWithEmptyString_propagatesIllegalArgumentException() {
        // given
        String[] protocols = { "" };
        doThrow(new IllegalArgumentException("empty string protocol")).when(delegate).setEnabledProtocols(protocols);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledProtocols(protocols));
        verify(delegate, times(1)).setEnabledProtocols(protocols);
    }
}
