/*
 * JUnit 4 test suite for {@link StatusListenerConfigHelper}.
 *
 * The tests cover:
 *   • installIfAsked – with no system property, with "sysout"/"stdout",
 *     and with a custom listener class name.
 *   • addOnConsoleListenerInstance – ensuring the listener is attached
 *     to the context and started.
 *
 * Real objects are used wherever possible.  A simple {@link Context}
 * implementation is provided together with a Mockito‑mocked
 * {@link StatusManager} so that we can verify interactions without
 * depending on the full Logback implementation.
 *
 * The test class follows the required format: it starts with
 * "###Test START##" and ends with "###Test END##".
 */
package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelperTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Context} implementation used only for the tests.
     * All methods that are not needed for the test simply return {@code null}
     * or a benign default value.
     */
    private static class SimpleContext implements Context {

        private final StatusManager statusManager;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        SimpleContext(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(propertyMap);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op (default method in the interface)
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // PropertyContainer (the super‑interface of Context) default methods
        // -----------------------------------------------------------------
        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(propertyMap);
        }
    }

    /**
     * Minimal {@link StatusListener} used for the custom‑class test.
     * It also implements {@link ContextAware} and {@link LifeCycle}
     * so that the helper class can exercise the full code path.
     */
    public static class DummyStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        // ----- ContextAware -------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        // ----- LifeCycle ----------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private StatusManager mockStatusManager;
    private Context testContext;

    @Before
    public void setUp() {
        // a Mockito mock for StatusManager – we only need the add(StatusListener) method
        mockStatusManager = mock(StatusManager.class);
        // make the mock behave like a well‑behaved manager (add returns true)
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(true);

        testContext = new SimpleContext(mockStatusManager);
    }

    @After
    public void tearDown() {
        // clear the system property that might have been set by a test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    // -------------------------------------------------------------------------
    // Tests for installIfAsked
    // -------------------------------------------------------------------------

    @Test
    public void installIfAsked_NoSystemProperty_DoesNotAddListener() {
        // Ensure the property is not set
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

        StatusListenerConfigHelper.installIfAsked(testContext);

        // verify that StatusManager.add was never invoked
        verify(mockStatusManager, never()).add(any(StatusListener.class));
    }

    @Test
    public void installIfAsked_SysoutString_AddsOnConsoleStatusListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);

        StatusListenerConfigHelper.installIfAsked(testContext);

        // Capture the listener that was added
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        StatusListener added = captor.getValue();
        assertNotNull("Listener should not be null", added);
        assertTrue("Listener should be an instance of OnConsoleStatusListener",
                added instanceof OnConsoleStatusListener);

        // OnConsoleStatusListener implements LifeCycle – verify it has been started
        assertTrue("OnConsoleStatusListener should be started",
                ((LifeCycle) added).isStarted());

        // Also verify that the listener received the context (ContextAware)
        assertEquals("Context should have been injected",
                testContext, ((ContextAware) added).getContext());
    }

    @Test
    public void installIfAsked_StdoutString_AddsOnConsoleStatusListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);

        StatusListenerConfigHelper.installIfAsked(testContext);

        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        StatusListener added = captor.getValue();
        assertTrue(added instanceof OnConsoleStatusListener);
        assertTrue(((LifeCycle) added).isStarted());
        assertEquals(testContext, ((ContextAware) added).getContext());
    }

    @Test
    public void installIfAsked_CustomClass_AddsAndStartsListener() throws Exception {
        // Use the fully‑qualified name of the inner test class
        String className = DummyStatusListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, className);

        StatusListenerConfigHelper.installIfAsked(testContext);

        // Capture the listener that was added
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        StatusListener added = captor.getValue();
        assertNotNull(added);
        assertTrue("Added listener should be DummyStatusListener", added instanceof DummyStatusListener);

        DummyStatusListener dummy = (DummyStatusListener) added;

        // verify that context was injected
        assertEquals("Context should be set on the listener", testContext, dummy.getContext());

        // verify that start() was invoked (LifeCycle)
        assertTrue("DummyStatusListener should have been started", dummy.isStarted());
    }

    // -------------------------------------------------------------------------
    // Tests for addOnConsoleListenerInstance
    // -------------------------------------------------------------------------

    @Test
    public void addOnConsoleListenerInstance_RegistersAndStartsListener() {
        // Create a spy so that we can verify start() and setContext()
        OnConsoleStatusListener listener = spy(new OnConsoleStatusListener());

        // The helper method should set the context, add the listener and start it
        StatusListenerConfigHelper.addOnConsoleListenerInstance(testContext, listener);

        // Verify setContext was called
        verify(listener, times(1)).setContext(testContext);
        // Verify the listener was added to the StatusManager
        verify(mockStatusManager, times(1)).add(listener);
        // Verify start() was called because the listener implements LifeCycle
        verify(listener, times(1)).start();
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks (optional)
    // -------------------------------------------------------------------------

    @Test
    public void addStatusListener_NullListener_IsHandledGracefully() throws Exception {
        // Directly invoke the private addStatusListener method via reflection
        // with a class name that cannot be instantiated (e.g., java.lang.String)
        // to force createListenerPerClassName to return null.
        String impossibleClass = "java.lang.String";

        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, impossibleClass);

        // The method should swallow the exception and not throw.
        // We just ensure that no interaction with the status manager occurs.
        StatusListenerConfigHelper.installIfAsked(testContext);
        verify(mockStatusManager, never()).add(any(StatusListener.class));
    }
}
