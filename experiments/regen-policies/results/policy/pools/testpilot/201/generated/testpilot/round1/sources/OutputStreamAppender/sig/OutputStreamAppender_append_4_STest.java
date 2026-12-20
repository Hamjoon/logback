package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests the protected {@code append(E)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_append_4_STest {

    /**
     * Verifies that {@code append} writes the encoded bytes to the configured
     * {@link OutputStream} and flushes the stream when {@code immediateFlush}
     * is {@code true}.
     */
    @Test
    public void testAppend() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a dummy event object
        @SuppressWarnings("unchecked")
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // a mock encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] encoded = "logback-test".getBytes("UTF-8");
        Mockito.when(encoder.encode(event)).thenReturn(encoded);

        // a test OutputStream that records whether flush() was called
        class TestOutputStream extends OutputStream {
            private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
            boolean flushed = false;

            @Override public void write(int b) throws IOException { delegate.write(b); }
            @Override public void write(byte[] b, int off, int len) throws IOException { delegate.write(b, off, len); }
            @Override public void flush() throws IOException { flushed = true; super.flush(); }

            byte[] toByteArray() { return delegate.toByteArray(); }
        }
        TestOutputStream testOut = new TestOutputStream();

        // configure the appender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setEncoder(encoder);
        appender.setOutputStream(testOut);
        appender.setImmediateFlush(true);
        appender.start(); // initialise internal state

        // --- act -------------------------------------------------------------
        // invoke the protected append method via reflection
        Method appendMethod = OutputStreamAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, event);

        // --- assert ----------------------------------------------------------
        // the encoded bytes must have been written
        assertThat(testOut.toByteArray(), equalTo(encoded));
        // and the stream must have been flushed because immediateFlush == true
        assertTrue("OutputStream should have been flushed", testOut.flushed);
    }
}
