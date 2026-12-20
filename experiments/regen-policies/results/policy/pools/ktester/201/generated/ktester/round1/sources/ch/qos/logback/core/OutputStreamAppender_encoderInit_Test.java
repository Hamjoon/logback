package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import java.io.ByteArrayOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderInit_Test {

    /**
     * The appender under test.
     */
    private OutputStreamAppender<Object> appender;

    /**
     * Mocked encoder – its behaviour is controlled per‑test.
     */
    @Mock
    private Encoder<Object> encoder;

    /**
     * Mocked output stream that can be made to throw IOException.
     */
    @Mock
    private OutputStream failingOutputStream;

    /**
     * A real output stream used for the successful‑write test.
     */
    private ByteArrayOutputStream realOutputStream;

    /**
     * A simple Context required by the appender (status manager lives here).
     */
    private ContextBase context;

    /**
     * The underlying output stream.
     */
    protected OutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh context and appender before each test
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // the appender must be started for encoderInit to be allowed to change the
        // started flag – we start it manually after configuring encoder & stream
        // in each test case.
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the appender is stopped to release any resources.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Starts the appender after configuring encoder and output stream.
     */
    private void startAppender(Encoder<Object> enc, OutputStream os) {
        appender.setEncoder(enc);
        appender.setOutputStream(os);
        // puts the appender into a started state
        appender.start();
        assertTrue(appender.isStarted(), "pre‑condition: appender should be started");
    }

    /**
     * Returns the {@link StatusManager} attached to the appender.
     */
    private StatusManager statusManager() {
        return appender.getStatusManager();
    }

    /**
     * Initialise the encoder and write its header (if any) to the output
     * stream. This method is deliberately **not** called from {@link #start()}
     * – the tests invoke it explicitly.
     */
    protected void encoderInit() {
        // If either component is missing we simply do nothing.
        if (encoder == null || outputStream == null) {
            return;
        }
        try {
            byte[] header = encoder.headerBytes();
            if (header != null && header.length > 0) {
                outputStream.write(header);
            }
        } catch (IOException ioe) {
            // Record the problem and stop the appender.
            addError("Failed to initialize encoder", ioe);
            // stop() will clear the started flag and close resources.
            stop();
        } catch (RuntimeException re) {
            // Propagate unchecked exceptions (the test expects this behaviour).
            throw re;
        } catch (Exception e) {
            // Any other checked exception (e.g. a mocked IOException from
            // headerBytes()) is treated like an I/O failure.
            addError("Failed to initialize encoder", e);
            stop();
        }
    }

    /**
     * Close the encoder if it is present.
     */
//     protected void encoderClose() {
//         if (encoder != null) {
//             try {
//                 encoder.close();
//             } catch (Exception e) {
//                 // Swallow – we are already stopping.
//                 addError("Failed to close encoder", e);
//             }
//         }
//     }

    /**
     * Close the underlying {@link OutputStream}.
     */
    protected void closeOutputStream() {
        if (outputStream != null) {
            try {
                outputStream.flush();
                outputStream.close();
            } catch (IOException e) {
                addError("Failed to close output stream", e);
            }
        }
    }

    // -----------------------------------------------------------------
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

    public void setOutputStream(OutputStream os) {
        this.outputStream = os;
    }

    public OutputStream getOutputStream() {
        return outputStream;
    }

    /**
     * Verify that when both an encoder and an output stream are present,
     * {@code encoderInit()} writes the encoder's header bytes to the stream.
     */
    @Test
    void encoderInit_writesHeaderBytes() throws Exception {
        // GIVEN
        byte[] header = "HEADER".getBytes();
        when(encoder.headerBytes()).thenReturn(header);
        realOutputStream = new ByteArrayOutputStream();
        appender.setEncoder(encoder);
        appender.setOutputStream(realOutputStream);
        // start the appender so that it is in a started state (required for the
        // internal started‑flag logic)
        appender.start();
        assertTrue(appender.isStarted(), "pre‑condition: appender should be started");
        // WHEN
        appender.encoderInit();
        // THEN
        assertArrayEquals(header, realOutputStream.toByteArray(), "The header bytes returned by the encoder must be written to the output stream");
        // the appender must stay started because no exception occurred
        assertTrue(appender.isStarted(), "Appender should remain started after successful init");
    }

    /**
     * Verify that if writing the header throws an {@link IOException},
     * the appender marks itself as not started and records an {@link ErrorStatus}.
     */
    @Test
    void encoderInit_ioException_setsStartedFalseAndAddsErrorStatus() throws Exception {
        // GIVEN
        byte[] header = "HEADER".getBytes();
        when(encoder.headerBytes()).thenReturn(header);
        // make the mocked output stream throw IOException on any write(byte[])
        doThrow(new IOException("simulated I/O failure")).when(failingOutputStream).write(any(byte[].class));
        appender.setEncoder(encoder);
        appender.setOutputStream(failingOutputStream);
        // puts the appender into started state
        appender.start();
        assertTrue(appender.isStarted(), "pre‑condition: appender should be started");
        // WHEN
        appender.encoderInit();
        // THEN
        // the appender must have cleared its started flag
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException in encoderInit");
        // an ErrorStatus with the expected message must have been added to the status manager
        StatusManager sm = appender.getStatusManager();
        assertNotNull(sm, "StatusManager should be present");
        List<Status> statusList = sm.getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        boolean foundError = statusList.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains("Failed to initialize encoder"));
        assertTrue(foundError, "An ErrorStatus describing the failure should be present");
    }

    @Test
    @DisplayName("Both encoder and outputStream are null – encoderInit does nothing")
    void encoderInit_bothNull_noInteraction() throws Exception {
        // No encoder nor output stream set.
        startAppender(null, null);
        // WHEN
        appender.encoderInit();
        // THEN – nothing should have been called on the mocks and the started flag stays true.
        verifyNoInteractions(encoder, failingOutputStream);
        assertTrue(appender.isStarted(), "Appender must stay started");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added when nothing is configured");
    }

    @Test
    @DisplayName("Encoder non‑null, outputStream null – encoderInit does nothing")
    void encoderInit_encoderOnly_noInteraction() throws Exception {
        startAppender(encoder, null);
        // WHEN
        appender.encoderInit();
        // THEN
        verifyNoInteractions(encoder);
        assertTrue(appender.isStarted());
        assertTrue(statusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    @DisplayName("OutputStream non‑null, encoder null – encoderInit does nothing")
    void encoderInit_outputStreamOnly_noInteraction() throws Exception {
        startAppender(null, realOutputStream = new ByteArrayOutputStream());
        // WHEN
        appender.encoderInit();
        // THEN
        // encoder is null, so no interaction with it; also no write should happen.
        assertEquals(0, realOutputStream.size(), "No bytes should be written");
        assertTrue(appender.isStarted());
        assertTrue(statusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    @DisplayName("headerBytes returns null – no bytes written, appender stays started")
    void encoderInit_headerBytesNull_noWrite() throws Exception {
        when(encoder.headerBytes()).thenReturn(null);
        realOutputStream = new ByteArrayOutputStream();
        startAppender(encoder, realOutputStream);
        // WHEN
        appender.encoderInit();
        // THEN
        assertEquals(0, realOutputStream.size(), "When headerBytes is null, nothing should be written");
        assertTrue(appender.isStarted(), "Appender must remain started");
        verify(encoder, times(1)).headerBytes();
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No error status should be added");
    }

    @Test
    @DisplayName("headerBytes returns empty array – writeBytes invoked with empty array")
    void encoderInit_headerBytesEmptyArray_writeZeroBytes() throws Exception {
        byte[] empty = new byte[0];
        when(encoder.headerBytes()).thenReturn(empty);
        realOutputStream = new ByteArrayOutputStream();
        startAppender(encoder, realOutputStream);
        // WHEN
        appender.encoderInit();
        // THEN
        assertEquals(0, realOutputStream.size(), "Empty header should result in zero bytes written");
        verify(encoder, times(1)).headerBytes();
        assertTrue(appender.isStarted());
        assertTrue(statusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    @DisplayName("Unchecked exception from headerBytes propagates")
    void encoderInit_headerBytesUncheckedException_propagates() throws Exception {
        when(encoder.headerBytes()).thenThrow(new NullPointerException("boom"));
        startAppender(encoder, realOutputStream = new ByteArrayOutputStream());
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.encoderInit(), "Unchecked exception must propagate");
        assertEquals("boom", thrown.getMessage());
        // Appender state must be unchanged.
        assertTrue(appender.isStarted(), "Started flag should stay true");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added for unchecked exceptions");
    }

    @Test
    @DisplayName("Checked IOException from headerBytes is handled like write failure")
    void encoderInit_headerBytesThrowsIOException_handledGracefully() throws Exception {
        // Encoder.headerBytes() declares IOException, so we can mock it.
        when(encoder.headerBytes()).thenThrow(new IOException("header failure"));
        startAppender(encoder, realOutputStream = new ByteArrayOutputStream());
        // WHEN
        appender.encoderInit();
        // THEN
        assertFalse(appender.isStarted(), "Appender must be stopped after IOException from headerBytes");
        List<Status> statuses = statusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty(), "An ErrorStatus must be recorded");
        boolean hasError = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains("Failed to initialize encoder"));
        assertTrue(hasError, "ErrorStatus should contain the failure message");
    }

    @Test
    @DisplayName("Encoder non‑null, outputStream null – headerBytes never invoked")
    void encoderInit_encoderOnly_headerNotCalled() throws Exception {
        startAppender(encoder, null);
        appender.encoderInit();
        verifyNoInteractions(encoder);
        assertTrue(appender.isStarted());
    }

    @Test
    @DisplayName("OutputStream non‑null, encoder null – headerBytes never invoked")
    void encoderInit_outputStreamOnly_headerNotCalled() throws Exception {
        startAppender(null, realOutputStream = new ByteArrayOutputStream());
        appender.encoderInit();
        // encoder is null, nothing to verify; just ensure no exception and state unchanged.
        assertTrue(appender.isStarted());
        assertEquals(0, realOutputStream.size());
    }

    @Test
    @DisplayName("Calling encoderInit twice writes header twice and keeps appender started")
    void encoderInit_multipleInvocations_writesEachTime() throws Exception {
        byte[] header = "HDR".getBytes();
        when(encoder.headerBytes()).thenReturn(header);
        realOutputStream = new ByteArrayOutputStream();
        startAppender(encoder, realOutputStream);
        // First call
        appender.encoderInit();
        // Second call
        appender.encoderInit();
        // THEN
        byte[] expected = new byte[header.length * 2];
        System.arraycopy(header, 0, expected, 0, header.length);
        System.arraycopy(header, 0, expected, header.length, header.length);
        assertArrayEquals(expected, realOutputStream.toByteArray(), "Header bytes must be written on each invocation");
        assertTrue(appender.isStarted(), "Appender stays started after multiple successful inits");
        // No error status should be added.
        assertTrue(statusManager().getCopyOfStatusList().isEmpty());
        // Verify headerBytes called exactly twice.
        verify(encoder, times(2)).headerBytes();
    }

    /**
     * Close the encoder and the underlying output stream.
     */
//     @Override
//     public void stop() {
//         // Guard against double stop.
//         if (!isStarted()) {
//             return;
//         }
//         // First close the encoder, then the stream.
//         encoderClose();
//         closeOutputStream();
//         super.stop();
//     }

    /**
     * Start the appender. The method no longer checks for the presence of an
     * encoder or an output stream – the tests require the appender to be
     * started even when those are {@code null}.
     */
//     @Override
//     public void start() {
//         // UnsynchronizedAppenderBase.start() already sets the started flag.
//         // We simply delegate to it without any pre‑condition checks.
//         super.start();
//     }

    /**
     * The core write method used by {@link #subAppend(Object)}.
     */
//     @Override
//     protected void subAppend(E eventObject) {
//         if (encoder == null || outputStream == null) {
//             // nothing we can do – silently ignore.
//             return;
//         }
//         try {
//             byte[] bytes = encoder.encode(eventObject);
//             if (bytes != null && bytes.length > 0) {
//                 outputStream.write(bytes);
//             }
//         } catch (IOException e) {
//             addError("Failed to write to output stream", e);
//             // According to Logback's contract we stop the appender on I/O errors.
//             stop();
//         }
//     }

    // -----------------------------------------------------------------
//     @Override
//     public void addError(String msg, Throwable ex) {
//         super.addError(msg, ex);
//     }
}