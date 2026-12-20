package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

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
            protected void stopInternal() {
                stopInternalCalled = true;
            }
        }

        TestAppender appender = new TestAppender();

        // Mock Context and StatusManager so we can inspect status messages.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        appender.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – start the appender and then stop it.
        // -----------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();

        // -----------------------------------------------------------------
        // Assert – stopInternal() was called, the started flag is cleared,
        // and no WarnStatus was emitted for a proper stop.
        // -----------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertTrue("stopInternal() should have been invoked", appender.stopInternalCalled);

        // verify that no WarnStatus was added during the normal stop
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockStatusManager, Mockito.never())
               .addStatus(Mockito.argThat(s -> s instanceof WarnStatus));

        // -----------------------------------------------------------------
        // Act – invoke stop() again on the already‑stopped appender.
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – a WarnStatus is recorded indicating an illegal stop call.
        // -----------------------------------------------------------------
        Mockito.verify(mockStatusManager, Mockito.times(1))
               .addStatus(Mockito.argThat(s -> {
                   if (!(s instanceof WarnStatus)) {
                       return false;
                   }
                   String msg = ((WarnStatus) s).getMessage();
                   return msg != null && msg.contains("not started");
               }));
    }
}
