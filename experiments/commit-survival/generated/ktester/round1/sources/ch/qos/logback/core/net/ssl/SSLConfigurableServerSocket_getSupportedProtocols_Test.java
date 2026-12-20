package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getSupportedProtocols_Test {

    @Mock
    private SSLServerSocket // mocked dependency
    mockDelegate;

    // class under test
    private SSLConfigurableServerSocket configurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test for each test method.
        configurableSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockDelegate);
    }

    @Test
    void getSupportedProtocols_ShouldReturnDelegateValue() {
        // GIVEN
        String[] expectedProtocols = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expectedProtocols, actualProtocols, "The returned protocols should match those provided by the delegate");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_TypicalNonEmptyArray() {
        // GIVEN
        String[] expected = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Should forward the exact non‑empty array supplied by the delegate");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_EmptyArray() {
        // GIVEN
        String[] expected = new String[0];
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Empty array must be forwarded unchanged");
    }

    @Test
    void getSupportedProtocols_NullArray() {
        // GIVEN
        when(mockDelegate.getSupportedProtocols()).thenReturn(null);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertNull(actual, "When delegate returns null, the method should return null");
    }

    @Test
    void getSupportedProtocols_DelegateThrowsRuntimeException() {
        // GIVEN
        RuntimeException ex = new RuntimeException("delegate failure");
        when(mockDelegate.getSupportedProtocols()).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurableSocket.getSupportedProtocols(), "RuntimeException from delegate must propagate unchanged");
        assertSame(ex, thrown, "Propagated exception instance should be identical");
    }

    @Test
    void getSupportedProtocols_DuplicateEntries() {
        // GIVEN
        String[] expected = { "TLSv1", "TLSv1", "TLSv1.2" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Array containing duplicates must be returned unchanged");
    }

    @Test
    void getSupportedProtocols_ArrayWithNullElements() {
        // GIVEN
        String[] expected = { null, "TLSv1.2", null };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Array with null entries must be forwarded without alteration");
    }

    @Test
    void getSupportedProtocols_ArrayWithWhitespace() {
        // GIVEN
        String[] expected = { "  TLSv1.2  ", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Whitespace in protocol strings must be preserved");
    }

    @Test
    void getSupportedProtocols_ReturnsSameReference() {
        // GIVEN
        String[] delegateArray = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegateArray);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertSame(delegateArray, actual, "Method should return the exact array instance supplied by the delegate");
    }

    @Test
    void getSupportedProtocols_ModificationReflectsDelegate() {
        // GIVEN
        String[] mutableArray = { "TLSv1.2" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(mutableArray);
        // WHEN
        String[] returned = configurableSocket.getSupportedProtocols();
        // Mutate the returned array
        returned[0] = "MODIFIED";
        // THEN
        assertEquals("MODIFIED", mutableArray[0], "Changes to the returned array must affect the delegate's original array");
    }

    @Test
    void getSupportedProtocols_LargeArray() {
        // GIVEN
        int size = 1000;
        String[] largeArray = new String[size];
        for (int i = 0; i < size; i++) {
            largeArray[i] = "Proto-" + i;
        }
        when(mockDelegate.getSupportedProtocols()).thenReturn(largeArray);
        // WHEN
        String[] actual = configurableSocket.getSupportedProtocols();
        // THEN
        assertArrayEquals(largeArray, actual, "Large arrays must be forwarded in full without truncation");
        assertEquals(size, actual.length, "Array length should be preserved");
    }

    @Test
    void getSupportedProtocols_DelegateFieldIsNull() throws Exception {
        // Construct with a non‑null mock first, then overwrite the final field via reflection.
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(configurableSocket, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurableSocket.getSupportedProtocols(), "Calling method when internal delegate is null must throw NPE");
    }

    @Test
    void getSupportedProtocols_DelegateThrowsSecurityException() {
        // GIVEN
        SecurityException ex = new SecurityException("access denied");
        when(mockDelegate.getSupportedProtocols()).thenThrow(ex);
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> configurableSocket.getSupportedProtocols(), "SecurityException must propagate unchanged");
        assertSame(ex, thrown);
    }

    @Test
    void getSupportedProtocols_DelegateThrowsIllegalArgumentException() {
        // GIVEN
        IllegalArgumentException ex = new IllegalArgumentException("bad argument");
        when(mockDelegate.getSupportedProtocols()).thenThrow(ex);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurableSocket.getSupportedProtocols(), "IllegalArgumentException must propagate unchanged");
        assertSame(ex, thrown);
    }

    @Test
    void getSupportedProtocols_DelegateThrowsAssertionError() {
        // GIVEN
        AssertionError err = new AssertionError("assertion failed");
        when(mockDelegate.getSupportedProtocols()).thenThrow(err);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> configurableSocket.getSupportedProtocols(), "Errors (e.g., AssertionError) must not be caught");
        assertSame(err, thrown);
    }
}
