package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link UnsynchronizedAppenderBase#stop()}.
 */
public class UnsynchronizedAppenderBase_stop_5_STest {

    /**
     * Concrete appender used only for testing the stop logic.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        private boolean stopInternalCalled = false;

        @Override
        protected void append(String eventObject) {
            // no‑op – not needed for this test
        }

        // The signature of stopInternal in the Logback version used here matches this method.
        // The @Override annotation is kept to ensure we are indeed overriding the hook.
        @Override
        protected void stopInternal() {
            stopInternalCalled = true;
        }

        boolean isStopInternalCalled() {
            return stopInternalCalled;
        }
    }

    @Test
    public void testStop() {
        // Arrange – create a test appender and a mocked context/status manager
        TestAppender appender = new TestAppender();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        appender.setContext(mockContext);

        // Act – start the appender so that stop() will actually execute its logic
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Invoke stop()
        appender.stop();   // stop() returns void in the Logback API

        // Assert – the appender must be marked as stopped,
        // and the protected stopInternal() hook must have been called.
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
        assertTrue("stopInternal() should have been invoked", appender.isStopInternalCalled());

        // No warning status should have been added to the status manager
        Mockito.verify(mockStatusManager, Mockito.never()).add(any(Status.class));
    }
}
