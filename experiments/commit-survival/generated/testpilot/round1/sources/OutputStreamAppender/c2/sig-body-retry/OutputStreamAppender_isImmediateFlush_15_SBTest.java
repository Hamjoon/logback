package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#isImmediateFlush()}.
 */
public class OutputStreamAppender_isImmediateFlush_15_SBTest {

    @Test
    public void testIsImmediateFlush() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            public OutputStream getOutputStream() {
                // Return a harmless in‑memory stream; the actual output is irrelevant for this test
                return new ByteArrayOutputStream();
            }
        };

        // By default Logback sets immediateFlush to true
        assertTrue("Immediate flush should be true by default", appender.isImmediateFlush());

        // Change the flag and verify the getter reflects the new value
        appender.setImmediateFlush(false);
        assertFalse("Immediate flush should reflect the value set via setImmediateFlush(false)", appender.isImmediateFlush());

        // Set it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("Immediate flush should reflect the value set via setImmediateFlush(true)", appender.isImmediateFlush());
    }
}
