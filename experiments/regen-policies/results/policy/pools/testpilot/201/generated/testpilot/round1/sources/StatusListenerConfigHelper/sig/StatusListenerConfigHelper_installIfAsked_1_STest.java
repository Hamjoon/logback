package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_installIfAsked_1_STest {

    /**
     * Verify that {@link StatusListenerConfigHelper#installIfAsked(Context)} installs
     * an {@link OnConsoleStatusListener} when the debug property is set and also
     * instantiates, configures and starts a user‑specified {@link StatusListener}
     * class supplied via the {@code logback.statusListenerClass} property.
     */
    @Test
    public void testInstallIfAsked() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // set the two properties that trigger listener installation
        when(mockContext.getProperty(CoreConstants.DEBUG_PROPERTY_NAME))
                .thenReturn("true");
        when(mockContext.getProperty(CoreConstants.STATUS_LISTENER_CLASS))
                .thenReturn(TestListener.class.getName());

        // ----- act -----------------------------------------------------------
        StatusListenerConfigHelper.installIfAsked(mockContext);

        // ----- assert --------------------------------------------------------
        // capture all listeners added to the status manager
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager, times(2)).add(captor.capture());
        assertThat(captor.getAllValues(), hasSize(2));

        // there must be exactly one OnConsoleStatusListener
        boolean hasConsole = captor.getAllValues().stream()
                .anyMatch(l -> l instanceof OnConsoleStatusListener);
        assertTrue("OnConsoleStatusListener should have been added", hasConsole);

        // locate the custom TestListener instance
        StatusListener custom = captor.getAllValues().stream()
                .filter(l -> l instanceof TestListener)
                .findFirst()
                .orElse(null);
        assertNotNull("Custom TestListener should have been added", custom);
        TestListener testListener = (TestListener) custom;

        // the custom listener must have received the context
        assertSame("Context should have been set on the custom listener", mockContext,
                testListener.getContext());

        // and its start() method must have been invoked
        assertTrue("Custom listener should have been started", testListener.isStarted());
    }

    // -----------------------------------------------------------------------
    // Helper listener used for the test. It records the context it receives and
    // whether its LifeCycle.start() method was called.
    // -----------------------------------------------------------------------
    public static class TestListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        // ----- ContextAware -------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // ----- LifeCycle ----------------------------------------------------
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

        // ----- StatusListener ------------------------------------------------
        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // no‑op for test
        }

        // The remaining methods are part of the StatusListener contract but are
        // not needed for this test; they can remain empty.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9) {}
        @Override public void addInfo(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9, Object arg10) {}

        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9) {}
        @Override public void addWarn(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9, Object arg10) {}

        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(String msg, Object... args) {}
        @Override public void addError(String msg, Object arg1, Object arg2) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9) {}
        @Override public void addError(String msg, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object arg9, Object arg10) {}
    }
}
