package ch.qos.logback.core.joran.action;

import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;

@ExtendWith(MockitoExtension.class)
class IncludeAction_close_Test {

    private IncludeAction includeAction;

    @BeforeEach
    void setupBeforeEach() {
        // IncludeAction has a no‑arg constructor; no external dependencies are needed
        includeAction = new IncludeAction();
    }

    @Test
    void close_NullInputStream_DoesNothing() {
        // Act & Assert – should not throw any exception
        assertDoesNotThrow(() -> includeAction.close(null));
    }

    @Test
    void close_ValidInputStream_ClosesStream(@Mock InputStream mockIn) throws IOException {
        // Arrange – mock is already injected by MockitoExtension
        // Act
        includeAction.close(mockIn);
        // Assert – verify that close() was invoked exactly once
        verify(mockIn, times(1)).close();
    }

    @Test
    void close_InputStreamThrowsIOException_ExceptionSwallowed(@Mock InputStream mockIn) throws IOException {
        // Arrange
        doThrow(new IOException("simulated IO error")).when(mockIn).close();
        // Act & Assert – the method must swallow the exception, so no exception should propagate
        assertDoesNotThrow(() -> includeAction.close(mockIn));
        // Verify that close() was still called despite the exception
        verify(mockIn, times(1)).close();
    }

    /**
     * Case: InputStream.close() throws a subclass of IOException (FileNotFoundException).
     * The subclass should also be swallowed.
     */
    @Test
    void close_InputStreamThrowsFileNotFoundException_SubclassSwallowed(@Mock InputStream mockIn) throws IOException {
        // Arrange
        doThrow(new FileNotFoundException("simulated file not found")).when(mockIn).close();
        // Act & Assert – no exception should escape the method
        assertDoesNotThrow(() -> includeAction.close(mockIn));
        // Verify that close() was invoked exactly once
        verify(mockIn, times(1)).close();
    }

    /**
     * Case: InputStream.close() throws an unchecked RuntimeException.
     * The method only catches IOException, so the RuntimeException must propagate.
     */
    @Test
    void close_InputStreamThrowsRuntimeException_Propagates(@Mock InputStream mockIn) throws IOException {
        // Arrange
        IllegalStateException runtimeEx = new IllegalStateException("simulated unchecked");
        doThrow(runtimeEx).when(mockIn).close();
        // Act & Assert – the unchecked exception should be re‑thrown
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> includeAction.close(mockIn));
        assertSame(runtimeEx, thrown);
        // Verify that close() was indeed called
        verify(mockIn, times(1)).close();
    }

    /**
     * Case: InputStream.close() throws an Error (e.g., AssertionError).
     * Errors are not caught and must propagate unchanged.
     */
    @Test
    void close_InputStreamThrowsError_Propagates(@Mock InputStream mockIn) throws IOException {
        // Arrange
        AssertionError error = new AssertionError("simulated error");
        doThrow(error).when(mockIn).close();
        // Act & Assert – the Error should propagate out of the method
        AssertionError thrown = assertThrows(AssertionError.class, () -> includeAction.close(mockIn));
        assertSame(error, thrown);
        // Verify that close() was invoked before the error was thrown
        verify(mockIn, times(1)).close();
    }
}
