package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#stop()}.
 */
public class UnsynchronizedAppenderBase_stop_5_STest {

    /**
     * A minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * that works with {@link String} events.
     */
    private static class StringAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testStop() {
        // Arrange: create appender and give it a (mocked) context
        Context mockContext = Mockito.mock(Context.class);
        StringAppender appender = new StringAppender();
        appender.setContext(mockContext);
        appender.setName("testAppender");

        // Pre‑condition: appender is not started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Act: start the appender
        appender.start();

        // Verify that start succeeded
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Act: stop the appender
        appender.stop();

        // Assert: appender is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Act & Assert: calling stop again must be safe and leave the state unchanged
        appender.stop(); // should be a no‑op
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
