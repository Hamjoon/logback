package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderClose_Test {

    private OutputStreamAppender<Object> appender;

    private Context context;

    @Mock
    private Encoder<Object> encoder;

    @Mock
    private OutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // encoder and outputStream are injected in each test as needed.
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void encoderCloseWritesFooterWhenEncoderAndOutputStreamPresent() throws Exception {
        // GIVEN
        byte[] footer = "footer".getBytes();
        when(encoder.footerBytes()).thenReturn(footer);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        verify(outputStream, times(1)).write(footer);
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present");
    }

    @Test
    void encoderCloseDoesNothingWhenEncoderIsNull() throws Exception {
        // GIVEN
        appender.setEncoder(null);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        verifyNoInteractions(outputStream);
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
    }

    @Test
    void encoderCloseDoesNothingWhenOutputStreamIsNull() throws Exception {
        // GIVEN
        when(encoder.footerBytes()).thenReturn("footer".getBytes());
        appender.setEncoder(encoder);
        appender.setOutputStream(null);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        // Encoder should not be asked for footer because there is no stream.
        verifyNoInteractions(encoder);
    }

    @Test
    void encoderCloseHandlesIOExceptionAndStopsAppender() throws Exception {
        // GIVEN
        IOException ioe = new IOException("boom");
        when(encoder.footerBytes()).thenThrow(ioe);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        // The appender must be stopped.
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        // An ErrorStatus containing the exception must be recorded.
        StatusManager sm = appender.getStatusManager();
        assertNotNull(sm, "StatusManager must not be null");
        boolean foundError = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
        assertTrue(foundError, "ErrorStatus with the original IOException should be present");
    }

    @Test
    void encoderCloseBothEncoderAndOutputStreamNull_NoAction() {
        // GIVEN – both fields are null
        appender.setEncoder(null);
        appender.setOutputStream(null);
        // should be false
        boolean wasStarted = appender.isStarted();
        // WHEN
        appender.encoderClose();
        // THEN – nothing happens, no interaction, started flag unchanged
        assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when both dependencies are null");
        // No status should be added
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
    }

    @Test
    void encoderCloseEncoderNull_OutputStreamSet_NoAction() {
        // GIVEN – encoder null, output stream non‑null
        appender.setEncoder(null);
        appender.setOutputStream(outputStream);
        boolean wasStarted = appender.isStarted();
        // WHEN
        appender.encoderClose();
        // THEN – no interaction with the output stream and no status
        verifyNoInteractions(outputStream);
        assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when encoder is null");
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
    }

    @Test
    void encoderCloseOutputStreamNull_EncoderSet_NoAction() {
        // GIVEN – output stream null, encoder non‑null
        when(encoder.footerBytes()).thenReturn("footer".getBytes());
        appender.setEncoder(encoder);
        appender.setOutputStream(null);
        boolean wasStarted = appender.isStarted();
        // WHEN
        appender.encoderClose();
        // THEN – encoder must not be asked for footer, no status added
        verifyNoInteractions(encoder);
        assertEquals(wasStarted, appender.isStarted(), "Started flag must remain unchanged when output stream is null");
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be recorded");
    }

    @Test
    void encoderCloseWritesEmptyFooterArray() throws Exception {
        // GIVEN – encoder returns an empty array
        byte[] empty = new byte[0];
        when(encoder.footerBytes()).thenReturn(empty);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN – write is still invoked (with zero length) and no error
        verify(outputStream, times(1)).write(empty);
        assertTrue(appender.isStarted(), "Appender should stay started after writing empty footer");
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present");
    }

    @Test
    void encoderCloseFooterBytesReturnsNull_PropagatesNullPointerException() {
        // GIVEN – encoder returns null
        when(encoder.footerBytes()).thenReturn(null);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.encoderClose(), "A null footer should cause a NullPointerException to propagate");
        // The started flag is not altered by the NPE (method exits abruptly)
        assertTrue(appender.isStarted(), "Started flag should remain true after NPE");
    }

    @Test
    void encoderCloseEncoderFooterBytesThrowsIOException_IsCaughtAndStopsAppender() throws Exception {
        // GIVEN – encoder.footerBytes() throws IOException
        IOException ioe = new IOException("footer failure");
        when(encoder.footerBytes()).thenThrow(ioe);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN – appender stopped and ErrorStatus recorded
        assertFalse(appender.isStarted(), "Appender must be stopped after IOException from footerBytes");
        StatusManager sm = appender.getStatusManager();
        assertNotNull(sm, "StatusManager must not be null");
        boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
        assertTrue(found, "ErrorStatus containing the original IOException should be present");
    }

    @Test
    void encoderCloseWriteBytesThrowsIOException_IsCaughtAndStopsAppender() throws Exception {
        // GIVEN
        IOException ioe = new IOException("boom");
        when(encoder.footerBytes()).thenReturn("footer".getBytes());
        doThrow(ioe).when(outputStream).write(any(byte[].class));
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        StatusManager sm = appender.getStatusManager();
        assertNotNull(sm, "StatusManager must not be null");
        boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getThrowable() == ioe);
        assertTrue(found, "ErrorStatus containing the original IOException should be present");
    }

    @Test
    void encoderCloseEncoderFooterBytesThrowsRuntimeException_Propagates() {
        // GIVEN – encoder.footerBytes() throws unchecked exception
        IllegalStateException ise = new IllegalStateException("illegal state");
        when(encoder.footerBytes()).thenThrow(ise);
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.encoderClose(), "RuntimeException from footerBytes should propagate");
        assertSame(ise, thrown, "Propagated exception must be the original one");
        assertTrue(appender.isStarted(), "Started flag should remain unchanged after unchecked exception");
        // No ErrorStatus should be added for unchecked exceptions
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be recorded for unchecked exception");
    }

    @Test
    void encoderCloseWriteBytesThrowsRuntimeException_Propagates() throws Exception {
        // GIVEN
        IllegalStateException ise = new IllegalStateException("write failed");
        when(encoder.footerBytes()).thenReturn("footer".getBytes());
        doThrow(ise).when(outputStream).write(any(byte[].class));
        appender.setEncoder(encoder);
        appender.setOutputStream(outputStream);
        appender.start();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.encoderClose(), "RuntimeException from writeBytes should propagate");
        assertSame(ise, thrown, "Propagated exception must be the original one");
        // The appender remains started because the exception escaped encoderClose().
        assertTrue(appender.isStarted(), "Started flag should remain unchanged after unchecked exception");
        // No status is recorded for unchecked exceptions.
        assertTrue(appender.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be recorded for unchecked exception");
    }
}
