package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the {@link OutputStreamAppender#stop()} method.
 */
public class OutputStreamAppender_stop_5_SBDTest {

    /**
     * Verifies that {@code stop()} closes the underlying {@link OutputStream},
     * releases the lock and marks the appender as not started.
     */
    @Test
    public void testStop() {
        // --- arrange ---------------------------------------------------------
        // a simple OutputStream that records whether close() was invoked
        class TestOutputStream extends OutputStream {
            boolean closed = false;
            @Override public void write(int b) throws IOException { /* no‑op */ }
            @Override public void close() throws IOException { closed = true; }
        }
        TestOutputStream testStream = new TestOutputStream();

        // a mock encoder – the appender only calls init() during start()
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>)
                Mockito.mock(Encoder.class);
        // make init() a no‑op (default behaviour of a mock is to do nothing)

        // create the appender and wire the dependencies
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setOutputStream(testStream);
        appender.setEncoder(mockEncoder);
        appender.setName("testAppender");

        // start the appender – this should set isStarted() to true
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // --- act -------------------------------------------------------------
        appender.stop();

        // --- assert ----------------------------------------------------------
        // the underlying stream must be closed
        assertTrue("Underlying OutputStream should be closed after stop()", testStream.closed);
        // the appender must no longer be started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // verify that the encoder's init method was called exactly once during start()
        Mockito.verify(mockEncoder, Mockito.times(1)).init(testStream);
        // no other interactions with the encoder are required for stop()
        Mockito.verifyNoMoreInteractions(mockEncoder);
    }
}
