package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link OutputStreamAppender#setImmediateFlush(boolean)}.
 */
public class OutputStreamAppender_setImmediateFlush_16_STest {

    @Test
    public void testSetImmediateFlush() throws IOException {
        // Create the appender under test
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the underlying OutputStream
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        appender.setOutputStream(mockOut);

        // Simple encoder that always returns the same byte array
        Encoder<DeferredProcessingAware> encoder = new Encoder<DeferredProcessingAware>() {
            @Override
            public byte[] encode(DeferredProcessingAware event) {
                return "test".getBytes();
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test
                return new byte[0];
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }

            @Override
            public void init(OutputStream os) throws IOException {
                // no‑op
            }
        };
        appender.setEncoder(encoder);

        // Start the appender (initialises the encoder, etc.)
        appender.start();

        // Mock a logging event
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // -----------------------------------------------------------------
        // Scenario 1: immediateFlush = true  → flush should be invoked
        // -----------------------------------------------------------------
        appender.setImmediateFlush(true);
        // Reset interactions on the mock to have a clean slate
        Mockito.reset(mockOut);
        appender.doAppend(event);

        // Verify that the appender wrote the encoded bytes
        Mockito.verify(mockOut, Mockito.times(1)).write(Mockito.any(byte[].class));
        // Verify that flush was called exactly once
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // -----------------------------------------------------------------
        // Scenario 2: immediateFlush = false → flush should NOT be invoked
        // -----------------------------------------------------------------
        appender.setImmediateFlush(false);
        Mockito.reset(mockOut);
        appender.doAppend(event);

        // Verify that the appender still wrote the encoded bytes
        Mockito.verify(mockOut, Mockito.times(1)).write(Mockito.any(byte[].class));
        // Verify that flush was never called
        Mockito.verify(mockOut, Mockito.never()).flush();

        // Clean up
        appender.stop();
    }
}
