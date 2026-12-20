package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests the protected {@code append(E)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_append_4_STest {

    /** Simple event that records whether {@code prepareForDeferredProcessing} was invoked. */
    static class MyEvent implements DeferredProcessingAware {
        boolean prepared = false;
        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** Subclass that makes {@code append} public for testing. */
    static class TestAppender extends OutputStreamAppender<MyEvent> {
        private final ByteArrayOutputStream baos;

        TestAppender(ByteArrayOutputStream baos) {
            this.baos = baos;
        }

        @Override
        public void start() {
            // we need an output stream before start()
            setOutputStream(baos);
            super.start();
        }

        /** Expose the protected method. */
        public void publicAppend(MyEvent e) {
            super.append(e);
        }
    }

    @Test
    public void testAppend() throws IOException {
        // Arrange -------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestAppender appender = new TestAppender(baos);

        // Provide a Context so that a StatusManager is available
        appender.setContext(new ContextBase());

        // mock encoder – encode returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<MyEvent> encoder = (Encoder<MyEvent>) Mockito.mock(Encoder.class);
        byte[] encoded = "log-message".getBytes("UTF-8");
        Mockito.when(encoder.encode(Mockito.any(MyEvent.class))).thenReturn(encoded);
        appender.setEncoder(encoder);

        // start the appender (initialises the output stream etc.)
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        MyEvent event = new MyEvent();

        // Act -----------------------------------------------------------------
        appender.publicAppend(event);

        // Assert --------------------------------------------------------------
        // 1. Encoder.encode must have been called with the event
        Mockito.verify(encoder, Mockito.times(1)).encode(event);

        // 2. The event must have been prepared for deferred processing
        assertTrue("prepareForDeferredProcessing should have been called", event.prepared);

        // 3. The bytes written to the underlying stream must match the encoder output
        assertArrayEquals("Output stream should contain the encoded bytes", encoded, baos.toByteArray());

        // 4. No error status should have been added
        assertThat(appender.getStatusManager().getCopyOfStatusList(),
                not(hasItem(isA(ErrorStatus.class))));
    }
}
