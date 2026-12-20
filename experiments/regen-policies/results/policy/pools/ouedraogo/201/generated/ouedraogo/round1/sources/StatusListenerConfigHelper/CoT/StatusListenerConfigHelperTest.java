package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelperTest {

    /** Simple in‑memory implementation of {@link StatusManager} used only for the tests. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<StatusListener> addedListeners = new ArrayList<>();

        /**
         * The real Logback {@code StatusManager} returns {@code true}
         * when the listener was really added.  For the purpose of the
         * tests we always return {@code true}.
         */
        @Override
        public boolean add(StatusListener listener) {
            addedListeners.add(listener);
            return true;
        }

        /** Helper to retrieve listeners that have been added. */
        List<StatusListener> getAddedListeners() {
            return Collections.unmodifiableList(addedListeners);
        }

        // -----------------------------------------------------------------
        // The rest of the methods of StatusManager are not needed for these
        // tests; they are implemented as no‑ops or stub returns.
        // -----------------------------------------------------------------
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return addedListeners.size(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Minimal {@link Context} implementation that returns our {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name;

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // PropertyContainer methods (inherited from Context) are already covered.
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    @After
    public void tearDown() {
        // Clear the system property that might have been set by a test.
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    // -----------------------------------------------------------------
    //  Public method signatures extracted from StatusListenerConfigHelper
    // -----------------------------------------------------------------
    // public static void installIfAsked(Context context)
    // static public void addOnConsoleListenerInstance(Context context,
    //                                                   OnConsoleStatusListener onConsoleStatusListener)

    // -----------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testInstallIfAsked_NoSystemProperty_NoListenerAdded() {
        // No system property set
        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue("No listeners should have been added", sm.getAddedListeners().isEmpty());
    }

    @Test
    public void testInstallIfAsked_EmptySystemProperty_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   ");
        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue("Empty/blank property should be ignored", sm.getAddedListeners().isEmpty());
    }

    @Test
    public void testInstallIfAsked_StdoutAddsOnConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);
        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        assertEquals("Exactly one listener should be added", 1, sm.getAddedListeners().size());
        StatusListener added = sm.getAddedListeners().get(0);
        assertThat(added, instanceOf(OnConsoleStatusListener.class));

        // Verify that the listener received the context and was started.
        OnConsoleStatusListener consoleListener = (OnConsoleStatusListener) added;
        assertSame("Listener must hold the same context instance", context, ((ContextAware) consoleListener).getContext());
        assertTrue("Listener should be started (LifeCycle)", ((LifeCycle) consoleListener).isStarted());
    }

    @Test
    public void testInstallIfAsked_ValidCustomListenerAddsListener() {
        // Use the fully‑qualified class name of OnErrorConsoleStatusListener
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                OnErrorConsoleStatusListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        assertEquals(1, sm.getAddedListeners().size());
        StatusListener added = sm.getAddedListeners().get(0);
        assertThat(added, instanceOf(OnErrorConsoleStatusListener.class));

        // Check that the context was set and that the LifeCycle started.
        OnErrorConsoleStatusListener listener = (OnErrorConsoleStatusListener) added;
        assertSame(context, ((ContextAware) listener).getContext());
        assertTrue(((LifeCycle) listener).isStarted());
    }

    @Test
    public void testInstallIfAsked_InvalidClassName_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                "non.existent.FakeStatusListener");

        // The method should swallow the exception and simply not add anything.
        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        assertTrue("Invalid class name must not result in a listener", sm.getAddedListeners().isEmpty());
    }

    // -----------------------------------------------------------------
    //  Tests for addOnConsoleListenerInstance
    // -----------------------------------------------------------------

    @Test
    public void testAddOnConsoleListenerInstance_AddsAndStartsListener() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Preconditions: listener is not started yet
        assertFalse("Listener should be not started before adding", ((LifeCycle) listener).isStarted());

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAddedListeners().size());
        assertSame("The same listener instance must be stored", listener, sm.getAddedListeners().get(0));

        // Verify that the listener now holds the context and is started.
        assertSame(context, ((ContextAware) listener).getContext());
        assertTrue(((LifeCycle) listener).isStarted());
    }

    // -----------------------------------------------------------------
    //  Edge‑case / defensive tests
    // -----------------------------------------------------------------

    @Test
    public void testAddOnConsoleListenerInstance_NullListener_ThrowsNPE() {
        try {
            StatusListenerConfigHelper.addOnConsoleListenerInstance(context, null);
            fail("Expected NullPointerException when passing null listener");
        } catch (NullPointerException expected) {
            // Expected outcome
        }
    }

    @Test
    public void testInstallIfAsked_ListenerClassIsCaseInsensitive() {
        // Use lower‑case "sysout" – the code uses equalsIgnoreCase
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "sysout");
        StatusListenerConfigHelper.installIfAsked(context);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        assertEquals(1, sm.getAddedListeners().size());
        assertThat(sm.getAddedListeners().get(0), instanceOf(OnConsoleStatusListener.class));
    }
}
