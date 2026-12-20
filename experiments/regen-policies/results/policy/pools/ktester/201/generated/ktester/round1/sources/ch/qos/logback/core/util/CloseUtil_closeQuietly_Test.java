package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Closeable;
import java.io.IOException;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_Test {

    @Mock
    Closeable mockCloseable;

    /**
     * Custom unchecked exception used to verify propagation of user‑defined
     * unchecked throwables.
     */
    static class CustomUncheckedException extends RuntimeException {

        CustomUncheckedException(String message) {
            super(message);
        }
    }

    @Test
    void closeQuietly_nullArgument_returnsSilently() {
        // given
        Closeable nullCloseable = null;
        // when / then – simply ensure no exception is thrown
        Assertions.assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullCloseable));
    }

    @Test
    void closeQuietly_closeableClosesSuccessfully_callsClose() throws IOException {
        // given
        // mockCloseable is already a Mockito mock
        // when
        CloseUtil.closeQuietly(mockCloseable);
        // then
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void closeQuietly_closeableThrowsIOException_isSwallowed() throws IOException {
        // given
        doThrow(new IOException("simulated IO failure")).when(mockCloseable).close();
        // when / then – the method should swallow the exception and not re‑throw it
        Assertions.assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockCloseable));
        // verify that close was still invoked
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that a RuntimeException thrown by {@code close()} propagates out of
     * {@code closeQuietly}.
     */
    @Test
    void closeQuietly_runtimeExceptionPropagated() throws IOException {
        // given
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        doThrow(runtimeEx).when(mockCloseable).close();
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CloseUtil.closeQuietly(mockCloseable));
        assertSame(runtimeEx, thrown, "The original RuntimeException must be propagated");
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that multiple calls on the same {@link Closeable} each result in a
     * separate {@code close()} invocation.
     */
    @Test
    void closeQuietly_multipleCloseCalls() throws IOException {
        // given – mock already prepared; no special behaviour needed
        // when – invoke the utility twice with the same instance
        CloseUtil.closeQuietly(mockCloseable);
        CloseUtil.closeQuietly(mockCloseable);
        // then – close() should have been called twice
        verify(mockCloseable, times(2)).close();
    }

    /**
     * Verify that an {@link Error} (e.g., {@link AssertionError}) thrown by
     * {@code close()} is not caught and propagates.
     */
    @Test
    void closeQuietly_errorPropagated() throws IOException {
        // given
        AssertionError error = new AssertionError("assertion failed");
        doThrow(error).when(mockCloseable).close();
        // when / then
        AssertionError thrown = assertThrows(AssertionError.class, () -> CloseUtil.closeQuietly(mockCloseable));
        assertSame(error, thrown, "The original Error must be propagated");
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that a {@link NullPointerException} thrown by {@code close()} propagates.
     */
    @Test
    void closeQuietly_nullPointerExceptionPropagated() throws IOException {
        // given
        NullPointerException npe = new NullPointerException("null ptr");
        doThrow(npe).when(mockCloseable).close();
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> CloseUtil.closeQuietly(mockCloseable));
        assertSame(npe, thrown, "The original NullPointerException must be propagated");
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that a user‑defined unchecked exception thrown by {@code close()}
     * propagates unchanged.
     */
    @Test
    void closeQuietly_customUncheckedExceptionPropagated() throws IOException {
        // given
        CustomUncheckedException customEx = new CustomUncheckedException("custom unchecked");
        doThrow(customEx).when(mockCloseable).close();
        // when / then
        CustomUncheckedException thrown = assertThrows(CustomUncheckedException.class, () -> CloseUtil.closeQuietly(mockCloseable));
        assertSame(customEx, thrown, "The custom unchecked exception must be propagated");
        verify(mockCloseable, times(1)).close();
    }
}
