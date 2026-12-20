package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }

        // The remaining Context methods are not needed for the current tests.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Minimal {@link StatusManager} implementation that records added listeners
     *  and {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<StatusListener> addedListeners = new ArrayList<>();
        private final List<Status> recordedStatuses = new ArrayList<>();
        private Boolean addResult = Boolean.TRUE; // default to “effectively added”

        /** Allows a test to decide what {@code add(StatusListener)} should return. */
        void setAddResult(Boolean result) {
            this.addResult = result;
        }

        Boolean getAddResult() {
            return addResult;
        }

        public List<StatusListener> getAddedListeners() {
            return addedListeners;
        }

        public List<Status> getRecordedStatuses() {
            return recordedStatuses;
        }

        // Method used by StatusListenerModelHandler
        public Boolean add(StatusListener listener) {
            addedListeners.add(listener);
            return addResult;
        }

        // Method used by ContextAwareBase (via addInfo/addWarn/etc.)
        public void add(Status status) {
            recordedStatuses.add(status);
        }
    }

    /** A concrete {@link StatusListener} that also implements {@link ContextAware}
     *  and {@link LifeCycle} so that the handler can exercise those code paths. */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        @Override public void setContext(Context context) {
            this.context = context;
        }

        @Override public Context getContext() {
            return context;
        }

        @Override public void start() {
            started = true;
        }

        @Override public void stop() { /* no‑op */ }

        @Override public boolean isStarted() {
            return started;
        }
    }

    /** Subclass of {@link StatusListenerModel} exposing a setter for the class name. */
    public static class TestStatusListenerModel extends StatusListenerModel {
        private String className;

        public TestStatusListenerModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }

        public void setClassName(String className) {
            this.className = className;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private StatusListenerModelHandler createHandler(SimpleContext ctx) {
        return new StatusListenerModelHandler(ctx);
    }

    private ModelInterpretationContext createMic(SimpleContext ctx) {
        return new ModelInterpretationContext(ctx);
    }

    private void assertStatusContains(SimpleStatusManager sm, String level, String msgPart) {
        boolean found = sm.getRecordedStatuses().stream()
                .anyMatch(s -> s.getLevel().toString().equalsIgnoreCase(level)
                        && s.getMessage().contains(msgPart));
        assertTrue("Expected a " + level + " status containing \"" + msgPart + "\"", found);
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler);
        // verify the handler holds the same context (indirectly via getContext())
        assertEquals(ctx, ((StatusListenerModelHandler) handler).getContext());
    }

    @Test
    public void testHandleWithEmptyClassNameSetsErrorFlag() throws Exception {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("");

        handler.handle(mic, model);

        // The handler should have set its private inError flag to true.
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(handler));

        // No object should have been pushed onto the MIC stack.
        assertTrue(mic.isObjectStackEmpty());

        // An error status should have been recorded.
        assertStatusContains((SimpleStatusManager) ctx.getStatusManager(),
                "ERROR", "Empty class name for StatusListener");
    }

    @Test
    public void testHandleCreatesListenerAndPushesObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel(TestStatusListener.class.getName());

        handler.handle(mic, model);

        // Verify that the listener instance was created and stored.
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        Object listenerObj = listenerField.get(handler);
        assertNotNull(listenerObj);
        assertTrue(listenerObj instanceof TestStatusListener);
        TestStatusListener listener = (TestStatusListener) listenerObj;

        // The listener should have received the context.
        assertEquals(ctx, listener.getContext());

        // The MIC stack should contain the listener on top.
        assertFalse(mic.isObjectStackEmpty());
        assertSame(listener, mic.peekObject());

        // The addInfo message should have been recorded.
        assertStatusContains((SimpleStatusManager) ctx.getStatusManager(),
                "INFO", "Added status listener of type");
    }

    @Test
    public void testPostHandleStartsLifecycleAndPopsObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel(TestStatusListener.class.getName());

        // handle phase – creates and pushes listener
        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) mic.peekObject();

        // postHandle phase – should start lifecycle and pop
        handler.postHandle(mic, model);

        assertTrue(listener.isStarted());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleDoesNotStartWhenEffectivelyAddedIsFalse() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ((SimpleStatusManager) ctx.getStatusManager()).setAddResult(Boolean.FALSE);
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel(TestStatusListener.class.getName());

        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) mic.peekObject();

        handler.postHandle(mic, model);

        // Listener should NOT have been started because effectivelyAdded == false
        assertFalse(listener.isStarted());
        // The listener must still be popped from the stack.
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenObjectNotOnTopOfStack() throws Exception {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel(TestStatusListener.class.getName());

        // Normal handle – pushes the listener.
        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) mic.peekObject();

        // Push a dummy object on top to create a mismatch.
        Object dummy = new Object();
        mic.pushObject(dummy);

        // Now invoke postHandle – it should emit a WARN and *not* pop the listener.
        handler.postHandle(mic, model);

        // Verify warning was added.
        assertStatusContains((SimpleStatusManager) ctx.getStatusManager(),
                "WARN", "The object at the of the stack is not the statusListener");

        // The dummy object must still be on top of the stack.
        assertSame(dummy, mic.peekObject());

        // The listener must still be present underneath.
        mic.popObject(); // remove dummy
        assertSame(listener, mic.peekObject());
    }

    @Test
    public void testHandleInstantiationFailureSetsErrorAndThrows() {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = createHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        // Use a class name that does not exist.
        TestStatusListenerModel model = new TestStatusListenerModel("non.existing.ClassName");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException");
        } catch (ModelHandlerException e) {
            // Expected path.
        } catch (Exception e) {
            fail("Expected ModelHandlerException, got: " + e);
        }

        // Verify the private inError flag is true.
        try {
            java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
            f.setAccessible(true);
            assertTrue((Boolean) f.get(handler));
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }

        // An error status should have been recorded.
        assertStatusContains((SimpleStatusManager) ctx.getStatusManager(),
                "ERROR", "Could not create an StatusListener");
    }
}
