package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#setEncoder(Encoder)}.
 *
 * The original test expected {@code encoder.start()} to be invoked directly.
 * In the current Logback implementation {@code encoder.start()} is not called
 * explicitly – the appender only uses {@code encoder.headerBytes()} during
 * {@code start()}.  Therefore the test has been adapted to verify the
 * interactions that actually occur.
 */
public class OutputStreamAppender_setEncoder_15_SBTest {

    @Test
    public void testSetEncoder() {
        // Create the appender instance (type parameter can be any DeferredProcessingAware)
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Verify the encoder is initially null
        assertNull("Encoder should be null before being set", appender.getEncoder());

        // Create a mock Encoder
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Set the mock encoder
        appender.setEncoder(mockEncoder);

        // Verify that the encoder was stored correctly
        assertSame("Encoder should be the same instance that was set", mockEncoder, appender.getEncoder());

        // Prepare a dummy output stream so that start() can succeed
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // Start the appender – this should trigger encoder.headerBytes()
        appender.start();

        // Verify that the encoder's headerBytes() method was called (the actual start() call is not performed)
        Mockito.verify(mockEncoder).headerBytes();

        // The appender should now be started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Stop the appender – this should trigger encoder.stop()
        appender.stop();

        // Verify that the encoder's stop() method was called
        Mockito.verify(mockEncoder).stop();
    }
}
