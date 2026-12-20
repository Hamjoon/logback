package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#stop()}.
 */
public class AppenderBase_stop_5_STest {

    /**
     * Verifies that {@code stop()} invokes {@code stopInternal()},
     * clears the started flag and, when called on a non‑started appender,
     * records a {@link WarnStatus}.
     */
    @Test
    public void testStop() {
        // -----------------------------------------------------------------
        // Arrange – a concrete AppenderBase implementation that records
        // whether stopInternal() was invoked.
        // -----------------------------------------------------------------
        class TestAppender extends AppenderBase<Object> {
            boolean stopInternalCalled = false;

            @Override
            protected void append(Object eventObject) {
                // no‑op – not needed for this test
            }

            @Override
            protected void startInternal() {
                // simply rely on the super implementation to set the started flag
                super.startInternal();
            }

            @Override
            protected void stopInternal() {
                stopInternalCalled = true;
            }
        }

        TestAppender appender = new TestAppender();

        // Provide a mock Context that supplies a SimpleStatusManager so we can
        // inspect any status messages produced by AppenderBase.
        Context mockContext = Mockito.mock(Context.class);
        SimpleStatusManager statusManager = new SimpleStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);
        appender.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – start the appender and then stop it.
        // -----------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();

        // -----------------------------------------------------------------
        // Assert – stopInternal() was called, the started flag is cleared,
        // and no warning status was emitted for a proper stop.
        // -----------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertTrue("stopInternal() should have been invoked", appender.stopInternalCalled);
        assertThat("No WarnStatus should be present after a normal stop",
                statusManager.getCopyOfStatusList(),
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(WarnStatus.class))));

        // -----------------------------------------------------------------
        // Act – invoke stop() again on the already‑stopped appender.
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – a WarnStatus is recorded indicating an illegal stop call.
        // -----------------------------------------------------------------
        assertThat("A WarnStatus should be added when stopping a non‑started appender",
                statusManager.getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // Optional: verify the warning message contains the expected text.
        boolean messageMatches = statusManager.getCopyOfStatusList().stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getMessage().contains("Attempted to stop an appender that was not started"));
        assertTrue("WarnStatus message should mention the appender was not started", messageMatches);
    }
}
