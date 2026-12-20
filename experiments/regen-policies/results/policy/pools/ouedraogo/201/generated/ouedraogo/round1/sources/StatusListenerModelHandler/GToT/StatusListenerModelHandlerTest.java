package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction and basic behaviour</li>
 *   <li>normal handling of a valid {@link StatusListener}</li>
 *   <li>edge cases such as empty class name and class‑loading failures</li>
 *   <li>post‑handle logic (LifeCycle start, stack consistency, warning on mismatch)</li>
 * </ul>
 *
 * No external mocking framework is used – all collaborators are simple concrete
 * test doubles defined inside this file.
 */
public class StatusListenerModelHandlerTest {

    /* ---------------------------------------------------------- *
     *  Test doubles for the Logback interfaces used by the SUT   *
     * ---------------------------------------------------------- */

    /** Minimal {@link Context} implementation used by the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple {@link StatusManager} that records statuses for verification. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The real interface contains many more methods – they are not required for the tests.
        @Override public void add(StatusListener listener) { /* no‑op */ }
        @Override public void add(StatusListener listener, int level) { /* no‑op */ }
        @Override public void add(StatusListener listener, int level, boolean add) { /* no‑op */ }
        @Override public void add(Status status, int level) { /* no‑op */ }
        @Override public void add(Status status, int level, boolean add) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status) { /* no‑op */ }
        @Override public void add(Status status, int level, boolean add) { /* no‑op */ }
        @Override public void add(StatusListener listener, int level, boolean add) { /* no‑op */ }
        @Override public boolean add(StatusListener listener, int level) { return false; }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public boolean add(Status status, int level) { return false; }
        @Override public boolean add(Status status) { return false; }
        @Override public boolean isErrorFree() { return true; }
        @Override public boolean isErrorFree(int level) { return true; }
        @Override public List<Status> getCopyOfStatusList(int level) { return new ArrayList<>(); }
        @Override public List<Status> getCopyOfStatusList(String loggerName) { return new ArrayList<>(); }
        @Override public List<Status> getCopyOfStatusList(int level, String loggerName) { return new ArrayList<>(); }
        @Override public List<Status> getCopyOfStatusList(String loggerName, int level) { return new ArrayList<>(); }
        @Override public void clear() { statuses.clear(); }
        @Override public void add(StatusListener listener, int level, boolean add, boolean recursive) { /* no‑op */ }
        @Override public void add(StatusListener listener, boolean add) { /* no‑op */ }
        @Override public boolean add(StatusListener listener, boolean add, int level) { return false; }
        @Override public boolean add(StatusListener listener, boolean add, int level, boolean recursive) { return false; }
        @Override public boolean add(StatusListener listener, int level, boolean add, boolean recursive) { return false; }
        @Override public void add(StatusListener listener, int level, boolean add, boolean recursive, boolean filter) { /* no‑op */ }
        @Override public boolean add(StatusListener listener, int level, boolean add, boolean recursive, boolean filter) { return false; }
    }

    /** Simple {@link StatusListener} with no extra behaviour. */
    public static class SimpleListener implements StatusListener {
        @Override public void addStatusEvent(Status status) { /* no‑op */ }
    }

    /** {@link StatusListener} that also implements {@link ContextAware}. */
    public static class ContextAwareListener implements StatusListener, ContextAware {
        private Context context;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addStatus(Status status) { /* no‑op */ }
    }

    /** {@link StatusListener} that also implements {@link LifeCycle}. */
    public static class LifeCycleListener implements StatusListener, LifeCycle {
        boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** {@link StatusListener} that implements both {@link ContextAware} and {@link LifeCycle}. */
    public static class FullFeaturedListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addStatus(Status status) { /* no‑op */ }
    }

    /** Minimal {@link StatusListenerModel} that lets us set the class name. */
    private static class TestStatusListenerModel extends StatusListenerModel {
        private final String className;

        TestStatusListenerModel(String className) {
            this.className = className;
        }

        @Override public String getClassName() {
            return className;
        }
    }

    private TestContext testContext;
    private ModelInterpretationContext mic;
    private StatusListenerModelHandler handler;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
        handler = new StatusListenerModelHandler(testContext);
    }

    /* ---------------------------------------------------------- *
     *  1.  Public API extraction – basic sanity checks            *
     * ---------------------------------------------------------- */

    @Test
    public void testConstructorAndSupportedModelClass() {
        assertNotNull(handler);
        assertEquals(StatusListenerModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        ModelHandlerBase instance = StatusListenerModelHandler.makeInstance(testContext, mic);
        assertTrue(instance instanceof StatusListenerModelHandler);
        assertEquals(testContext, ((StatusListenerModelHandler) instance).getContext());
    }

    /* ---------------------------------------------------------- *
     *  2.  Normal handling – a valid listener                     *
     * ---------------------------------------------------------- */

    @Test
    public void testHandleWithValidSimpleListener() throws Exception {
        String fqcn = SimpleListener.class.getName();
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);

        // internal state
        assertFalse(handler.inError);
        assertNotNull(handler.statusListener);
        assertTrue(handler.statusListener instanceof SimpleListener);
        assertTrue(handler.isEffectivelyAdded());

        // the listener must be on the MIC stack
        assertSame(handler.statusListener, mic.peekObject());
    }

    @Test
    public void testHandleWithContextAwareListenerSetsContext() throws Exception {
        String fqcn = ContextAwareListener.class.getName();
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);

        assertTrue(handler.statusListener instanceof ContextAwareListener);
        ContextAwareListener ca = (ContextAwareListener) handler.statusListener;
        assertSame(testContext, ca.getContext());
    }

    @Test
    public void testHandleWithLifeCycleListenerStartsOnPostHandle() throws Exception {
        String fqcn = LifeCycleListener.class.getName();
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);
        // before postHandle the listener must not be started
        LifeCycleListener lc = (LifeCycleListener) handler.statusListener;
        assertFalse(lc.isStarted());

        handler.postHandle(mic, model);
        // after postHandle start() should have been invoked
        assertTrue(lc.isStarted());
        // stack must be cleaned
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleWithFullFeaturedListenerBothContextAwareAndLifeCycle() throws Exception {
        String fqcn = FullFeaturedListener.class.getName();
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);

        FullFeaturedListener ff = (FullFeaturedListener) handler.statusListener;
        assertSame(testContext, ff.getContext());
        assertFalse(ff.isStarted());

        handler.postHandle(mic, model);
        assertTrue(ff.isStarted());
        assertTrue(mic.isObjectStackEmpty());
    }

    /* ---------------------------------------------------------- *
     *  3.  Edge cases – empty class name & class‑loading failure *
     * ---------------------------------------------------------- */

    @Test
    public void testHandleWithEmptyClassNameSetsErrorAndStopsProcessing() throws Exception {
        TestStatusListenerModel model = new TestStatusListenerModel("   "); // all spaces

        handler.handle(mic, model);

        assertTrue(handler.inError);
        assertNull(handler.statusListener);
        // No object should be pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleWithNonExistentClassThrowsExceptionAndSetsError() throws Exception {
        TestStatusListenerModel model = new TestStatusListenerModel("com.example.DoesNotExist");

        try {
            handler.handle(mic, model);
        } finally {
            assertTrue(handler.inError);
            assertNull(handler.statusListener);
        }
    }

    /* ---------------------------------------------------------- *
     *  4.  postHandle edge cases                                  *
     * ---------------------------------------------------------- */

    @Test
    public void testPostHandleDoesNothingWhenInError() {
        // force error state
        handler.inError = true;
        // push a dummy object to see that it is untouched
        Object dummy = new Object();
        mic.pushObject(dummy);

        handler.postHandle(mic, new TestStatusListenerModel(SimpleListener.class.getName()));

        // stack must remain unchanged
        assertEquals(dummy, mic.peekObject());
    }

    @Test
    public void testPostHandleWarnsWhenStackTopIsNotListener() throws Exception {
        // normal handle first
        TestStatusListenerModel model = new TestStatusListenerModel(SimpleListener.class.getName());
        handler.handle(mic, model);

        // replace the top of the stack with a different object
        mic.popObject();
        Object other = new Object();
        mic.pushObject(other);

        // capture warning via the TestStatusManager
        TestStatusManager sm = (TestStatusManager) testContext.getStatusManager();

        handler.postHandle(mic, model);

        // after postHandle the stack should still contain the foreign object
        assertEquals(other, mic.peekObject());

        // verify that a warning status was recorded
        boolean warningFound = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN);
        assertTrue("A warning should have been added", warningFound);
    }

    /* ---------------------------------------------------------- *
     *  Helper assertions (package‑private fields)                *
     * ---------------------------------------------------------- */

    // The following tests access package‑private fields of the SUT.
    // They are placed here to keep the test file self‑contained.

    @Test
    public void testIsEffectivelyAddedWhenNull() throws Exception {
        // Reset the handler to initial state (effectivelyAdded == null)
        StatusListenerModelHandler fresh = new StatusListenerModelHandler(testContext);
        // Use reflection to call the private method (or just rely on public behaviour)
        // The public postHandle uses isEffectivelyAdded internally; we can verify that
        // no start() is attempted when effectivelyAdded is null.
        TestStatusListenerModel model = new TestStatusListenerModel(LifeCycleListener.class.getName());
        fresh.handle(mic, model); // this will set effectivelyAdded to true
        // now manually null it
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        f.setAccessible(true);
        f.set(fresh, null);
        // push the listener again
        mic.pushObject(fresh.statusListener);
        // call postHandle – should not throw and should not start the listener
        fresh.postHandle(mic, model);
        LifeCycleListener lc = (LifeCycleListener) fresh.statusListener;
        assertFalse(lc.isStarted());
    }
}
