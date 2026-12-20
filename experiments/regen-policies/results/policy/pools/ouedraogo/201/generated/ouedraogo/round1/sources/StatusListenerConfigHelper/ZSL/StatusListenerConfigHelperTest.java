package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelperTest {

    private static final String PROP_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;
    private String originalPropValue;

    @Before
    public void saveOriginalProperty() {
        originalPropValue = System.getProperty(PROP_KEY);
    }

    @After
    public void restoreOriginalProperty() {
        if (originalPropValue != null) {
            System.setProperty(PROP_KEY, originalPropValue);
        } else {
            System.clearProperty(PROP_KEY);
        }
    }

    /**
     * Minimal {@link Context} implementation that delegates status handling to a
     * supplied {@link StatusManager}. All other methods are either no‑ops or
     * throw {@link UnsupportedOperationException} because they are not needed
     * for the tests.
     */
    private static class SimpleContext implements Context {

        private final StatusManager statusManager;

        SimpleContext(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The rest of the Context contract is not required for the current
        // test suite. Implementations simply throw UnsupportedOperationException
        // or return dummy values.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple {@link StatusManager} that records added listeners and can be
     * configured to return either {@code true} or {@code false} from the
     * {@code add} operation.
     */
    private static class RecordingStatusManager implements StatusManager {

        private final boolean addResult;
        private final List<StatusListener> added = new ArrayList<>();

        RecordingStatusManager(boolean addResult) {
            this.addResult = addResult;
        }

        @Override
        public boolean add(StatusListener listener) {
            added.add(listener);
            return addResult;
        }

        public List<StatusListener> getAddedListeners() {
            return added;
        }

        // The remaining methods of the interface are not needed for the tests.
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Test listener that records whether the context was injected and whether
     * its {@code start()} method was invoked.
     */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        // ----- StatusListener -------------------------------------------------
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for the test
        }

        // ----- ContextAware ---------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- LifeCycle -------------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return started;
        }

        // Helper methods for assertions
        public boolean isContextSet() {
            return context != null;
        }

        public boolean isStartedFlag() {
            return started;
        }
    }

    // -----------------------------------------------------------------
    // 1. installIfAsked – no system property set
    // -----------------------------------------------------------------
    @Test
    public void installIfAsked_NoProperty_ShouldDoNothing() {
        System.clearProperty(PROP_KEY);
        RecordingStatusManager manager = new RecordingStatusManager(true);
        SimpleContext ctx = new SimpleContext(manager);

        StatusListenerConfigHelper.installIfAsked(ctx);

        assertTrue("No listeners should have been added", manager.getAddedListeners().isEmpty());
    }

    // -----------------------------------------------------------------
    // 2. installIfAsked – property equals SYSOUT (or STDOUT)
    // -----------------------------------------------------------------
    @Test
    public void installIfAsked_Sysout_ShouldAddOnConsoleListener() {
        System.setProperty(PROP_KEY, CoreConstants.SYSOUT);
        RecordingStatusManager manager = new RecordingStatusManager(true);
        SimpleContext ctx = new SimpleContext(manager);

        StatusListenerConfigHelper.installIfAsked(ctx);

        List<StatusListener> added = manager.getAddedListeners();
        assertThat("Exactly one listener should be added", added, hasSize(1));
        assertThat("Listener must be an OnConsoleStatusListener",
                added.get(0), instanceOf(OnConsoleStatusListener.class));

        // OnConsoleStatusListener implements LifeCycle – verify it started
        LifeCycle lc = (LifeCycle) added.get(0);
        assertTrue("OnConsoleStatusListener should be started", lc.isStarted());
    }

    // -----------------------------------------------------------------
    // 3. installIfAsked – custom listener class name
    // -----------------------------------------------------------------
    @Test
    public void installIfAsked_CustomClass_ShouldInstantiateAndStartListener() {
        String className = TestStatusListener.class.getName();
        System.setProperty(PROP_KEY, className);

        RecordingStatusManager manager = new RecordingStatusManager(true);
        SimpleContext ctx = new SimpleContext(manager);

        StatusListenerConfigHelper.installIfAsked(ctx);

        List<StatusListener> added = manager.getAddedListeners();
        assertThat("Exactly one listener should be added", added, hasSize(1));
        assertThat("Listener must be of type TestStatusListener",
                added.get(0), instanceOf(TestStatusListener.class));

        TestStatusListener listener = (TestStatusListener) added.get(0);
        assertTrue("Context should have been injected into the listener", listener.isContextSet());
        assertTrue("Listener should have been started", listener.isStartedFlag());
    }

    // -----------------------------------------------------------------
    // 4. addOnConsoleListenerInstance – successful addition
    // -----------------------------------------------------------------
    @Test
    public void addOnConsoleListenerInstance_AddSucceeds_ShouldStartListener() {
        RecordingStatusManager manager = new RecordingStatusManager(true);
        SimpleContext ctx = new SimpleContext(manager);
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();

        // pre‑condition: listener not started
        assertFalse("Listener must not be started before the call", consoleListener.isStarted());

        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, consoleListener);

        // verify it was added
        List<StatusListener> added = manager.getAddedListeners();
        assertThat(added, hasSize(1));
        assertSame("The same instance should have been added", consoleListener, added.get(0));

        // verify it was started
        assertTrue("Listener should be started after successful addition", consoleListener.isStarted());
    }

    // -----------------------------------------------------------------
    // 5. addOnConsoleListenerInstance – addition rejected (add returns false)
    // -----------------------------------------------------------------
    @Test
    public void addOnConsoleListenerInstance_AddFails_ShouldNotStartListener() {
        RecordingStatusManager manager = new RecordingStatusManager(false); // simulate failure
        SimpleContext ctx = new SimpleContext(manager);
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();

        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, consoleListener);

        // listener should be added (the manager records it) but not started
        List<StatusListener> added = manager.getAddedListeners();
        assertThat(added, hasSize(1));
        assertSame(consoleListener, added.get(0));

        assertFalse("Listener must NOT be started when manager.add() returns false",
                consoleListener.isStarted());
    }
}
