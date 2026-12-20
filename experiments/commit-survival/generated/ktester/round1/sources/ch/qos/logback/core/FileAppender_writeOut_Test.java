package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;

@ExtendWith(MockitoExtension.class)
class FileAppender_writeOut_Test {

    /**
     * The spy instance used in all tests.
     */
    private FileAppender<String> appenderSpy;

    /**
     * Mock encoder used to avoid NPEs and to simulate {@link IOException}s.
     */
    @Mock
    private Encoder<String> mockEncoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of FileAppender (anonymous subclass) and spy it.
        FileAppender<String> realAppender = new FileAppender<String>() {
        };
        // The encoder must be set before the appender is started.
        realAppender.setEncoder(mockEncoder);
        // The file property must be non‑null; otherwise {@code start()} will fail.
        realAppender.setFile("target/test.log");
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

    @Test
    void writeOut_PrudentFalse_DelegatesToSuper_NoException() throws IOException {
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
        appenderSpy.setPrudent(false);
        IOException ioException = new IOException("super failure");
        // The exception is thrown from the encoder, which is declared to throw IOException.
        when(mockEncoder.encode(any())).thenThrow(ioException);
        // Act & Assert
        String event = "event-causing-io";
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(event));
        Assertions.assertSame(ioException, thrown);
        // subAppend must have been invoked before the exception escaped.
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void writeOut_PrudentFalse_NullEvent_NoException() throws IOException {
        appenderSpy.setPrudent(false);
        doNothing().when(appenderSpy).subAppend(any());
        // Act
        appenderSpy.writeOut(null);
        // Assert
        verify(appenderSpy, times(1)).subAppend(null);
    }

    @Test
    void writeOut_PrudentFalse_NullEvent_IOExceptionPropagated() {
        appenderSpy.setPrudent(false);
        IOException ioException = new IOException("super null failure");
        when(mockEncoder.encode(any())).thenThrow(ioException);
        // Act & Assert
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appenderSpy.writeOut(null));
        Assertions.assertSame(ioException, thrown);
        verify(appenderSpy, times(1)).subAppend(null);
    }

    @Test
    void writeOut_PrudentTrue_UsesSafeWriteOut_NoException() throws IOException {
        appenderSpy.setPrudent(true);
        // No stubbing – we just want to ensure the super path is not taken.
        // Act
        String event = "prudent-event";
        appenderSpy.writeOut(event);
        // Assert – safeWriteOut should have been called internally, but subAppend must not.
        verify(appenderSpy, never()).subAppend(any());
    }

    @Test
    void writeOut_PrudentTrue_NullEvent_NoException() throws IOException {
        appenderSpy.setPrudent(true);
        // Act
        appenderSpy.writeOut(null);
        // Assert – still no call to subAppend.
        verify(appenderSpy, never()).subAppend(any());
    }

    @Test
    void writeOut_PrudentTrue_UsesSuperPath_NeverCallsSubAppend() throws IOException {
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
