package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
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
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SBTest {

    @Test
    public void testGetOutputStream() {
        // Create an anonymous concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {};

        // Initially the output stream should be null
        assertNull("OutputStream should be null before being set", appender.getOutputStream());

        // Set a known OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // The getter must return the exact instance that was set
        OutputStream returned = appender.getOutputStream();
        assertSame("OutputStream getter should return the instance that was set", baos, returned);
    }
}
