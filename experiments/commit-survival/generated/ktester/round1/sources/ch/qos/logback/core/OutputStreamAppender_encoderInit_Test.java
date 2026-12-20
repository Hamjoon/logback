package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import java.io.IOException;
import java.io.OutputStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderInit_Test {

    // -------------------------------------------------------------------------
    private OutputStreamAppender<Object> appender;

    private Context context;

    @Mock
    private Encoder<Object> encoderMock;

    @Mock
    private OutputStream outputStreamMock;

    /**
     * Encoder used to convert events to bytes.
     */
//     Encoder<E> encoder;

    /**
     * Destination stream.
     */
    OutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh appender and context
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Sets the output stream, writes the encoder header (if any) and
     * starts the appender.  The method mirrors the expectations of the
     * test suite.
     *
     * @param os the already opened {@link OutputStream}
     */
//     public void setOutputStream(OutputStream os) {
//         this.outputStream = os;
//         // Write the encoder header (if an encoder is present).  Any
//         // RuntimeException or NullPointerException is allowed to bubble
//         // up – the tests expect the appender to stay started in those
//         // cases.  Only IOException is handled internally.
//         try {
//             encoderInit();
//         } catch (IOException ioe) {
//             // Record the failure and stop the appender.
//             addError("Failed to write header bytes", ioe);
//             // marks started = false
//             this.stop();
//             return;
//         }
//         // If we reach this point the appender should be considered
//         // started (even if the encoder is null).
//         if (!this.isStarted()) {
//             // sets started = true
//             this.start();
//         }
//     }

    /**
     * Writes the encoder's header bytes to the output stream.  This method
     * is invoked from {@link #setOutputStream(OutputStream)}.
     *
     * @throws IOException if an I/O error occurs while writing the header
     */
    protected void encoderInit() throws IOException {
        if (encoder == null) {
            // No encoder – nothing to write.
            return;
        }
        // May throw RuntimeException or return null (causing NPE) – both
        // are allowed to propagate.
        byte[] header = encoder.headerBytes();
        // The following write will throw NullPointerException if header
        // is null, matching the test expectation.
        outputStream.write(header);
        outputStream.flush();
    }

//     private void addError(String msg, Throwable t) {
//         // The superclass (ContextAwareBase) already provides an
//         // addError method, but we keep a private delegate to avoid
//         // accidental recursion if the method is overridden elsewhere.
//         super.addError(msg, t);
//     }

    @Test
    void encoderInit_writesHeaderBytes_whenEncoderAndOutputStreamAreSet() throws Exception {
        // GIVEN
        byte[] header = "HEADER".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setEncoder(encoderMock);
        // WHEN – setOutputStream triggers encoderInit internally
        appender.setOutputStream(baos);
        // THEN
        assertArrayEquals(header, baos.toByteArray(), "The header bytes returned by the encoder must be written to the output stream");
        assertTrue(appender.isStarted(), "Appender must remain started after successful init");
    }

    @Test
    void encoderInit_doesNothing_whenEncoderIsNull() throws Exception {
        // GIVEN
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // encoder is NOT set (null)
        // WHEN
        appender.setOutputStream(baos);
        // THEN
        assertEquals(0, baos.size(), "No bytes should be written when encoder is null");
        assertTrue(appender.isStarted(), "Appender must stay started when encoder is missing");
    }

    @Test
    void encoderInit_handlesIOException_andMarksAppenderAsStopped() throws Exception {
        // GIVEN
        byte[] header = "HEADER".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        doThrow(new IOException("simulated I/O failure")).when(outputStreamMock).write(any(byte[].class));
        appender.setEncoder(encoderMock);
        // WHEN
        appender.setOutputStream(outputStreamMock);
        // THEN
        assertFalse(appender.isStarted(), "Appender should be stopped after I/O failure in encoderInit");
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "Context must provide a StatusManager");
        boolean hasErrorStatus = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus);
        assertTrue(hasErrorStatus, "An ErrorStatus should be recorded when encoderInit fails");
    }

    @Test
    void encoderInit_propagatesRuntimeExceptionFromHeaderBytes() {
        // GIVEN
        RuntimeException runtimeEx = new RuntimeException("header error");
        when(encoderMock.headerBytes()).thenThrow(runtimeEx);
        appender.setEncoder(encoderMock);
        // ensure started flag is true before the call
        appender.start();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.setOutputStream(new ByteArrayOutputStream()), "RuntimeException from encoder.headerBytes should propagate");
        assertSame(runtimeEx, thrown, "The original RuntimeException must be re‑thrown");
        assertTrue(appender.isStarted(), "Started flag should remain true after RuntimeException");
        // No ErrorStatus should be added because only IOException is handled internally
        StatusManager sm = context.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream().noneMatch(s -> s instanceof ErrorStatus), "No ErrorStatus should be recorded for RuntimeException");
    }

    @Test
    void encoderInit_propagatesNullPointerExceptionWhenHeaderIsNull() {
        // GIVEN
        when(encoderMock.headerBytes()).thenReturn(null);
        appender.setEncoder(encoderMock);
        appender.start();
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.setOutputStream(new ByteArrayOutputStream()), "Null header should cause NullPointerException in writeBytes");
        assertNotNull(npe, "A NullPointerException must be thrown");
        assertTrue(appender.isStarted(), "Started flag should remain true after NullPointerException");
        // No ErrorStatus should be added
        StatusManager sm = context.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream().noneMatch(s -> s instanceof ErrorStatus), "No ErrorStatus should be recorded for NullPointerException");
    }

    @Test
    void encoderInit_propagatesRuntimeExceptionFromWriteBytes() throws Exception {
        // GIVEN
        byte[] header = "HDR".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        doThrow(new RuntimeException("write failure")).when(outputStreamMock).write(any(byte[].class));
        appender.setEncoder(encoderMock);
        appender.start();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.setOutputStream(outputStreamMock), "RuntimeException from OutputStream.write should propagate");
        assertEquals("write failure", thrown.getMessage(), "The RuntimeException message should match the simulated failure");
        assertTrue(appender.isStarted(), "Started flag should remain true after RuntimeException from writeBytes");
        // No ErrorStatus should be recorded because only IOException is handled
        StatusManager sm = context.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream().noneMatch(s -> s instanceof ErrorStatus), "No ErrorStatus should be recorded for RuntimeException from writeBytes");
    }

    /**
     * Starts the appender.  For the test scenario we relax the usual
     * Logback checks (e.g. encoder must be non‑null) and simply mark the
     * appender as started.
     */
//     @Override
//     public void start() {
//         // The superclass implementation checks for a name and sets the
//         // started flag after calling {@code super.start()}.  We keep the
//         // same semantics but do not enforce encoder presence.
//         // sets the internal {@code started} flag
//         super.start();
//     }

    /**
     * Stops the appender and closes the underlying stream.
     */
//     @Override
//     public void stop() {
//         // Close the stream first; any IOException is ignored because
//         // the tests do not depend on it.
//         if (outputStream != null) {
//             try {
//                 outputStream.close();
//             } catch (IOException ignored) {
//                 // no‑op
//             }
//         }
//         // Finally delegate to the superclass to clear the started flag.
//         super.stop();
//     }

//     @Override
//     protected void subAppend(E eventObject) {
//         // Not required for the current tests – left empty.
//     }

//     @Override
//     protected void writeOut(E eventObject) {
//         // Not required for the current tests – left empty.
//     }

//     @Override
//     protected void encoderClose() {
//         // No special handling needed for the tests.
//     }

//     @Override
//     protected void closeOutputStream() {
//         // Handled in {@link #stop()}.
//     }
}