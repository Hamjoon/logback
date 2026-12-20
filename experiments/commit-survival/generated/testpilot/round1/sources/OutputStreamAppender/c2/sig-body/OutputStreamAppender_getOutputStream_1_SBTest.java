package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SBTest {

    @Test
    public void testGetOutputStream() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            protected void append(DeferredProcessingAware eventObject) {
                // No‑op for testing
            }
        };

        // Prepare a known OutputStream instance
        ByteArrayOutputStream expectedStream = new ByteArrayOutputStream();

        // Inject the stream into the appender
        appender.setOutputStream(expectedStream);

        // Verify that getOutputStream returns the exact instance we set
        OutputStream actualStream = appender.getOutputStream();
        assertSame("The OutputStream returned by getOutputStream() should be the same instance set via setOutputStream()", 
                   expectedStream, actualStream);
    }
}
