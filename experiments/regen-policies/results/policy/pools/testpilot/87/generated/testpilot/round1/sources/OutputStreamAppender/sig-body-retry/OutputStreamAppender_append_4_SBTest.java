package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link OutputStreamAppender}.
 * The test verifies that:
 * <ul>
 *   <li>When the appender is not started, {@code subAppend} is not invoked.</li>
 *   <li>When the appender is started, {@code subAppend} is invoked exactly once with the
 *       supplied event object.</li>
 * </ul>
 */
public class OutputStreamAppender_append_4_SBTest {

    /**
     * Concrete subclass that records calls to {@code subAppend}.
     */
    private static class RecordingAppender extends OutputStreamAppender<Object> {
        boolean subAppendCalled = false;
        Object receivedEvent = null;

        @Override
        protected void subAppend(Object eventObject) {
            subAppendCalled = true;
            receivedEvent = eventObject;
        }

        // The encoder is required for start() to succeed, but its behaviour is irrelevant for this test.
        @Override
        public void start() {
            // Provide a dummy encoder to satisfy the start() pre‑conditions.
            if (getEncoder() == null) {
                setEncoder(new Encoder<Object>() {
                    @Override
                    public void init(java.io.OutputStream os) {
                        // no‑op
                    }

                    @Override
                    public void doEncode(Object event) throws java.io.IOException {
                        // no‑op
                    }

                    @Override
                    public void close() {
                        // no‑op
                    }

                    @Override
                    public byte[] headerBytes() {
                        return new byte[0];
                    }

                    @Override
                    public byte[] footerBytes() {
                        return new byte[0];
                    }
                });
            }
            super.start();
        }
    }

    @Test
    public void testAppend() {
        // Arrange: a mock event and a fresh appender instance.
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
        RecordingAppender appender = new RecordingAppender();

        // -----------------------------------------------------------------
        // 1. Appender NOT started – append should be a no‑op.
        // -----------------------------------------------------------------
        appender.append(mockEvent);
        assertFalse("subAppend must not be called when appender is not started",
                appender.subAppendCalled);
        assertNull("No event should be recorded when not started", appender.receivedEvent);

        // -----------------------------------------------------------------
        // 2. Appender started – append must delegate to subAppend exactly once.
        // -----------------------------------------------------------------
        appender.start();                     // puts the appender into the started state
        appender.subAppendCalled = false;    // reset flag for the second phase
        appender.receivedEvent = null;

        appender.append(mockEvent);

        assertTrue("subAppend must be called when appender is started", appender.subAppendCalled);
        assertSame("The event passed to subAppend must be the same as the one supplied to append",
                mockEvent, appender.receivedEvent);
    }
}
