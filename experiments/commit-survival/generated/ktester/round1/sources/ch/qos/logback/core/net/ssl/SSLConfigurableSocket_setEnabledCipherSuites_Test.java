package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.ArgumentCaptor;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledCipherSuites_Test {

    @Mock
    private SSLSocket mockDelegate;

    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and create the object under test.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockDelegate);
    }

    private static Stream<Arguments> validCipherSuitesProvider() {
        return Stream.of(// single element
        Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" }), // multiple elements
        Arguments.of((Object) new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256" }), // empty array
        Arguments.of((Object) new String[0]), // duplicate entries
        Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA" }), // larger array (10 elements)
        Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA", "TLS_DHE_DSS_WITH_AES_128_CBC_SHA", "TLS_DHE_DSS_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }));
    }

    private static Stream<Arguments> invalidCipherSuitesProvider() {
        return Stream.of(// null array – delegate throws
        Arguments.of((Object) null), // unsupported suite name
        Arguments.of((Object) new String[] { "INVALID_CIPHER_SUITE" }), // array containing a null element
        Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", null }), // mix of valid and invalid suite
        Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "INVALID_CIPHER_SUITE" }));
    }

    @Test
    void setEnabledCipherSuites_delegatesCallToUnderlyingSocket() {
        // GIVEN
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        // WHEN
        sslConfigurableSocket.setEnabledCipherSuites(expectedSuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(expectedSuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withEmptyArray_delegatesCorrectly() {
        // GIVEN
        String[] emptySuites = new String[0];
        // WHEN
        sslConfigurableSocket.setEnabledCipherSuites(emptySuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(emptySuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withNullArray_delegatesNull() {
        // GIVEN
        String[] nullSuites = null;
        // WHEN
        sslConfigurableSocket.setEnabledCipherSuites(nullSuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(nullSuites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index} => suites={0}")
    @MethodSource("validCipherSuitesProvider")
    @DisplayName("Valid cipher suite arrays are forwarded unchanged")
    void setEnabledCipherSuites_validArrays_forwarded(String[] suites) {
        // WHEN
        sslConfigurableSocket.setEnabledCipherSuites(suites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index} => suites={0}")
    @MethodSource("invalidCipherSuitesProvider")
    @DisplayName("Invalid cipher suite arrays cause IllegalArgumentException to propagate")
    void setEnabledCipherSuites_invalidArrays_propagatesException(String[] suites) {
        // GIVEN – configure the mock to throw IllegalArgumentException for the supplied array
        doThrow(new IllegalArgumentException()).when(mockDelegate).setEnabledCipherSuites(suites);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledCipherSuites(suites), "Expected IllegalArgumentException to be thrown");
        assertNotNull(thrown);
        // verify that the delegate was indeed called once
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    @DisplayName("Delegate throws IllegalArgumentException with custom message – wrapper propagates unchanged")
    void setEnabledCipherSuites_delegateThrowsCustomException_propagates() {
        // GIVEN
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        IllegalArgumentException customEx = new IllegalArgumentException("Custom error");
        doThrow(customEx).when(mockDelegate).setEnabledCipherSuites(suites);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setEnabledCipherSuites(suites), "Expected custom IllegalArgumentException to be propagated");
        assertSame(customEx, thrown, "The thrown exception should be the exact instance from the delegate");
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    @DisplayName("Delegate receives the exact same array instance (reference equality)")
    void setEnabledCipherSuites_preservesArrayReference() {
        // GIVEN
        String[] mutableArray = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        // WHEN
        sslConfigurableSocket.setEnabledCipherSuites(mutableArray);
        // THEN – capture the argument and assert reference equality
        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(mockDelegate, times(1)).setEnabledCipherSuites(captor.capture());
        verifyNoMoreInteractions(mockDelegate);
        String[] captured = captor.getValue();
        assertSame(mutableArray, captured, "The delegate should receive the same array instance, not a copy");
    }
}
