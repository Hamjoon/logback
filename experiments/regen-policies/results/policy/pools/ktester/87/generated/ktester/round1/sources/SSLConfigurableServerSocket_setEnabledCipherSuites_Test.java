package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledCipherSuites_Test {

    /**
     * Mocked delegate that the wrapper will forward calls to.
     */
    private SSLServerSocket mockDelegate;

    /**
     * Instance of the class under test.
     */
    private SSLConfigurableServerSocket wrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockDelegate = mock(SSLServerSocket.class);
        wrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to clear any interactions recorded during the test.
        reset(mockDelegate);
    }

    private static Stream<Arguments> validSuitesProvider() {
        return Stream.of(Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }), Arguments.of(new String[0]));
    }

    @Test
    void setEnabledCipherSuites_delegatesToDelegate() {
        // GIVEN
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        // WHEN
        wrapper.setEnabledCipherSuites(suites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withEmptyArray_delegatesCorrectly() {
        // GIVEN
        String[] empty = new String[0];
        // WHEN
        wrapper.setEnabledCipherSuites(empty);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(empty));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withNullArgument_delegatesNull() {
        // GIVEN
        // Configure the mock to throw NPE when null is supplied, mirroring real SSLServerSocket behaviour.
        doThrow(new NullPointerException("delegate null argument")).when(mockDelegate).setEnabledCipherSuites((String[]) isNull());
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> wrapper.setEnabledCipherSuites(null));
        assertEquals("delegate null argument", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites((String[]) isNull());
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "[{index}] suites={0}")
    @MethodSource("validSuitesProvider")
    void setEnabledCipherSuites_delegatesCorrectly(String[] suites) {
        // GIVEN – suites are supplied by the method source
        // WHEN
        wrapper.setEnabledCipherSuites(suites);
        // THEN – the same array instance must be passed to the delegate
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withNullArgument_propagatesDelegateException() {
        // GIVEN – configure the mock to throw NPE when null is passed
        doThrow(new NullPointerException("delegate does not accept null")).when(mockDelegate).setEnabledCipherSuites((String[]) isNull());
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> wrapper.setEnabledCipherSuites(null));
        assertEquals("delegate does not accept null", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites((String[]) isNull());
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_invalidCipherSuite_propagatesIllegalArgumentException() {
        String[] suites = { "INVALID_SUITE" };
        // Configure the mock to throw IllegalArgumentException for this exact array
        doThrow(new IllegalArgumentException("unsupported suite")).when(mockDelegate).setEnabledCipherSuites(argThat(arr -> arr != null && arr.length == 1 && "INVALID_SUITE".equals(arr[0])));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> wrapper.setEnabledCipherSuites(suites));
        assertEquals("unsupported suite", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_arrayContainingNullElement_propagatesException() {
        String[] suites = { "TLS_AES_128_GCM_SHA256", null, "TLS_AES_256_GCM_SHA384" };
        // The delegate is expected to reject a null element – we simulate IllegalArgumentException
        doThrow(new IllegalArgumentException("null element not allowed")).when(mockDelegate).setEnabledCipherSuites(argThat(arr -> arr != null && arr.length == 3 && arr[1] == null));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> wrapper.setEnabledCipherSuites(suites));
        assertEquals("null element not allowed", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_emptyStringSuite_propagatesIllegalArgumentException() {
        String[] suites = { "" };
        // Simulate the delegate throwing IllegalArgumentException for an empty suite name
        doThrow(new IllegalArgumentException("empty suite name")).when(mockDelegate).setEnabledCipherSuites(argThat(arr -> arr != null && arr.length == 1 && "".equals(arr[0])));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> wrapper.setEnabledCipherSuites(suites));
        assertEquals("empty suite name", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_whitespaceStringSuite_propagatesIllegalArgumentException() {
        String[] suites = { " " };
        doThrow(new IllegalArgumentException("whitespace suite name")).when(mockDelegate).setEnabledCipherSuites(argThat(arr -> arr != null && arr.length == 1 && " ".equals(arr[0])));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> wrapper.setEnabledCipherSuites(suites));
        assertEquals("whitespace suite name", ex.getMessage());
        verify(mockDelegate, times(1)).setEnabledCipherSuites(same(suites));
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledCipherSuites_withNullDelegate_throwsNullPointerException() {
        // GIVEN – wrapper constructed with a null delegate
        SSLConfigurableServerSocket wrapperWithNullDelegate = new SSLConfigurableServerSocket(null);
        String[] suites = { "TLS_AES_128_GCM_SHA256" };
        // WHEN / THEN – calling the method should result in NPE because the underlying field is null
        NullPointerException ex = assertThrows(NullPointerException.class, () -> wrapperWithNullDelegate.setEnabledCipherSuites(suites));
        // The exact message is JVM‑dependent; we only assert that an NPE is thrown.
        assertNotNull(ex);
    }
}
