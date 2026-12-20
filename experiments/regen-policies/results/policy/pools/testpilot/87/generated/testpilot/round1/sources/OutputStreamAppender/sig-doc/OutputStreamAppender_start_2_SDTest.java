package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() {
        // Mock the Encoder and OutputStream that the appender will use.
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        OutputStream os = Mockito.mock(OutputStream.class);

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
