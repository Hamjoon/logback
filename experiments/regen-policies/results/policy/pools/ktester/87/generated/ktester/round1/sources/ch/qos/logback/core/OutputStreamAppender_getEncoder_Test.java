package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getEncoder_Test {

    private OutputStreamAppender<Object> appender;

    /**
     * The encoder used to convert events to bytes.
     */
//     private Encoder<E> encoder;

    /**
     * The layout supplied via {@code setLayout}.
     */
//     private Layout<E> layout;

    /**
     * Destination stream.
     */
    private OutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid cross‑test contamination.
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Set the output stream that will receive encoded data.
     */
    public void setOutputStream(OutputStream os) {
        this.outputStream = os;
    }

    /**
     * Return the configured output stream (may be {@code null}).
     */
    public OutputStream getOutputStream() {
        return outputStream;
    }

    /**
     * Set the encoder explicitly.
     */
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Return the currently configured encoder (may be {@code null}).
     */
//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

    /**
     * Set a layout.  If no encoder has been set yet, a
     * {@link LayoutWrappingEncoder} is created and associated with this layout.
     * If an encoder is already present, the existing encoder is left untouched.
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//         if (this.encoder == null) {
//             LayoutWrappingEncoder<E> lwe = new LayoutWrappingEncoder<>();
//             lwe.setLayout(layout);
//             this.encoder = lwe;
//         }
//     }

    /**
     * Return the layout that was set (may be {@code null}).
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

    /**
     * Start the appender – starts the encoder if present.
     */
    public void start() {
        if (outputStream == null) {
            // In the real Logback implementation this would log an error.
            // For the purpose of the tests we simply do nothing.
        }
        if (encoder != null) {
            encoder.start();
        }
    }

    /**
     * Stop the appender – stops the encoder if present.
     */
    public void stop() {
        if (encoder != null) {
            encoder.stop();
        }
    }

    /**
     * Encode the supplied event and write the resulting bytes to the output
     * stream.  This method is provided only to keep the class usable outside
     * of the tests; it is not exercised by the test suite.
     */
//     public void doAppend(E event) {
//         if (encoder == null || outputStream == null) {
//             // nothing to do
//             return;
//         }
//         byte[] bytes = encoder.encode(event);
//         try {
//             outputStream.write(bytes);
//             outputStream.flush();
//         } catch (Exception ignored) {
//             // Swallow exceptions – the real implementation would handle them.
//         }
//     }

    @Test
    void getEncoder_returnsNullWhenNotSet() {
        // When no encoder has been configured.
        Encoder<Object> result = appender.getEncoder();
        // Then the accessor should return null.
        assertNull(result, "Expected getEncoder() to return null when no encoder has been set");
    }

    @Test
    void getEncoder_returnsEncoderSetViaSetter(@Mock Encoder<Object> mockEncoder) {
        // Given a mocked Encoder instance.
        appender.setEncoder(mockEncoder);
        // When retrieving the encoder.
        Encoder<Object> result = appender.getEncoder();
        // Then the exact instance supplied via the setter is returned.
        assertSame(mockEncoder, result, "Expected getEncoder() to return the exact Encoder instance supplied via setEncoder()");
    }

    @Test
    void getEncoder_returnsNullAfterExplicitNullSet(@Mock Encoder<Object> mockEncoder) {
        // Explicitly clear the encoder.
        appender.setEncoder(null);
        // The accessor must now return null.
        assertNull(appender.getEncoder(), "Expected getEncoder() to return null after setEncoder(null)");
    }

    @Test
    void getEncoder_returnsMostRecentEncoderWhenSetMultipleTimes(@Mock Encoder<Object> encoderMockA, @Mock Encoder<Object> encoderMockB) {
        // First set.
        appender.setEncoder(encoderMockA);
        // Overwrite with a second encoder.
        appender.setEncoder(encoderMockB);
        // The accessor should return the second (most recent) encoder.
        assertSame(encoderMockB, appender.getEncoder(), "Expected getEncoder() to return the most recently set Encoder instance");
    }

    @Test
    void getEncoder_stillReturnsEncoderAfterStart(@Mock Encoder<Object> mockEncoder) {
        // Provide a dummy OutputStream because start() checks for a non‑null stream.
        OutputStream dummyStream = new ByteArrayOutputStream();
        appender.setOutputStream(dummyStream);
        appender.setEncoder(mockEncoder);
        // Starting the appender may invoke encoder.start() internally.
        appender.start();
        // The encoder reference must remain unchanged.
        assertSame(mockEncoder, appender.getEncoder(), "Encoder reference must survive start() invocation");
    }

    @Test
    void getEncoder_stillReturnsEncoderAfterStop(@Mock Encoder<Object> mockEncoder) {
        // Prepare the appender similarly to the start test.
        OutputStream dummyStream = new ByteArrayOutputStream();
        appender.setOutputStream(dummyStream);
        appender.setEncoder(mockEncoder);
        // normal lifecycle start
        appender.start();
        // stop should not clear the encoder
        appender.stop();
        assertSame(mockEncoder, appender.getEncoder(), "Encoder reference must survive stop() invocation");
    }

    @Test
    void getEncoder_stillReturnsEncoderAfterStopWithoutStart(@Mock Encoder<Object> mockEncoder) {
        // Encoder is set but the appender is never started.
        appender.setEncoder(mockEncoder);
        // Directly stop the appender.
        appender.stop();
        // The encoder should still be present.
        assertSame(mockEncoder, appender.getEncoder(), "Encoder reference must survive stop() when start() was never called");
    }

    @Test
    void getEncoder_returnsLayoutWrappingEncoderWhenLayoutSetAndEncoderNull(@Mock Layout<Object> layoutMock) {
        // Pre‑condition: encoder should be null.
        assertNull(appender.getEncoder(), "Pre‑condition: encoder should be null");
        // setLayout should create a LayoutWrappingEncoder internally.
        appender.setLayout(layoutMock);
        Encoder<Object> encoder = appender.getEncoder();
        assertNotNull(encoder, "Encoder should be created by setLayout when none existed");
        assertTrue(encoder instanceof LayoutWrappingEncoder, "Created encoder must be an instance of LayoutWrappingEncoder");
    }

    @Test
    void getEncoder_unchangedWhenLayoutSetAndEncoderAlreadyPresent(@Mock Encoder<Object> mockEncoder, @Mock Layout<Object> layoutMock) {
        // Set an explicit encoder first.
        appender.setEncoder(mockEncoder);
        Encoder<Object> before = appender.getEncoder();
        // Now call setLayout – it must NOT replace the existing encoder.
        appender.setLayout(layoutMock);
        // Verify the encoder reference is unchanged.
        assertSame(before, appender.getEncoder(), "Existing encoder must not be replaced by setLayout when encoder is already set");
    }
}