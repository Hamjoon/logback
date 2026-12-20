package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Closeable;
import java.io.IOException;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_Test {

    // Mockito will inject a mock for each test method that needs it
    @Mock
    private Closeable mockCloseable;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for each test (handled by @ExtendWith(MockitoExtension.class))
        // Explicit call is not required, but kept for clarity
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void closeQuietly_NullArgument_DoesNothing() {
        // Given: a null Closeable
        Closeable nullCloseable = null;
        // When / Then: method should not throw any exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullCloseable));
    }

    @Test
    void closeQuietly_CloseableClosesSuccessfully_InvokesClose() throws IOException {
        // Given: a mock Closeable that closes without throwing
        // (mock is already injected)
        // When
        CloseUtil.closeQuietly(mockCloseable);
        // Then: verify that close() was called exactly once
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void closeQuietly_CloseableThrowsIOException_DoesNotPropagateException() throws IOException {
        // Given: a mock Closeable that throws IOException on close()
        doThrow(new IOException("simulated IO error")).when(mockCloseable).close();
        // When / Then: the utility method should swallow the exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockCloseable));
        // Verify that close() was still invoked
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void closeQuietly_CloseableThrowsRuntimeException_PropagatesException() throws IOException {
        // Given: a mock Closeable that throws a RuntimeException on close()
        RuntimeException runtimeEx = new RuntimeException("simulated runtime error");
        doThrow(runtimeEx).when(mockCloseable).close();
        // When / Then: the RuntimeException must propagate out of closeQuietly
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CloseUtil.closeQuietly(mockCloseable), "Expected RuntimeException to be propagated");
        assertSame(runtimeEx, thrown, "Propagated exception should be the same instance thrown by the mock");
        // Verify that close() was indeed called before the exception escaped
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void closeQuietly_CloseableThrowsError_PropagatesError() throws IOException {
        // Given: a mock Closeable that throws an Error (e.g., AssertionError) on close()
        AssertionError error = new AssertionError("simulated error");
        doThrow(error).when(mockCloseable).close();
        // When / Then: the Error must propagate out of closeQuietly
        AssertionError thrown = assertThrows(AssertionError.class, () -> CloseUtil.closeQuietly(mockCloseable), "Expected AssertionError to be propagated");
        assertSame(error, thrown, "Propagated error should be the same instance thrown by the mock");
        // Verify that close() was invoked before the error escaped
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void closeQuietly_CloseableThrowsIOExceptionSubclass_IgnoreException() throws IOException {
        // Given: a mock Closeable that throws a subclass of IOException (FileNotFoundException)
        FileNotFoundException fnf = new FileNotFoundException("simulated FNFE");
        doThrow(fnf).when(mockCloseable).close();
        // When / Then: the subclass exception should be swallowed like any IOException
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockCloseable), "FileNotFoundException (subclass of IOException) should be ignored");
        // Verify that close() was called exactly once
        verify(mockCloseable, times(1)).close();
    }
}
