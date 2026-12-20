package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_STest {

    @Test
    public void testGetOutputStream() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }
        };

        // Before any configuration the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Prepare a dummy output stream and a mocked encoder
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);

        // Configure the appender
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start(); // start to make the appender ready for use

        // The getter must return the exact instance that was set
        OutputStream returned = appender.getOutputStream();
        assertSame("getOutputStream() should return the stream that was set via setOutputStream()", baos, returned);
    }
}
