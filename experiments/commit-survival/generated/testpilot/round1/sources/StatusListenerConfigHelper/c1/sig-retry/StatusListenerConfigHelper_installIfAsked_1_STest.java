package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_installIfAsked_1_STest {

    @Test
    public void testInstallIfAsked() {
        // Mock Context and its collaborators
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        // use the correct constant names from CoreConstants
        Mockito.when(context.getProperty(CoreConstants.DEBUG_KEY)).thenReturn("true");
        Mockito.when(context.getProperty(CoreConstants.STATUS_LISTENER_CLASS))
               .thenReturn(TestStatusListener.class.getName());

        // Invoke the method under test
        StatusListenerConfigHelper.installIfAsked(context);

        // Capture the listeners that were added to the StatusManager
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        Mockito.verify(statusManager, Mockito.times(2)).add(captor.capture());
        List<StatusListener> addedListeners = captor.getAllValues();

        // Verify that an OnConsoleStatusListener was added because debug=true
        boolean hasConsoleListener = addedListeners.stream()
                .anyMatch(l -> l instanceof OnConsoleStatusListener);
        assertTrue("OnConsoleStatusListener should be added when debug property is true", hasConsoleListener);

        // Verify that the custom TestStatusListener was added and correctly initialized
        Optional<StatusListener> maybeTestListener = addedListeners.stream()
                .filter(l -> l instanceof TestStatusListener)
                .findFirst();
        assertTrue("Custom TestStatusListener should be added", maybeTestListener.isPresent());

        TestStatusListener testListener = (TestStatusListener) maybeTestListener.get();
        // Context should have been injected
        assertSame("Context should be set on the custom listener", context, testListener.getContext());
        // LifeCycle.start() should have been called
        assertTrue("Custom listener should be started", testListener.isStarted());
    }

    // Simple test implementation of a StatusListener that also implements ContextAware and LifeCycle
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // New method introduced in newer Logback versions
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test
        }

        // The older addStatus method is still present in the interface for compatibility,
        // but we delegate to the new one to keep the compiler happy.
        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            addStatusEvent(status);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }
    }
}
