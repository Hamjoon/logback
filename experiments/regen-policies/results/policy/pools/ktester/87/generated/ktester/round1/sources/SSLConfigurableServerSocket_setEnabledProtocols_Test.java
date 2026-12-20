package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledProtocols_Test {

    @Mock
    private SSLServerSocket // mocked underlying socket
    mockDelegate;

    // object under test
    private SSLConfigurableServerSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the object under test with the mocked delegate.
        socket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
        verifyNoMoreInteractions(mockDelegate);
    }

    private static Stream<Arguments> validProtocolArrays() {
        return Stream.of(// typical non‑empty array
        Arguments.of(new String[] { "TLSv1.2", "TLSv1.3" }), // empty array
        Arguments.of(new String[0]), // array with a single null element
        Arguments.of(new String[] { null }), // duplicate entries
        Arguments.of(new String[] { "TLSv1.2", "TLSv1.2" }), // mixed null and valid
        Arguments.of(new String[] { null, "TLSv1.3" }), // empty‑string element
        Arguments.of(new String[] { "" }), Arguments.of(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3", "SSLv2", "SSLv3", "TLSv1.4", "TLSv1.5", "TLSv1.6", // larger list
        "TLSv1.7" }));
    }

    private static Stream<Arguments> delegateExceptionScenarios() {
        return Stream.of(// Unknown protocol – IllegalArgumentException from delegate
        Arguments.of(new String[] { "UNKNOWN_PROTOCOL" }, new IllegalArgumentException()), // Generic runtime failure – RuntimeException from delegate
        Arguments.of(new String[] { "TLSv1.2" }, new RuntimeException()), // Null element – NullPointerException from delegate
        Arguments.of(new String[] { null }, new NullPointerException()), // Empty array rejected by delegate – IllegalArgumentException
        Arguments.of(new String[] {}, new IllegalArgumentException()), // Whitespace‑only element – IllegalArgumentException
        Arguments.of(new String[] { "   " }, new IllegalArgumentException()), // Security manager denies change – SecurityException
        Arguments.of(new String[] { "TLSv1.2" }, new SecurityException()), // Operation not supported – UnsupportedOperationException
        Arguments.of(new String[] { "TLSv1.2" }, new UnsupportedOperationException()));
    }

    @Test
    @DisplayName("setEnabledProtocols should delegate the call to the underlying SSLServerSocket")
    void setEnabledProtocols_delegatesCorrectly() {
        // given
        String[] protocols = { "TLSv1.2", "TLSv1.3" };
        // when
        socket.setEnabledProtocols(protocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    @DisplayName("setEnabledProtocols should handle an empty protocol array")
    void setEnabledProtocols_withEmptyArray() {
        // given
        String[] empty = new String[0];
        // when
        socket.setEnabledProtocols(empty);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(empty);
    }

    @Test
    @DisplayName("setEnabledProtocols should forward a null argument")
    void setEnabledProtocols_withNull() {
        // given
        String[] nullArray = null;
        // when
        socket.setEnabledProtocols(nullArray);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(nullArray);
    }

    @Test
    @DisplayName("Interaction verification – only setEnabledProtocols is called")
    void setEnabledProtocols_interactionVerification() {
        String[] protocols = { "TLSv1.2" };
        socket.setEnabledProtocols(protocols);
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
        // No other delegate methods should be invoked – verified in @AfterEach.
    }

    @ParameterizedTest(name = "Delegate throws {1}")
    @MethodSource("delegateExceptionScenarios")
    void setEnabledProtocols_propagatesDelegateException(String[] protocols, Throwable toThrow) {
        // Arrange – make the mock throw the supplied exception.
        doThrow(toThrow).when(mockDelegate).setEnabledProtocols(protocols);
        // Act & Assert – the same exception type must be propagated.
        Throwable thrown = assertThrows(toThrow.getClass(), () -> socket.setEnabledProtocols(protocols));
        assertSame(toThrow.getClass(), thrown.getClass(), "Expected exception type to be propagated unchanged");
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    @DisplayName("Constructor with null delegate leads to NPE when invoking setEnabledProtocols")
    void setEnabledProtocols_nullDelegate_throwsNPE() {
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setEnabledProtocols(new String[] { "TLSv1.2" }));
        // No interaction verification needed – there is no delegate to verify.
    }
}
