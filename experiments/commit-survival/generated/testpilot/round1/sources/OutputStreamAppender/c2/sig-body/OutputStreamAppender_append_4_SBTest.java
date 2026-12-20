package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;

/**
 * Tests the protected {@code append(E)} method of {@link OutputStreamAppender}.
 * The test verifies that:
 * <ul>
 *   <li>If the appender is not started, {@code subAppend} is not invoked.</li>
 *   <li>If the appender is started, {@code subAppend} is invoked with the supplied event.</li>
 * </ul>
 */
public class OutputStreamAppender_append_4_SBTest {

    /**
     * A minimal concrete subclass that records the argument passed to {@code subAppend}.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        DeferredProcessingAware receivedEvent = null;

        @Override
        protected void subAppend(DeferredProcessingAware eventObject) {
            // Record the event for verification.
            this.receivedEvent = eventObject;
        }
    }

    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Create a mock event object.
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // --------------------------------------------------------------------
        // 1) When the appender is NOT started, append should be a no‑op.
        // --------------------------------------------------------------------
        appender.append(event);
        assertNull("subAppend must not be called when appender is not started",
                appender.receivedEvent);

        // --------------------------------------------------------------------
        // Prepare a started appender.
        // --------------------------------------------------------------------
        // Mock an encoder – the actual encoding is irrelevant for this test.
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        Mockito.when(encoder.encode(event)).thenReturn(new byte[0]);

        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());

        // Start the appender; this will set the internal 'started' flag to true.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // --------------------------------------------------------------------
        // 2) When the appender is started, append must delegate to subAppend.
        // --------------------------------------------------------------------
        appender.append(event);
        assertSame("subAppend must be invoked with the original event when started",
                event, appender.receivedEvent);
    }
}
