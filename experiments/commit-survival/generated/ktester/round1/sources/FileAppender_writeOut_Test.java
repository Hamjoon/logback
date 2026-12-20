package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_writeOut_Test {

    /**
     * The spy instance used in all tests.
     */
    private FileAppender<String> appenderSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of FileAppender (anonymous subclass) and spy it.
        FileAppender<String> realAppender = new FileAppender<String>() {
        };
        appenderSpy = Mockito.spy(realAppender);
        // Start the appender so that it is ready for writeOut calls.
        appenderSpy.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appenderSpy != null) {
            appenderSpy.stop();
        }
    }

    /**
     * When {@code prudent} is {@code true} the {@code safeWriteOut} method must be
     * invoked exactly once.
     */
//     @Test
//     void writeOut_PrudentTrue_InvokesSafeWriteOut() throws IOException {
//         // Arrange
//         appenderSpy.setPrudent(true);
//         // Stub the protected safeWriteOut method – we only want to verify the call,
//         // not execute the real file‑locking logic.
//         doNothing().when(appenderSpy).safeWriteOut(any());
//         // Act
//         appenderSpy.writeOut("test-event");
//         // Assert
//         verify(appenderSpy, times(1)).safeWriteOut("test-event");
//     }

    /**
     * When {@code prudent} is {@code false} the {@code safeWriteOut} method must **not**
     * be called. The call should be delegated to the superclass implementation.
     */
//     @Test
//     void writeOut_PrudentFalse_DoesNotInvokeSafeWriteOut() throws IOException {
//         // Arrange
//         appenderSpy.setPrudent(false);
//         // Ensure that safeWriteOut would throw if it were called – this helps us
//         // to be certain it is not invoked.
//         doThrow(new AssertionError("safeWriteOut should not be called")).when(appenderSpy).safeWriteOut(any());
//         // Act & Assert – we only check that no AssertionError is thrown.
//         assertDoesNotThrow(() -> appenderSpy.writeOut("another-event"));
//         // Verify that safeWriteOut was indeed never called.
//         verify(appenderSpy, never()).safeWriteOut(any());
//     }

    @Test
    void writeOut_PrudentFalse_DelegatesToSuper_NoException() throws IOException {
        // Arrange
        appenderSpy.setPrudent(false);
        // Stub the superclass hook – in OutputStreamAppender it ends up calling subAppend.
        doNothing().when(appenderSpy).subAppend(any());
        // Act
        String event = "normal-event";
        appenderSpy.writeOut(event);
        // Assert
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void writeOut_PrudentFalse_DelegatesToSuper_IOExceptionPropagated() {
        // Arrange
        appenderSpy.setPrudent(false);
        IOException ioException = new IOException("super failure");
        doThrow(ioException).when(appenderSpy).subAppend(any());
        // Act & Assert
        String event = "event-causing-io";
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(event));
        Assertions.assertSame(ioException, thrown);
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void writeOut_PrudentFalse_NullEvent_NoException() throws IOException {
        // Arrange
        appenderSpy.setPrudent(false);
        doNothing().when(appenderSpy).subAppend(any());
        // Act
        appenderSpy.writeOut(null);
        // Assert
        verify(appenderSpy, times(1)).subAppend(null);
    }

    @Test
    void writeOut_PrudentFalse_NullEvent_IOExceptionPropagated() {
        // Arrange
        appenderSpy.setPrudent(false);
        IOException ioException = new IOException("super null failure");
        doThrow(ioException).when(appenderSpy).subAppend(any());
        // Act & Assert
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(null));
        Assertions.assertSame(ioException, thrown);
        verify(appenderSpy, times(1)).subAppend(null);
    }

    @Test
    void writeOut_PrudentTrue_UsesSafeWriteOut_NoException() throws IOException {
        // Arrange
        appenderSpy.setPrudent(true);
        // No stubbing – we just want to ensure the super path is not taken.
        // Act
        String event = "prudent-event";
        appenderSpy.writeOut(event);
        // Assert
        verify(appenderSpy, never()).subAppend(any());
    }

//     @Test
//     void writeOut_PrudentTrue_SafeWriteOut_IOExceptionPropagated() {
//         // Arrange
//         appenderSpy.setPrudent(true);
//         IOException ioException = new IOException("safeWriteOut failure");
//         doThrow(ioException).when(appenderSpy).safeWriteOut(any());
//         // Act & Assert
//         String event = "event-causing-io";
//         IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(event));
//         Assertions.assertSame(ioException, thrown);
//         verify(appenderSpy, times(1)).safeWriteOut(event);
//         verify(appenderSpy, never()).subAppend(any());
//     }

    @Test
    void writeOut_PrudentTrue_NullEvent_NoException() throws IOException {
        // Arrange
        appenderSpy.setPrudent(true);
        // Act
        appenderSpy.writeOut(null);
        // Assert – still no call to subAppend.
        verify(appenderSpy, never()).subAppend(any());
    }

//     @Test
//     void writeOut_PrudentTrue_NullEvent_IOExceptionPropagated() {
//         // Arrange
//         appenderSpy.setPrudent(true);
//         IOException ioException = new IOException("safeWriteOut null failure");
//         doThrow(ioException).when(appenderSpy).safeWriteOut(any());
//         // Act & Assert
//         IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(null));
//         Assertions.assertSame(ioException, thrown);
//         verify(appenderSpy, times(1)).safeWriteOut(null);
//         verify(appenderSpy, never()).subAppend(any());
//     }

    @Test
    void writeOut_PrudentTrue_UsesSuperPath_NeverCallsSubAppend() throws IOException {
        // Arrange
        appenderSpy.setPrudent(true);
        // We cannot stub the private safeWriteOut, but we can verify that
        // the superclass path (subAppend) is not taken.
        doNothing().when(appenderSpy).subAppend(any());
        // Act
        String event = "prudent-event";
        appenderSpy.writeOut(event);
        // Assert
        verify(appenderSpy, never()).subAppend(any());
    }

    @Test
    void writeOut_PrudentTrue_NullEvent_UsesSuperPath_NeverCallsSubAppend() throws IOException {
        // Arrange
        appenderSpy.setPrudent(true);
        doNothing().when(appenderSpy).subAppend(any());
        // Act
        appenderSpy.writeOut(null);
        // Assert
        verify(appenderSpy, never()).subAppend(any());
    }

    /**
     * When {@code prudent} is {@code true} the call should NOT be delegated to
     * {@code subAppend}.  The private {@code safeWriteOut} method is exercised
     * internally, but we verify the super‑class path is not taken.
     */
    @Test
    void writeOut_PrudentTrue_DoesNotCallSubAppend() throws IOException {
        // Arrange
        appenderSpy.setPrudent(true);
        // Act
        appenderSpy.writeOut("test-event");
        // Assert – subAppend must never be invoked.
        verify(appenderSpy, never()).subAppend(any());
    }
}