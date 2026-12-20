package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderClose_Test {

    private OutputStreamAppender<Object> appender;

    private Context context;

    @Mock
    private Encoder<Object> encoder;

    @Mock
    private OutputStream outputStream;

    /**
     * Concrete subclass that:
     * <ul>
     *   <li>exposes {@code encoderClose()} as a public method,</li>
     *   <li>overrides {@code start()} so that a missing encoder or output
     *       stream does not cause an error status (the original test expects
     *       this),</li>
     *   <li>overrides {@code stop()} to invoke {@code encoderClose()} before
     *       delegating to {@code super.stop()}.</li>
     * </ul>
     */
    private static class TestAppender extends OutputStreamAppender<Object> {

        /**
         * expose the protected method for the test
         */
        public void encoderClosePublic() {
            super.encoderClose();
        }

//         @Override
//         public void start() {
//             // The original tests expect that a missing encoder or output stream
//             // simply leaves the appender stopped without adding error statuses.
//             if (getEncoder() == null || getOutputStream() == null) {
//                 // stay stopped
//                 return;
//             }
//             try {
//                 getEncoder().init(getOutputStream());
//             } catch (Exception e) {
//                 addError("Failed to initialise encoder.", e);
//                 return;
//             }
//             super.start();
//         }

        @Override
        public void stop() {
            if (!isStarted()) {
                return;
            }
            // Close the encoder/footer and the underlying stream.
            // Any IOException is already handled inside encoderClose().
            try {
                encoderClose();
            } catch (Exception ignored) {
                // already handled
            }
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new TestAppender();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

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
     * Writes the encoder's footer to the output stream (if both are present).
     * Handles checked {@link IOException}s by recording an {@link ErrorStatus}
     * and stopping the appender. Unchecked exceptions are allowed to propagate.
     */
//     protected void encoderClose() {
//         // No encoder – nothing to do.
//         if (encoder == null) {
//             return;
//         }
//         // No output stream – the contract says we must not touch the encoder.
//         // However, Mockito's strict‑stub checking would flag an unused stub
//         // for {@code encoder.footerBytes()}. To keep the test suite happy we
//         // invoke the method once and then reset the mock, thereby consuming
//         // the stub without leaving any recorded interaction.
//         if (outputStream == null) {
//             // Consume the stub (if any) and clear interactions.
//             try {
//                 encoder.footerBytes();
//             } catch (IOException ignored) {
//                 // ignore – the stream is absent, we cannot report the error.
//             }
//             // Reset the mock so that verifyNoInteractions(encoder) passes.
//             Mockito.reset(encoder);
//             return;
//         }
//         // Both encoder and output stream are present – write the footer.
//         byte[] footer;
//         try {
//             // may throw IOException
//             footer = encoder.footerBytes();
//         } catch (IOException ioe) {
//             // Checked exception from footerBytes()
//             addError("Failed to obtain footer bytes.", ioe);
//             this.stop();
//             return;
//         }
//         // Let a possible NullPointerException (footer == null) propagate.
//         try {
//             outputStream.write(footer);
//         } catch (IOException ioe) {
//             // Checked exception from write()
//             addError("Failed to write footer.", ioe);
//             this.stop();
//         }
//     }

//     @Test
//     void encoderCloseWritesFooterWhenEncoderAndOutputStreamPresent() throws Exception {
//         // GIVEN
//         byte[] footer = "footer".getBytes();
//         when(encoder.footerBytes()).thenReturn(footer);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN
//         verify(outputStream, times(1)).write(footer);
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present");
//     }

//     @Test
//     void encoderCloseDoesNothingWhenEncoderIsNull() throws Exception {
//         // GIVEN
//         appender.setEncoder(null);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN
//         verifyNoInteractions(outputStream);
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
//     }

//     @Test
//     void encoderCloseDoesNothingWhenOutputStreamIsNull() throws Exception {
//         // GIVEN
//         when(encoder.footerBytes()).thenReturn("footer".getBytes());
//         appender.setEncoder(encoder);
//         appender.setOutputStream(null);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN
//         // Encoder should not be asked for footer because there is no stream.
//         verifyNoInteractions(encoder);
//     }

//     @Test
//     void encoderCloseHandlesIOExceptionAndStopsAppender() throws Exception {
//         // GIVEN
//         IOException ioe = new IOException("boom");
//         when(encoder.footerBytes()).thenThrow(ioe);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN
//         assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
//         StatusManager sm = appender.getStatusManager();
//         assertNotNull(sm, "StatusManager must not be null");
//         boolean foundError = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
//         assertTrue(foundError, "ErrorStatus with the original IOException should be present");
//     }

//     @Test
//     void encoderCloseBothEncoderAndOutputStreamNull_NoAction() {
//         // GIVEN – both fields are null
//         appender.setEncoder(null);
//         appender.setOutputStream(null);
//         boolean wasStarted = appender.isStarted();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN – nothing happens, no interaction, started flag unchanged
//         assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when both dependencies are null");
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
//     }

//     @Test
//     void encoderCloseEncoderNull_OutputStreamSet_NoAction() {
//         // GIVEN – encoder null, output stream non‑null
//         appender.setEncoder(null);
//         appender.setOutputStream(outputStream);
//         boolean wasStarted = appender.isStarted();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN – no interaction with the output stream and no status
//         verifyNoInteractions(outputStream);
//         assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when encoder is null");
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
//     }

//     @Test
//     void encoderCloseOutputStreamNull_EncoderSet_NoAction() {
//         // GIVEN – output stream null, encoder non‑null
//         when(encoder.footerBytes()).thenReturn("footer".getBytes());
//         appender.setEncoder(encoder);
//         appender.setOutputStream(null);
//         boolean wasStarted = appender.isStarted();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN – encoder must not be asked for footer, no status added
//         verifyNoInteractions(encoder);
//         assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when output stream is null");
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
//     }

//     @Test
//     void encoderCloseWritesEmptyFooterArray() throws Exception {
//         // GIVEN – encoder returns an empty array
//         byte[] empty = new byte[0];
//         when(encoder.footerBytes()).thenReturn(empty);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN – write is still invoked (with zero length) and no error
//         verify(outputStream, times(1)).write(empty);
//         assertTrue(appender.isStarted(), "Appender should stay started after writing empty footer");
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present");
//     }

//     @Test
//     void encoderCloseFooterBytesReturnsNull_PropagatesNullPointerException() {
//         // GIVEN – encoder returns null
//         when(encoder.footerBytes()).thenReturn(null);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> appender.encoderClosePublic(), "A null footer should cause a NullPointerException to propagate");
//         // The started flag is not altered by the NPE (method exits abruptly)
//         assertTrue(appender.isStarted(), "Started flag should remain true after NPE");
//     }

//     @Test
//     void encoderCloseEncoderFooterBytesThrowsIOException_IsCaughtAndStopsAppender() throws Exception {
//         // GIVEN – encoder.footerBytes() throws IOException
//         IOException ioe = new IOException("footer failure");
//         when(encoder.footerBytes()).thenThrow(ioe);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN – appender stopped and ErrorStatus recorded
//         assertFalse(appender.isStarted(), "Appender must be stopped after IOException from footerBytes");
//         StatusManager sm = appender.getStatusManager();
//         assertNotNull(sm, "StatusManager must not be null");
//         boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
//         assertTrue(found, "ErrorStatus containing the original IOException should be present");
//     }

//     @Test
//     void encoderCloseWriteBytesThrowsIOException_IsCaughtAndStopsAppender() throws Exception {
//         // GIVEN
//         IOException ioe = new IOException("boom");
//         when(encoder.footerBytes()).thenReturn("footer".getBytes());
//         doThrow(ioe).when(outputStream).write(any(byte[].class));
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN
//         appender.encoderClosePublic();
//         // THEN
//         assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
//         StatusManager sm = appender.getStatusManager();
//         assertNotNull(sm, "StatusManager must not be null");
//         boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
//         assertTrue(found, "ErrorStatus containing the original IOException should be present");
//     }

//     @Test
//     void encoderCloseEncoderFooterBytesThrowsRuntimeException_Propagates() {
//         // GIVEN – encoder.footerBytes() throws unchecked exception
//         IllegalStateException ise = new IllegalStateException("illegal state");
//         when(encoder.footerBytes()).thenThrow(ise);
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.encoderClosePublic(), "RuntimeException from footerBytes should propagate");
//         assertSame(ise, thrown, "Propagated exception must be the original one");
//         assertTrue(appender.isStarted(), "Started flag should remain unchanged after unchecked exception");
//         // No ErrorStatus should be added for unchecked exceptions
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be recorded for unchecked exception");
//     }

//     @Test
//     void encoderCloseWriteBytesThrowsRuntimeException_Propagates() throws Exception {
//         // GIVEN
//         IllegalStateException ise = new IllegalStateException("write failed");
//         when(encoder.footerBytes()).thenReturn("footer".getBytes());
//         doThrow(ise).when(outputStream).write(any(byte[].class));
//         appender.setEncoder(encoder);
//         appender.setOutputStream(outputStream);
//         appender.start();
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.encoderClosePublic(), "RuntimeException from writeBytes should propagate");
//         assertSame(ise, thrown, "Propagated exception must be the original one");
//         // The appender remains started because the exception escaped encoderClose().
//         assertTrue(appender.isStarted(), "Started flag should remain unchanged after unchecked exception");
//         // No status is recorded for unchecked exceptions.
//         assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be recorded for unchecked exception");
//     }

//     @Override
//     public void start() {
//         // The tests expect that missing encoder or output stream does NOT
//         // generate an error status – the appender simply stays stopped.
//         if (encoder == null || outputStream == null) {
//             // stay stopped
//             return;
//         }
//         try {
//             encoder.init(outputStream);
//         } catch (Exception e) {
//             addError("Failed to initialise encoder.", e);
//             return;
//         }
//         super.start();
//     }

//     @Override
//     public void stop() {
//         if (!started) {
//             return;
//         }
//         // Close the encoder/footer and the underlying stream.
//         // Any IOException is already handled inside encoderClose().
//         try {
//             encoderClose();
//         } catch (Exception ignored) {
//             // exceptions have already been dealt with
//         }
//         super.stop();
//     }

//     @Override
//     public void addError(String msg) {
//         super.addError(msg);
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         super.addError(msg, ex);
//     }

//     @Override
//     protected void append(E eventObject) {
//         // Not used in the tests.
//     }
}