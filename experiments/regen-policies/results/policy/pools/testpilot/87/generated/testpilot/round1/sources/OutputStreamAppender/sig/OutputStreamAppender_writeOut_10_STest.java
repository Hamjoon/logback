package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_writeOut_10_STest {

    /**
     * A concrete subclass that makes the protected {@code writeOut} method
     * publicly accessible for testing.
     */
    private static class TestableOutputStreamAppender
            extends OutputStreamAppender<DeferredProcessingAware> {

        TestableOutputStreamAppender(OutputStream os, Encoder<DeferredProcessingAware> enc) {
            setOutputStream(os);
            setEncoder(enc);
        }

        /** expose the protected method */
        public void publicWriteOut(DeferredProcessingAware event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock event
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // a mock encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] encoded = "logback-test".getBytes("UTF-8");
        Mockito.when(encoder.encode(event)).thenReturn(encoded);
        // encoder must be started before use
        Mockito.when(encoder.isStarted()).thenReturn(true);
        Mockito.doNothing().when(encoder).start();

        // a real output stream we can inspect
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // create the testable appender
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender(baos, encoder);
        appender.start(); // initialise internal state

        // ----- act -----------------------------------------------------------
        appender.publicWriteOut(event);

        // ----- assert --------------------------------------------------------
        // the output stream must contain exactly the encoded bytes
        assertArrayEquals("OutputStream should contain the encoded event",
                encoded, baos.toByteArray());

        // encoder.encode must have been invoked once with the event
        Mockito.verify(encoder, Mockito.times(1)).encode(event);

        // no error status should have been added
        assertThat(appender.getStatusManager().getCopyOfStatusList(),
                not(hasItem(instanceOf(ErrorStatus.class))));
    }
}
