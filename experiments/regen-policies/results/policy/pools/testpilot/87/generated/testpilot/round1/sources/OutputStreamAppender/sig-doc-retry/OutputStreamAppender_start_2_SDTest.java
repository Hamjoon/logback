package ch.qos.logback.core;

import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() throws IOException {
        // Mock the EncoderBase and OutputStream that the appender will use.
        @SuppressWarnings("unchecked")
        EncoderBase<DeferredProcessingAware> encoder = Mockito.mock(EncoderBase.class);
        OutputStream os = Mockito.mock(OutputStream.class);

        // Stub init to do nothing (avoid IOException)
        Mockito.doNothing().when(encoder).init(os);

        // Create a concrete instance of the abstract OutputStreamAppender.
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            protected void append(DeferredProcessingAware eventObject) {
                // No‑op for the test.
            }
        };

        // Configure the appender with the required parameters.
        appender.setName("TEST");
        appender.setOutputStream(os);
        appender.setEncoder(encoder);

        // Invoke the method under test.
        appender.start();

        // Verify that the encoder was initialised with the supplied OutputStream.
        Mockito.verify(encoder).init(os);

        // The appender should now be marked as started.
        assertTrue("Appender should be started when all required parameters are set", appender.isStarted());
    }
}
