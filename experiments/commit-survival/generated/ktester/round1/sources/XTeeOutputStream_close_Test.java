package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_close_Test {

    @Mock
    private PrintStream mockPrintStream;

    private XTeeOutputStream xteeOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked PrintStream
        xteeOutputStream = new XTeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockPrintStream);
    }

    @Test
    void close_ShouldMarkAsClosed_AndCloseUnderlyingPrintStream() throws IOException {
        // When
        xteeOutputStream.close();
        // Then
        assertTrue(xteeOutputStream.isClosed(), "The XTeeOutputStream should report it is closed");
        verify(mockPrintStream, times(1)).close();
    }

    /**
     * Idempotent close – second invocation should not cause additional close on the underlying stream **
     */
    @Test
    void close_IdempotentSecondCall_ShouldRemainClosedAndNotInvokeUnderlyingCloseAgain() throws IOException {
        // First close – normal path
        xteeOutputStream.close();
        // Second close – should be safe and not call underlying close again
        xteeOutputStream.close();
        // Verify flag is true and underlying close was called at most once
        assertTrue(xteeOutputStream.isClosed(), "Closed flag must stay true after repeated close calls");
        verify(mockPrintStream, atMost(1)).close();
    }

    /**
     * Exception propagation – checked IOException from underlying stream **
     */
    @Test
    void close_WhenUnderlyingThrowsIOException_ShouldPropagateAndSetClosedFlag() throws IOException {
        // Arrange: make the underlying PrintStream throw IOException on close()
        doThrow(new IOException("underlying IO error")).when(mockPrintStream).close();
        // Act & Assert
        IOException thrown = assertThrows(IOException.class, () -> xteeOutputStream.close(), "Expected IOException to be propagated");
        assertEquals("underlying IO error", thrown.getMessage());
        // Even though an exception occurred, the closed flag must be true
        assertTrue(xteeOutputStream.isClosed(), "Closed flag should be true even when close() throws");
    }

    /**
     * Exception propagation – unchecked RuntimeException from underlying stream **
     */
    @Test
    void close_WhenUnderlyingThrowsRuntimeException_ShouldPropagateAndSetClosedFlag() {
        // Arrange: make the underlying PrintStream throw IllegalStateException on close()
        doThrow(new IllegalStateException("illegal state")).when(mockPrintStream).close();
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            try {
                xteeOutputStream.close();
            } catch (IOException e) {
                // This block will not be reached because the mock throws RuntimeException
                fail("Unexpected IOException");
            }
        }, "Expected IllegalStateException to be propagated");
        assertEquals("illegal state", thrown.getMessage());
        // Closed flag must still be true
        assertTrue(xteeOutputStream.isClosed(), "Closed flag should be true even when a RuntimeException is thrown");
    }

    /**
     * Null underlying stream – expect NullPointerException from super.close() **
     */
    @Test
    void close_WithNullUnderlyingStream_ShouldThrowNPEAndSetClosedFlag() {
        // Create an instance with a null PrintStream
        XTeeOutputStream nullStreamInstance = new XTeeOutputStream(null);
        // Act & Assert
        NullPointerException thrown = assertThrows(NullPointerException.class, nullStreamInstance::close, "Expected NullPointerException when underlying stream is null");
        // The closed flag should be set before the NPE propagates
        assertTrue(nullStreamInstance.isClosed(), "Closed flag must be true even if underlying stream is null");
    }

    /**
     * isClosed() behaviour before and after close **
     */
    @Test
    void isClosed_BeforeAndAfterClose_ShouldReflectState() throws IOException {
        // Initially the stream is not closed
        assertFalse(xteeOutputStream.isClosed(), "Initially the stream should report not closed");
        // After close it must report true
        xteeOutputStream.close();
        assertTrue(xteeOutputStream.isClosed(), "After close the stream should report closed");
    }

    /**
     * Write after close – underlying stream should reject the write **
     */
    @Test
    void write_AfterClose_ShouldThrowIOException() throws IOException {
        // Arrange: after close, make the underlying PrintStream throw IOException on write
        doThrow(new IOException("stream closed")).when(mockPrintStream).write(anyInt());
        // Close the XTeeOutputStream first
        xteeOutputStream.close();
        // Act & Assert: any write attempt must result in IOException
        IOException thrown = assertThrows(IOException.class, () -> xteeOutputStream.write(0), "Expected IOException when writing to a closed stream");
        assertEquals("stream closed", thrown.getMessage());
        // Verify closed flag remains true
        assertTrue(xteeOutputStream.isClosed(), "Closed flag must stay true after a failed write");
    }

    /**
     * Repeated close where underlying throws only on second invocation **
     */
    @Test
    void close_SecondInvocationThrowsIOException_ShouldPropagateAndKeepClosedFlagTrue() throws IOException {
        // Arrange: first close does nothing, second close throws IOException
        doNothing().doThrow(new IOException("second close failure")).when(mockPrintStream).close();
        // First close – succeeds
        xteeOutputStream.close();
        assertTrue(xteeOutputStream.isClosed(), "Closed flag should be true after first successful close");
        // Second close – expect IOException
        IOException thrown = assertThrows(IOException.class, () -> xteeOutputStream.close(), "Expected IOException on second close call");
        assertEquals("second close failure", thrown.getMessage());
        // Closed flag must still be true
        assertTrue(xteeOutputStream.isClosed(), "Closed flag must remain true after exception on second close");
    }
}
