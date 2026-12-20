package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledProtocols_Test {

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket sslConfigurableServerSocket;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initializes @Mock fields, we just need to create the wrapper.
        sslConfigurableServerSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(mockDelegate);
    }

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideSetEnabledProtocolsCases() {
        return Stream.of(// Typical non‑empty array – should be forwarded unchanged.
        Arguments.of("Typical non‑empty array", new String[] { "TLSv1.2", "TLSv1.3" }, null), // Empty array – should be forwarded unchanged.
        Arguments.of("Empty array", new String[0], null), // Null array – delegate is expected to throw NPE which propagates.
        Arguments.of("Null array", null, NullPointerException.class), // Unsupported protocol – delegate throws IAE.
        Arguments.of("Unsupported protocol name", new String[] { "SSLv2" }, IllegalArgumentException.class), // Duplicate supported protocols – should be forwarded unchanged.
        Arguments.of("Duplicate supported protocols", new String[] { "TLSv1.2", "TLSv1.2" }, null), // Single supported protocol – should be forwarded unchanged.
        Arguments.of("Single supported protocol", new String[] { "TLSv1.2" }, null), // Array containing a null element – delegate throws NPE.
        Arguments.of("Array with null element", new String[] { "TLSv1.2", null }, NullPointerException.class), // Empty string as protocol – delegate throws IAE.
        Arguments.of("Empty string protocol", new String[] { "" }, IllegalArgumentException.class), // Mixed supported and unsupported – delegate throws IAE.
        Arguments.of("Mixed supported and unsupported protocols", new String[] { "TLSv1.2", "SSLv2" }, IllegalArgumentException.class), // Larger array with all typical protocols – should be forwarded unchanged.
        Arguments.of("All typical supported protocols", new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" }, null), // Leading space in protocol name – delegate throws IAE.
        Arguments.of("Protocol name with leading space", new String[] { " TLSv1.2" }, IllegalArgumentException.class), // Trailing space in protocol name – delegate throws IAE.
        Arguments.of("Protocol name with trailing space", new String[] { "TLSv1.2 " }, IllegalArgumentException.class), // Protocol name consisting only of whitespace – delegate throws IAE.
        Arguments.of("Protocol name only whitespace", new String[] { "   " }, IllegalArgumentException.class), // Duplicate unsupported protocols – delegate throws IAE.
        Arguments.of("Duplicate unsupported protocols", new String[] { "SSLv2", "SSLv2" }, IllegalArgumentException.class), // Null element first, then valid protocol – delegate throws NPE.
        Arguments.of("Array starts with null then valid protocol", new String[] { null, "TLSv1.2" }, NullPointerException.class));
    }

    @Test
    void givenProtocolArray_whenSetEnabledProtocols_thenDelegateReceivesSameArray() {
        // given
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        // when
        sslConfigurableServerSocket.setEnabledProtocols(protocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void givenEmptyArray_whenSetEnabledProtocols_thenDelegateReceivesEmptyArray() {
        // given
        String[] emptyProtocols = new String[0];
        // when
        sslConfigurableServerSocket.setEnabledProtocols(emptyProtocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(emptyProtocols);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void givenNullArray_whenSetEnabledProtocols_thenDelegateReceivesNull() {
        // given
        String[] nullProtocols = null;
        // when
        sslConfigurableServerSocket.setEnabledProtocols(nullProtocols);
        // then
        verify(mockDelegate, times(1)).setEnabledProtocols(nullProtocols);
        verifyNoMoreInteractions(mockDelegate);
    }

    /**
     * Parameterized test that covers every scenario described in the JSON test
     * cases.  For each case we either expect the delegate to be called without
     * throwing, or we expect a specific exception to be propagated.
     *
     * @param description        human‑readable description of the case
     * @param protocols          array passed to {@code setEnabledProtocols}
     * @param expectedException  exception class the delegate should throw,
     *                           or {@code null} when no exception is expected
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSetEnabledProtocolsCases")
    void setEnabledProtocols_variousScenarios(String description, String[] protocols, Class<? extends Throwable> expectedException) {
        // -----------------------------------------------------------------
        // Arrange – configure the mock to throw when an exception is expected.
        // -----------------------------------------------------------------
        if (expectedException != null) {
            if (protocols == null) {
                // null argument – use Mockito's isNull matcher.
                doThrow(expectedException).when(mockDelegate).setEnabledProtocols((String[]) isNull());
            } else {
                // Use eq matcher to match the exact array reference.
                doThrow(expectedException).when(mockDelegate).setEnabledProtocols(eq(protocols));
            }
        }
        // -----------------------------------------------------------------
        // Act & Assert – either verify normal forwarding or exception propagation.
        // -----------------------------------------------------------------
        if (expectedException == null) {
            // No exception expected – method should complete normally.
            assertDoesNotThrow(() -> sslConfigurableServerSocket.setEnabledProtocols(protocols), "Method threw an unexpected exception for case: " + description);
            // Verify that the delegate received exactly the same array instance.
            verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
        } else {
            // An exception is expected to propagate from the delegate.
            Throwable thrown = assertThrows(expectedException, () -> sslConfigurableServerSocket.setEnabledProtocols(protocols), "Expected exception not thrown for case: " + description);
            assertNotNull(thrown, "Thrown exception should not be null");
            // The mock should have been invoked once before throwing.
            verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
        }
        // Ensure no other interactions with the mock.
        verifyNoMoreInteractions(mockDelegate);
    }
}
