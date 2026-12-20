package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderClose_Test {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    @Mock
    private Encoder<Object> mockEncoder;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /**
     * Verify that the footer returned by the encoder is written to the output
     * stream when both are present.
     */
    @Test
    void encoderClose_writesFooterWhenEncoderAndOutputStreamPresent() throws Exception {
        // GIVEN
        byte[] footer = "FOOTER".getBytes();
        when(mockEncoder.footerBytes()).thenReturn(footer);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(baos);
        // sets started = true
        appender.start();
        // WHEN
        // package‑private, accessible because test is in same package
        appender.encoderClose();
        // THEN
        assertArrayEquals(footer, baos.toByteArray(), "The footer bytes should have been written to the output stream");
        assertTrue(appender.isStarted(), "Appender should remain started when footer is written successfully");
        verify(mockEncoder, times(1)).footerBytes();
    }

    /**
     * When the encoder is {@code null} the method must be a no‑op – no
     * interaction with the output stream and no exception.
     */
    @Test
    void encoderClose_noActionWhenEncoderIsNull() throws Exception {
        // GIVEN
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // explicit for clarity
        appender.setEncoder(null);
        appender.setOutputStream(baos);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        assertEquals(0, baos.size(), "No bytes should be written when encoder is null");
        assertTrue(appender.isStarted(), "Started flag should remain unchanged when encoder is null");
    }

    /**
     * When writing the footer throws an {@link IOException} the appender must
     * stop and record an {@link ErrorStatus}.
     */
    @Test
    void encoderClose_handlesIOException_andStopsAppender() throws Exception {
        // GIVEN
        byte[] footer = "FOOTER".getBytes();
        when(mockEncoder.footerBytes()).thenReturn(footer);
        // OutputStream that always throws IOException on write
        OutputStream throwingOs = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                // not used by write(byte[])
                throw new IOException("forced");
            }

            @Override
            public void write(byte[] b) throws IOException {
                throw new IOException("forced");
            }
        };
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(throwingOs);
        // started == true
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        assertFalse(appender.isStarted(), "Appender should be stopped (started == false) after IOException");
        // Verify that an ErrorStatus was added to the status manager
        boolean errorStatusFound = appender.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus);
        assertTrue(errorStatusFound, "An ErrorStatus should have been recorded");
    }

    /**
     * When the output stream is {@code null} the method must be a no‑op – no
     * interaction with the encoder and no exception.
     */
    @Test
    void encoderClose_noActionWhenOutputStreamIsNull() throws Exception {
        // GIVEN
        when(mockEncoder.footerBytes()).thenReturn("FOOTER".getBytes());
        appender.setEncoder(mockEncoder);
        // explicit null
        appender.setOutputStream(null);
        appender.start();
        // WHEN
        appender.encoderClose();
        // THEN
        // No exception means the method returned early.
        assertTrue(appender.isStarted(), "Started flag should remain unchanged when outputStream is null");
        // Verify that encoder.footerBytes() was never called because the guard
        // short‑circuits before reaching the try block.
        verify(mockEncoder, never()).footerBytes();
    }
}
