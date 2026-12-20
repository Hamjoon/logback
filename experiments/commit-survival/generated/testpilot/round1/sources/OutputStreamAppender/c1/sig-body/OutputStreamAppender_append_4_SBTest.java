package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;

/**
 * Tests the protected {@code append(E)} method of {@link OutputStreamAppender}.
 * The test verifies that {@code subAppend(event)} is invoked only when the
 * appender has been started.
 */
public class OutputStreamAppender_append_4_SBTest {

    /**
     * Concrete subclass that records whether {@code subAppend} was invoked.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        private boolean subAppendCalled = false;

        @Override
        protected void subAppend(DeferredProcessingAware eventObject) {
            subAppendCalled = true;
        }

        boolean wasSubAppendCalled() {
            return subAppendCalled;
        }

        void reset() {
            subAppendCalled = false;
        }
    }

    @Test
    public void testAppend() {
        // Arrange – a mock event and a test appender
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 1. When the appender is NOT started, append must NOT call subAppend
        // -----------------------------------------------------------------
        appender.append(event);
        assertFalse("subAppend should not be called when appender is not started",
                appender.wasSubAppendCalled());

        // -----------------------------------------------------------------
        // 2. When the appender IS started, append must delegate to subAppend
        // -----------------------------------------------------------------
        // Provide the minimal configuration required for start()
        appender.setEncoder(Mockito.mock(Encoder.class));
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Reset the flag and invoke append again
        appender.reset();
        appender.append(event);
        assertTrue("subAppend should be called when appender is started",
                appender.wasSubAppendCalled());
    }
}
