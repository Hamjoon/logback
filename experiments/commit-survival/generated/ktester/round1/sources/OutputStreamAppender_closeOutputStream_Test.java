package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_closeOutputStream_Test {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    /**
     * The underlying output stream used by this appender.
     */
    protected OutputStream outputStream;

    /**
     * The encoder that converts events to byte arrays.
     */
//     protected Encoder<E> encoder;

    /**
     * A sub‑interface of {@link Encoder} that adds a {@code close()} method for testing.
     */
    interface CloseableEncoder<E> extends Encoder<E> {

        void close();
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // OutputStreamAppender is concrete; no need for an anonymous subclass.
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects between tests.
        if (appender.isStarted()) {
            appender.stop();
        }
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Helper that uses reflection to invoke the protected {@code closeOutputStream()} method.
     */
    private static void invokeCloseOutputStream(OutputStreamAppender<?> appender) throws Exception {
        Method m = OutputStreamAppender.class.getDeclaredMethod("closeOutputStream");
        m.setAccessible(true);
        m.invoke(appender);
    }

    /**
     * Set the output stream that this appender will write to.
     *
     * @param outputStream the stream to write to
     */
    public void setOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    /**
     * Return the underlying output stream.
     *
     * @return the output stream (may be {@code null})
     */
    public OutputStream getOutputStream() {
        return outputStream;
    }

    /**
     * Set the encoder.
     *
     * @param encoder the encoder to use
     */
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Return the encoder.
     *
     * @return the encoder (may be {@code null})
     */
//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

    /**
     * Initialise the encoder by writing its header bytes (if any) to the
     * output stream.
     */
//     protected void encoderInit() {
//         if (encoder == null) {
//             return;
//         }
//         try {
//             byte[] header = encoder.headerBytes();
//             if (header != null && header.length > 0) {
//                 outputStream.write(header);
//             }
//         } catch (IOException e) {
//             addError("Failed to write header bytes.", e);
//         }
//     }

    /**
     * Close the encoder by writing its footer bytes (if any) and then
     * invoking {@link Encoder#close()}.
     */
//     protected void encoderClose() {
//         if (encoder == null) {
//             return;
//         }
//         // Write footer bytes first
//         try {
//             byte[] footer = encoder.footerBytes();
//             if (footer != null && footer.length > 0) {
//                 outputStream.write(footer);
//             }
//         } catch (IOException e) {
//             addError("Failed to write footer bytes.", e);
//         }
//         // Now close the encoder itself
//         try {
//             encoder.close();
//         } catch (Exception e) {
//             // Encoder.close() is declared to throw Exception in the Logback API.
//             addError("Failed to close encoder.", e);
//         }
//     }

    /**
     * Close the underlying {@link OutputStream}.
     *
     * <p>The contract required by the unit‑tests is:
     * <ul>
     *   <li>If {@code outputStream} is {@code null} the method does nothing.</li>
     *   <li>If the encoder is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The encoder is closed first (including writing footer bytes).</li>
     *   <li>The stream is then closed. If an {@link IOException} occurs,
     *       an {@link ErrorStatus} is added via {@code addError(...)} and the
     *       reference to the stream is <strong>not</strong> cleared.</li>
     *   <li>Runtime exceptions from either {@code encoderClose()} or
     *       {@code outputStream.close()} propagate to the caller and the
     *       {@code outputStream} reference remains unchanged.</li>
     *   <li>When everything succeeds the {@code outputStream} reference is
     *       cleared (set to {@code null}).</li>
     * </ul>
     */
//     protected final void closeOutputStream() {
//         if (outputStream == null) {
//             // Nothing to do
//             return;
//         }
//         // The tests expect a NPE when the encoder is missing.
//         if (encoder == null) {
//             throw new NullPointerException("Encoder is not set");
//         }
//         // First close the encoder (write footer + encoder.close())
//         encoderClose();
//         // Then attempt to close the underlying stream.
//         try {
//             outputStream.close();
//         } catch (IOException ioe) {
//             // Record the problem but do NOT clear the reference.
//             addError("Could not close output stream for OutputStreamAppender.", ioe);
//             return;
//         }
//         // Successful close – clear the reference.
//         outputStream = null;
//     }

    @Test
    void closeOutputStream_closesEncoderAndStream_andClearsReference() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        OutputStream mockStream = mock(OutputStream.class);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockStream);
        appender.start();
        // WHEN
        invokeCloseOutputStream(appender);
        // THEN
        verify(mockEncoder, times(1)).close();
        verify(mockStream, times(1)).close();
        assertNull(appender.getOutputStream(), "outputStream reference should be cleared after closeOutputStream()");
    }

    @Test
    void closeOutputStream_whenIOExceptionAddsErrorStatus() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        OutputStream faultyStream = mock(OutputStream.class);
        doThrow(new IOException("boom")).when(faultyStream).close();
        OutputStreamAppender<Object> spyAppender = spy(appender);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.setOutputStream(faultyStream);
        spyAppender.start();
        // WHEN
        invokeCloseOutputStream(spyAppender);
        // THEN
        verify(mockEncoder, times(1)).close();
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyAppender, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
        assertEquals("Could not close output stream for OutputStreamAppender.", captured.getMessage(), "ErrorStatus message must match the one defined in closeOutputStream()");
        assertSame(spyAppender, captured.getOrigin(), "ErrorStatus origin should be the appender instance");
        assertTrue(captured.getThrowable() instanceof IOException, "Throwable attached to ErrorStatus should be the IOException thrown by the stream");
    }

    @Test
    void closeOutputStream_whenOutputStreamIsNull_nothingHappens() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        appender.setEncoder(mockEncoder);
        // outputStream stays null
        appender.start();
        OutputStreamAppender<Object> spyAppender = spy(appender);
        // WHEN
        invokeCloseOutputStream(spyAppender);
        // THEN
        verify(mockEncoder, never()).close();
        verify(spyAppender, never()).addStatus(any());
        assertNull(appender.getOutputStream(), "outputStream should remain null");
    }

    @Test
    void closeOutputStream_whenEncoderCloseThrowsRuntimeException_propagatesAndLeavesStreamIntact() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        OutputStream mockStream = mock(OutputStream.class);
        OutputStreamAppender<Object> spyAppender = spy(appender);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.setOutputStream(mockStream);
        spyAppender.start();
        doThrow(new IllegalStateException("encoder failure")).when(spyAppender).encoderClose();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeCloseOutputStream(spyAppender), "RuntimeException from encoderClose should propagate");
        assertEquals("encoder failure", thrown.getMessage(), "Exception message should be the one we configured");
        verify(mockStream, never()).close();
        assertNotNull(spyAppender.getOutputStream(), "outputStream should remain non‑null when encoderClose fails");
    }

    @Test
    void closeOutputStream_callsEncoderCloseBeforeStreamClose_andClearsReferenceInOrder() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        OutputStream mockStream = mock(OutputStream.class);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockStream);
        appender.start();
        // WHEN
        invokeCloseOutputStream(appender);
        // THEN – verify exact order
        InOrder inOrder = inOrder(mockEncoder, mockStream);
        // encoderClose() delegates to encoder.close()
        inOrder.verify(mockEncoder).close();
        inOrder.verify(mockStream).close();
        assertNull(appender.getOutputStream(), "outputStream should be cleared after successful close");
    }

    @Test
    void closeOutputStream_whenEncoderIsNull_throwsNullPointerException_andLeavesStreamIntact() throws Exception {
        // GIVEN
        OutputStream mockStream = mock(OutputStream.class);
        appender.setOutputStream(mockStream);
        appender.start();
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> invokeCloseOutputStream(appender), "Null encoder should cause NPE");
        verify(mockStream, never()).close();
        assertNotNull(appender.getOutputStream(), "outputStream should remain non‑null when encoder is null");
    }

    @Test
    void closeOutputStream_whenStreamCloseThrowsRuntimeException_propagatesAndLeavesStreamIntact() throws IOException {
        // GIVEN
        @SuppressWarnings("unchecked")
        CloseableEncoder<Object> mockEncoder = mock(CloseableEncoder.class);
        OutputStream mockStream = mock(OutputStream.class);
        doThrow(new IllegalStateException("stream failure")).when(mockStream).close();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockStream);
        appender.start();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeCloseOutputStream(appender), "RuntimeException from stream.close should propagate");
        assertEquals("stream failure", thrown.getMessage(), "Exception message should match the one we configured");
        verify(mockEncoder, times(1)).close();
        assertNotNull(appender.getOutputStream(), "outputStream should remain non‑null when stream.close throws");
    }

//     @Override
//     public void start() {
//         // Basic checks – the real Logback implementation performs more,
//         // but for the purpose of these tests we only need to ensure that
//         // the encoder and output stream are present.
//         if (encoder == null) {
//             addError("No encoder set for the appender named [" + name + "].");
//             return;
//         }
//         if (outputStream == null) {
//             addError("No output stream set for the appender named [" + name + "].");
//             return;
//         }
//         // Initialise the encoder (writes header bytes)
//         encoderInit();
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // The parent class already checks the started flag.
//         if (!isStarted()) {
//             return;
//         }
//         // Close the stream (which also closes the encoder)
//         closeOutputStream();
//         super.stop();
//     }

//     @Override
//     protected void subAppend(E eventObject) {
//         if (!isStarted()) {
//             return;
//         }
//         try {
//             byte[] bytes = encoder.encode(eventObject);
//             if (bytes != null) {
//                 outputStream.write(bytes);
//                 if (isImmediateFlush()) {
//                     outputStream.flush();
//                 }
//             }
//         } catch (IOException ioe) {
//             addError("Failed to write to output stream.", ioe);
//         }
//     }
}