package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getSupportedProtocols_Test {

    /**
     * Mocked delegate that the wrapper will forward calls to.
     */
    @Mock
    private SSLServerSocket delegate;

    /**
     * Instance of the class under test.
     */
    private SSLConfigurableServerSocket wrapper;

    @BeforeEach
    void setupBeforeEach() {
        // The production class has a constructor that accepts the delegate.
        wrapper = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that each test only performed the interactions it explicitly expects.
        verifyNoMoreInteractions(delegate);
    }

    /**
     * Supplies various protocol arrays together with a description.
     */
    private static Stream<Arguments> protocolArraysProvider() {
        return Stream.of(Arguments.of(new String[] { "TLSv1.2", "TLSv1.3" }, "Delegate SSLServerSocket returns a typical non‑empty list of supported protocols."), Arguments.of(new String[] {}, "Delegate SSLServerSocket returns an empty array."), Arguments.of(null, "Delegate SSLServerSocket returns null (possible for some custom implementations)."), Arguments.of(new String[] { "TLSv1.1" }, "Delegate returns a single‑element array."), Arguments.of(new String[] { "TLSv1.2", "TLSv1.2", "TLSv1.3" }, "Delegate returns duplicate protocol entries."), Arguments.of(new String[] { "TLSv1.2", null, "TLSv1.3" }, "Delegate returns an array containing a null element."), Arguments.of(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3", "SSLv2", "SSLv3", "DTLSv1.0", "DTLSv1.2" }, "Delegate returns a relatively large protocol list."));
    }

    @Test
    void getSupportedProtocols_returnsDelegateValue() {
        // GIVEN
        String[] expectedProtocols = { "TLSv1.2", "TLSv1.3" };
        when(delegate.getSupportedProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = wrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(expectedProtocols, actualProtocols, "The wrapper should return the exact array provided by the delegate.");
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("protocolArraysProvider")
    void getSupportedProtocols_variousArrays_returnDelegateValue(String[] delegateReturn, String description) {
        // GIVEN
        when(delegate.getSupportedProtocols()).thenReturn(delegateReturn);
        // WHEN
        String[] result = wrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(delegateReturn, result, "The wrapper must return exactly the array supplied by the delegate.");
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_returnsSameInstance_modificationReflected() {
        // GIVEN
        String[] mutableArray = new String[] { "TLSv1.2", "TLSv1.3" };
        when(delegate.getSupportedProtocols()).thenReturn(mutableArray);
        // WHEN
        String[] returned = wrapper.getSupportedProtocols();
        // THEN – the wrapper returns the exact same array instance
        assertSame(mutableArray, returned, "The wrapper should not create a defensive copy; it must return the delegate's array.");
        // Modify the returned array
        returned[0] = "MODIFIED";
        // The delegate's stub still holds the same reference, so a subsequent call sees the change
        String[] afterModification = wrapper.getSupportedProtocols();
        assertEquals("MODIFIED", afterModification[0], "Modifying the returned array must affect the delegate's underlying array.");
        verify(delegate, times(2)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_subsequentCallReflectsDelegateMutation() {
        // GIVEN – first call returns an initial array, second call returns a mutated one
        String[] first = new String[] { "TLSv1.2", "TLSv1.3" };
        String[] second = new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.4" };
        when(delegate.getSupportedProtocols()).thenReturn(first, second);
        // WHEN – first invocation
        String[] result1 = wrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(first, result1);
        // WHEN – second invocation after the delegate "mutates"
        String[] result2 = wrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(second, result2, "A subsequent call must reflect the delegate's mutated state.");
        verify(delegate, times(2)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_exception_nullDelegate_throwsNullPointerException() throws Exception {
        // Create an instance with a null delegate via reflection (constructor is package‑private)
        Constructor<SSLConfigurableServerSocket> ctor = SSLConfigurableServerSocket.class.getDeclaredConstructor(SSLServerSocket.class);
        ctor.setAccessible(true);
        SSLConfigurableServerSocket nullDelegateWrapper = ctor.newInstance((SSLServerSocket) null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, nullDelegateWrapper::getSupportedProtocols, "Calling getSupportedProtocols() with a null internal delegate must throw NPE.");
    }

    @Test
    void getSupportedProtocols_exception_delegateThrowsSecurityException_propagates() {
        // GIVEN
        when(delegate.getSupportedProtocols()).thenThrow(new SecurityException("Denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, wrapper::getSupportedProtocols, "SecurityException from delegate must propagate unchanged.");
        assertEquals("Denied", ex.getMessage());
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_exception_delegateThrowsIllegalArgumentException_propagates() {
        // GIVEN
        when(delegate.getSupportedProtocols()).thenThrow(new IllegalArgumentException("Bad arg"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, wrapper::getSupportedProtocols, "IllegalArgumentException from delegate must propagate unchanged.");
        assertEquals("Bad arg", ex.getMessage());
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_exception_delegateThrowsUnsupportedOperationException_propagates() {
        // GIVEN
        when(delegate.getSupportedProtocols()).thenThrow(new UnsupportedOperationException("Not supported"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::getSupportedProtocols, "UnsupportedOperationException from delegate must propagate unchanged.");
        assertEquals("Not supported", ex.getMessage());
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_returnsDelegateValue_basic() {
        // GIVEN
        String[] expected = { "TLSv1.2", "TLSv1.3" };
        when(delegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = wrapper.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "The wrapper should return the exact array provided by the delegate.");
        verify(delegate, times(1)).getSupportedProtocols();
    }
}