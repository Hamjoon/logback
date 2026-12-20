package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class StatusListenerConfigHelperTest {

    /** Simple {@link Context} implementation that delegates to a {@link TestStatusManager}. */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private String name;

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests; they are
        // implemented as no‑ops or trivial getters/setters.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Minimal {@link StatusManager} that records the last listener added
     * and can be instructed whether {@code add()} should return {@code true}
     * or {@code false}.
     */
    private static class TestStatusManager implements StatusManager {

        private StatusListener lastAdded;
        private boolean resultForAdd = true; // default – mimic successful addition

        void setResultForAdd(boolean result) {
            this.resultForAdd = result;
        }

        StatusListener getLastAdded() {
            return lastAdded;
        }

        @Override
        public boolean add(StatusListener listener) {
            this.lastAdded = listener;
            return resultForAdd;
        }

        // The remaining methods of StatusManager are not required for the tests.
        @Override public void add(ch.qos.logback.core.status.Status status) {}
        @Override public void add(ch.qos.logback.core.status.OnErrorConsoleStatusListener listener) {}
        @Override public void add(ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void clear() {}
        @Override public void reset() {}
    }

    private static final String ORIGINAL_PROPERTY = System.getProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

    @Before
    public void setUp() {
        // Ensure a clean environment before each test.
        if (ORIGINAL_PROPERTY != null) {
            System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, ORIGINAL_PROPERTY);
        } else {
            System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
        }
    }

    @After
    public void tearDown() {
        // Restore original system property value.
        if (ORIGINAL_PROPERTY != null) {
            System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, ORIGINAL_PROPERTY);
        } else {
            System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
        }
    }

    @Test
    public void testInstallIfAsked_WithSysout_AddsOnConsoleListener() {
        // Arrange
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);
        TestContext ctx = new TestContext();

        // Act
        StatusListenerConfigHelper.installIfAsked(ctx);

        // Assert
        StatusListener added = ((TestStatusManager) ctx.getStatusManager()).getLastAdded();
        assertNotNull("A listener should have been added", added);
        assertTrue("Added listener must be an instance of OnConsoleStatusListener",
                added instanceof OnConsoleStatusListener);

        // The listener should have received the context.
        ContextAware ca = (ContextAware) added;
        assertSame("Context must be set on the listener", ctx, ca.getContext());

        // Since the mock StatusManager returned true, the listener must be started.
        assertTrue("Listener should be started after successful addition",
                ((LifeCycle) added).isStarted());
    }

    @Test
    public void testInstallIfAsked_WithEmptyProperty_DoesNothing() {
        // Arrange
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
        TestContext ctx = new TestContext();

        // Act
        StatusListenerConfigHelper.installIfAsked(ctx);

        // Assert
        StatusListener added = ((TestStatusManager) ctx.getStatusManager()).getLastAdded();
        assertNull("No listener should be added when property is missing/empty", added);
    }

    @Test
    public void testAddOnConsoleListenerInstance_AddsAndStartsListener() {
        // Arrange
        TestContext ctx = new TestContext();
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act
        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, listener);

        // Assert
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertSame("The listener added to the StatusManager must be the same instance supplied",
                listener, sm.getLastAdded());

        // Context must be set.
        assertSame("Listener must have received the context", ctx, ((ContextAware) listener).getContext());

        // Listener must be started because add() returned true.
        assertTrue("Listener should be started after successful addition",
                ((LifeCycle) listener).isStarted());
    }

    @Test
    public void testAddOnConsoleListenerInstance_DoesNotStartWhenAddReturnsFalse() {
        // Arrange
        TestContext ctx = new TestContext();
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        sm.setResultForAdd(false); // simulate a StatusManager that rejects the listener
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act
        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, listener);

        // Assert
        assertSame("Listener must still be the one added to the manager", listener, sm.getLastAdded());
        assertFalse("Listener must NOT be started when add() returns false",
                ((LifeCycle) listener).isStarted());
    }

    @Test
    public void testInstallIfAsked_WithStdout_AddsOnConsoleListener() {
        // Arrange
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);
        TestContext ctx = new TestContext();

        // Act
        StatusListenerConfigHelper.installIfAsked(ctx);

        // Assert
        StatusListener added = ((TestStatusManager) ctx.getStatusManager()).getLastAdded();
        assertNotNull("Listener should be added for STDOUT keyword", added);
        assertTrue("Listener must be an OnConsoleStatusListener for STDOUT",
                added instanceof OnConsoleStatusListener);
    }
}
