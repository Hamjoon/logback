package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultProtocols_Test {

    /**
     * Mocked delegate socket used in all test cases.
     */
    @Mock
    private SSLSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket socketWrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the wrapper with the mocked delegate before each test.
        socketWrapper = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interactions leaking between tests.
        reset(mockDelegate);
    }

    private static Stream<Arguments> protocolArraysProvider() {
        return Stream.of(Arguments.of(new String[] { "TLSv1.2" }, "single protocol"), Arguments.of(new String[] { "TLSv1.2", "TLSv1.2" }, "duplicate protocols"), Arguments.of(new String[] { "TLSv1.2", null }, "null element inside array"));
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // GIVEN – a predefined list of protocols that the delegate will report.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // WHEN – the method under test is invoked.
        String[] actualProtocols = socketWrapper.getDefaultProtocols();
        // THEN – the returned array is exactly the one supplied by the delegate.
        assertArrayEquals(expectedProtocols, actualProtocols, "The wrapper should return the delegate's enabled protocols unchanged.");
        // Verify that the wrapper indeed called the delegate method exactly once.
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        when(mockDelegate.getEnabledProtocols()).thenReturn(new String[0]);
        String[] actual = socketWrapper.getDefaultProtocols();
        assertNotNull(actual, "The method must not return null when the delegate returns an empty array.");
        assertEquals(0, actual.length, "The returned array should be empty.");
    }

    @Test
    void getDefaultProtocols_propagatesNullWhenDelegateReturnsNull() {
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        assertNull(socketWrapper.getDefaultProtocols(), "If the delegate returns null, the wrapper must propagate the null value.");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("protocolArraysProvider")
    void getDefaultProtocols_variousContentScenarios(String[] delegateReturn, String description) {
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn);
        String[] actual = socketWrapper.getDefaultProtocols();
        assertArrayEquals(delegateReturn, actual, "The wrapper must return the exact array (including duplicates and nulls) for scenario: " + description);
    }

    @Test
    void getDefaultProtocols_modifyingReturnedArrayDoesNotAffectSubsequentCalls() {
        // The mock returns a *new* array instance on each invocation.
        when(mockDelegate.getEnabledProtocols()).thenAnswer(invocation -> new String[] { "TLSv1.2", "TLSv1.3" });
        // First call – obtain array and mutate it.
        String[] first = socketWrapper.getDefaultProtocols();
        first[0] = "SSLv3";
        // Second call – should receive the original values again because the wrapper
        // does not keep a reference to the mutated array.
        String[] second = socketWrapper.getDefaultProtocols();
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, second, "Subsequent call must not be affected by modifications to the previously returned array.");
    }

    @Test
    void getDefaultProtocols_returnsDifferentArrayInstanceOnEachCallWhenDelegateDoes() {
        // Configure the mock to give a *different* instance each time.
        when(mockDelegate.getEnabledProtocols()).thenAnswer(invocation -> new String[] { "TLSv1.2", "TLSv1.3" });
        String[] first = socketWrapper.getDefaultProtocols();
        String[] second = socketWrapper.getDefaultProtocols();
        assertNotSame(first, second, "Each call should return a distinct array instance (reference inequality).");
        assertArrayEquals(first, second, "Content of both arrays must be equal.");
    }

    @Test
    void getDefaultProtocols_reflectsDelegateChanges() {
        // First call returns one set, second call returns another.
        when(mockDelegate.getEnabledProtocols()).thenReturn(new String[] { "TLSv1.2" }).thenReturn(new String[] { "TLSv1.3", "TLSv1.4" });
        String[] first = socketWrapper.getDefaultProtocols();
        String[] second = socketWrapper.getDefaultProtocols();
        assertArrayEquals(new String[] { "TLSv1.2" }, first, "First call should reflect the first delegate state.");
        assertArrayEquals(new String[] { "TLSv1.3", "TLSv1.4" }, second, "Second call should reflect the updated delegate state.");
    }

    @Test
    void getDefaultProtocols_throwsIllegalStateExceptionFromDelegate() {
        when(mockDelegate.getEnabledProtocols()).thenThrow(new IllegalStateException("socket closed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> socketWrapper.getDefaultProtocols(), "IllegalStateException from delegate must be propagated.");
        assertEquals("socket closed", ex.getMessage());
    }

    @Test
    void getDefaultProtocols_throwsSecurityExceptionFromDelegate() {
        when(mockDelegate.getEnabledProtocols()).thenThrow(new SecurityException("access denied"));
        SecurityException ex = assertThrows(SecurityException.class, () -> socketWrapper.getDefaultProtocols(), "SecurityException from delegate must be propagated.");
        assertEquals("access denied", ex.getMessage());
    }

    @Test
    void getDefaultProtocols_throwsUnsupportedOperationExceptionFromDelegate() {
        when(mockDelegate.getEnabledProtocols()).thenThrow(new UnsupportedOperationException("not supported"));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> socketWrapper.getDefaultProtocols(), "UnsupportedOperationException from delegate must be propagated.");
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void getDefaultProtocols_nullDelegate_throwsNullPointerException() {
        // Create a wrapper with a null delegate – this bypasses the @Mock field.
        SSLConfigurableSocket nullDelegateWrapper = new SSLConfigurableSocket(null);
        assertThrows(NullPointerException.class, nullDelegateWrapper::getDefaultProtocols, "Calling getDefaultProtocols() with a null delegate must throw NPE.");
    }
}