package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_STest {

    /**
     * Verifies that {@code setOutputStream} stores the supplied stream and
     * replaces a previously set stream.
     */
    @Test
    public void testSetOutputStream() {
        // first output stream
        ByteArrayOutputStream first = new ByteArrayOutputStream();

        // create a concrete appender that exposes the protected outputStream field
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            // expose the protected field for testing
            OutputStream getOutputStream() {
                return this.outputStream;
            }
        };

        // set the first stream and verify
        appender.setOutputStream(first);
        assertSame("The appender should hold the first stream after the first call",
                first, appender.getOutputStream());

        // second output stream – should replace the first one
        ByteArrayOutputStream second = new ByteArrayOutputStream();
        appender.setOutputStream(second);
        assertSame("The appender should hold the second stream after being replaced",
                second, appender.getOutputStream());

        // sanity check: the first stream is no longer referenced by the appender
        assertNotSame("The appender must not still reference the first stream",
                first, appender.getOutputStream());
    }
}
