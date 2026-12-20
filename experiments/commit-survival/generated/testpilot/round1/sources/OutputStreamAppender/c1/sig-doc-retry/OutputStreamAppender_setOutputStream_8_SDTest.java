package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_SDTest {

    /**
     * Simple Encoder implementation that records the OutputStream passed to {@code init}.
     */
    private static class TestEncoder implements Encoder<DeferredProcessingAware> {

        private OutputStream initStream;

        @Override
        public void init(OutputStream os) {
            this.initStream = os;
        }

        public OutputStream getInitStream() {
            return initStream;
        }

        // The remaining methods are not needed for this test and can be left empty.
        @Override public void close() {}
        @Override public void doEncode(DeferredProcessingAware event) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // Create the appender instance
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Use the simple TestEncoder and attach it to the appender
        TestEncoder encoder = new TestEncoder();
        appender.setEncoder(encoder);

        // Prepare a concrete OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Invoke the method under test
        appender.setOutputStream(baos);

        // Verify that the encoder was initialized with the same stream
        assertSame("Encoder.init should have been called with the supplied OutputStream",
                baos, encoder.getInitStream());

        // Use reflection to obtain the (protected) outputStream field from the appender
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object fieldValue = outputStreamField.get(appender);

        // Assert that the field now references the stream we supplied
        assertSame("Appender's outputStream field should be the stream passed to setOutputStream",
                baos, fieldValue);
    }
}
