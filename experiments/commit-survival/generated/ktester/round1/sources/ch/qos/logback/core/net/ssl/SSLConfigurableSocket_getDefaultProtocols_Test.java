package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import javax.net.ssl.SSLSocket;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultProtocols_Test {

    @Mock
    private SSLSocket // mocked dependency
    delegate;

    // class under test
    private SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test for each test method.
        socket = new SSLConfigurableSocket(delegate);
    }

    /**
     * Supplies different arrays that the mocked delegate may return.
     * Includes a non‑empty array and an empty array.
     */
    private static Stream<String[]> provideEnabledProtocols() {
        return Stream.of(new String[] { "TLSv1.2", "TLSv1.3" }, // empty array case
        new String[] {});
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // given
        String[] expectedProtocols = { "TLSv1.2", "TLSv1.3" };
        when(delegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // when
        String[] actualProtocols = socket.getDefaultProtocols();
        // then
        assertArrayEquals(expectedProtocols, actualProtocols, "The returned protocols should match those provided by the delegate SSLSocket");
        verify(delegate).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_propagatesRuntimeException() {
        // given
        RuntimeException ex = new RuntimeException("runtime failure");
        when(delegate.getEnabledProtocols()).thenThrow(ex);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> socket.getDefaultProtocols(), "RuntimeException from delegate must be propagated");
        assertSame(ex, thrown, "The exact exception instance should be propagated");
    }

    @Test
    void getDefaultProtocols_propagatesSecurityException() {
        // given
        SecurityException ex = new SecurityException("security violation");
        when(delegate.getEnabledProtocols()).thenThrow(ex);
        // when / then
        SecurityException thrown = assertThrows(SecurityException.class, () -> socket.getDefaultProtocols(), "SecurityException from delegate must be propagated");
        assertSame(ex, thrown);
    }

    @Test
    void getDefaultProtocols_propagatesIllegalStateException() {
        // given
        IllegalStateException ex = new IllegalStateException("illegal state");
        when(delegate.getEnabledProtocols()).thenThrow(ex);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> socket.getDefaultProtocols(), "IllegalStateException from delegate must be propagated");
        assertSame(ex, thrown);
    }

    @Test
    void getDefaultProtocols_nullDelegate_throwsNullPointerException() {
        // Arrange: create a socket with a null delegate
        SSLConfigurableSocket socketWithNull = new SSLConfigurableSocket(null);
        // Act & Assert
        assertThrows(NullPointerException.class, socketWithNull::getDefaultProtocols, "Calling getDefaultProtocols() on a socket with a null delegate should throw NPE");
    }
}