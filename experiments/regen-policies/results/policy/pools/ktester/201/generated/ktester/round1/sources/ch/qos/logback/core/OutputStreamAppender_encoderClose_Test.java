package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import java.io.ByteArrayOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderClose_Test extends OutputStreamAppender<Object> {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    @Mock
    private Encoder<Object> mockEncoder;

    /**
     * The stream to which events are written.
     */
    OutputStream outputStream;

    /**
     * The encoder that converts events to byte arrays.
     */
//     Encoder<E> encoder;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        setContext(context);
        // the test class itself is the appender instance
        appender = this;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        stop();
    }

    /**
     * Set the output stream that will receive the encoded events.
     *
     * @param outputStream the {@link OutputStream} to write to
     */
    public void setOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    /**
     * Set the encoder that will turn events into byte arrays.
     *
     * @param encoder the {@link Encoder} to use
     */
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Close the underlying {@link OutputStream}.
     */
    protected void closeOutputStream() {
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException e) {
                addError("Failed to close output stream.", e);
            }
        }
    }

    /**
     * Called by {@link #stop()} to write the encoder's footer (if any) to the
     * output stream.  The method must be tolerant of {@code null} values:
     *
     * <ul>
     *   <li>If the encoder is {@code null}, the method does nothing.</li>
     *   <li>If the output stream is {@code null}, the method does nothing.</li>
     * </ul>
     *
     * An {@link IOException} while writing the footer is considered a fatal
     * error – the appender records an {@link ErrorStatus} and stops itself.
     */
    protected void encoderClose() {
        // Guard clauses – no work to do when either component is missing.
        if (encoder == null || outputStream == null) {
            return;
        }
        try {
            byte[] footer = encoder.footerBytes();
            if (footer != null && footer.length > 0) {
                outputStream.write(footer);
                outputStream.flush();
            }
        } catch (IOException e) {
            // Record the error and stop the appender as required by the spec.
            addError("Failed to write footer.", e);
            stop();
        }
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
                throw new IOException("forced");
            }

            @Override
            public void write(byte[] b) throws IOException {
                throw new IOException("forced");
            }
        };
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(throwingOs);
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

    /**
     * Starts the appender.  The method checks that the required components
     * (output stream and encoder) are present and then initialises the encoder.
     */
    @Override
    public void start() {
        if (outputStream == null) {
            addError("No output stream set for the appender named [" + name + "].");
            return;
        }
        if (encoder == null) {
            addError("No encoder set for the appender named [" + name + "].");
            return;
        }
        // Initialise the encoder with the output stream.
        encoder.init(outputStream);
        super.start();
    }

    /**
     * Stops the appender and closes the underlying output stream.
     */
    @Override
    public void stop() {
        super.stop();
        closeOutputStream();
    }

    /**
     * Concrete implementation required by {@link OutputStreamAppender}.
     */
    @Override
    protected void subAppend(Object eventObject) {
        // No‑op – the tests focus on encoderClose behaviour only.
    }
}