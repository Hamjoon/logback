package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /* -------------------------------------------------------------
     * Simple concrete implementations required for the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores objects and a
     *  {@link StatusManager} that records all status messages. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that only records the message text. */
    static class SimpleStatusManager implements StatusManager {

        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) {
            if (status == null) return;
            switch (status.getLevel()) {
                case Status.INFO: infos.add(status.getMessage()); break;
                case Status.WARN: warns.add(status.getMessage()); break;
                case Status.ERROR: errors.add(status.getMessage()); break;
                default: /* ignore */ break;
            }
        }
        // Unused methods – provide no‑op implementations
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg); }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i, int i1) { return Collections.emptyList(); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void clear() {}
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    static class SimpleEventEvaluator implements EventEvaluator<Object>, LifeCycle {

        private String name;
        private Context context;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return false; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Test‑specific {@link DefaultNestedComponentRegistry} that can be
     *  pre‑programmed to return a class name for a given tag. */
    static class TestDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {
        private final Map<String, String> tagToClass = new HashMap<>();

        void addDefault(String tag, String className) {
            tagToClass.put(tag, className);
        }

        @Override
        public String findDefaultComponentTypeByTag(String tagName) {
            return tagToClass.get(tagName);
        }
    }

    /** {@link ModelInterpretationContext} that returns our test registry. */
    static class TestModelInterpretationContext extends ModelInterpretationContext {

        private final TestDefaultNestedComponentRegistry testRegistry = new TestDefaultNestedComponentRegistry();

        TestModelInterpretationContext(Context context) {
            super(context);
        }

        TestDefaultNestedComponentRegistry getTestRegistry() {
            return testRegistry;
        }

        @Override
        public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return testRegistry;
        }
    }

    /** Helper to create an {@link EventEvaluatorModel} with the required
     *  fields set via reflection (the real class does not expose setters). */
    private EventEvaluatorModel createModel(String className, String name, String tag) throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        // setClassName
        java.lang.reflect.Field fClass = EventEvaluatorModel.class.getDeclaredField("className");
        fClass.setAccessible(true);
        fClass.set(model, className);
        // setName (inherited from NamedComponentModel)
        java.lang.reflect.Field fName = EventEvaluatorModel.class.getSuperclass().getDeclaredField("name");
        fName.setAccessible(true);
        fName.set(model, name);
        // setTag (inherited from Model)
        java.lang.reflect.Field fTag = Model.class.getDeclaredField("tag");
        fTag.setAccessible(true);
        fTag.set(model, tag);
        return model;
    }

    /* -------------------------------------------------------------
     * 1. makeInstance & supported model class
     * ------------------------------------------------------------- */
    @Test
    public void testMakeInstanceAndSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase mh = EventEvaluatorModelHandler.makeInstance(ctx, null);
        assertNotNull(mh);
        assertTrue(mh instanceof EventEvaluatorModelHandler);
        assertEquals(EventEvaluatorModel.class, mh.getSupportedModelClass());
    }

    /* -------------------------------------------------------------
     * 2. handle – missing class name and no default → error
     * ------------------------------------------------------------- */
    @Test
    public void testHandleMissingClassNameNoDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        // registry returns null → no default class name
        EventEvaluatorModel model = createModel(null, "myEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        handler.handle(mic, model);
        assertTrue(handler.inError);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(2, sm.errors.size()); // two error messages added in handle()
        assertTrue(sm.errors.get(0).contains("Mandatory"));
    }

    /* -------------------------------------------------------------
     * 3. handle – missing class name but default provided
     * ------------------------------------------------------------- */
    @Test
    public void testHandleMissingClassNameWithDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        mic.getTestRegistry().addDefault("evaluator", SimpleEventEvaluator.class.getName());

        EventEvaluatorModel model = createModel(null, "myEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.evaluator);
        assertEquals("myEval", handler.evaluator.getName());
        assertSame(handler.evaluator, mic.peekObject());
    }

    /* -------------------------------------------------------------
     * 4. handle – class name supplied (via import)
     * ------------------------------------------------------------- */
    @Test
    public void testHandleWithClassNameAndImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        // we use an alias "myAlias" that maps to SimpleEventEvaluator
        mic.addImport("myAlias", SimpleEventEvaluator.class.getName());

        EventEvaluatorModel model = createModel("myAlias", "eval2", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.evaluator);
        assertEquals("eval2", handler.evaluator.getName());
        assertSame(handler.evaluator, mic.peekObject());
    }

    /* -------------------------------------------------------------
     * 5. handle – class instantiation failure
     * ------------------------------------------------------------- */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        // bogus class name
        EventEvaluatorModel model = createModel("non.existent.Class", "badEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        handler.handle(mic, model);
        assertTrue(handler.inError);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.errors.size());
        assertTrue(sm.errors.get(0).contains("Could not create evaluator"));
    }

    /* -------------------------------------------------------------
     * 6. postHandle – normal flow (evaluator implements LifeCycle)
     * ------------------------------------------------------------- */
    @Test
    public void testPostHandleSuccess() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // prepare evaluator map in the context
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, map);

        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        EventEvaluatorModel model = createModel(SimpleEventEvaluator.class.getName(), "e1", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        // first handle to push evaluator on the stack
        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertTrue(handler.evaluator instanceof LifeCycle);
        SimpleEventEvaluator eval = (SimpleEventEvaluator) handler.evaluator;
        assertFalse(eval.isStarted());

        handler.postHandle(mic, model);
        // LifeCycle start must have been called
        assertTrue(eval.isStarted());

        // evaluator must have been removed from the stack
        assertTrue(mic.isObjectStackEmpty());

        // evaluator must be stored in the evaluator map
        assertSame(eval, map.get("e1"));
    }

    /* -------------------------------------------------------------
     * 7. postHandle – stack top is NOT the evaluator (warn case)
     * ------------------------------------------------------------- */
    @Test
    public void testPostHandleStackMismatch() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, new HashMap<String, EventEvaluator<?>>());

        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        EventEvaluatorModel model = createModel(SimpleEventEvaluator.class.getName(), "e2", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);
        // push a dummy object so the top of the stack is not the evaluator
        mic.pushObject(new Object());

        handler.postHandle(mic, model);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.warns.size());
        assertTrue(sm.warns.get(0).contains("The object on the top the of the stack"));
    }

    /* -------------------------------------------------------------
     * 8. postHandle – missing evaluator map in context (error case)
     * ------------------------------------------------------------- */
    @Test
    public void testPostHandleMissingEvaluatorMap() throws Exception {
        SimpleContext ctx = new SimpleContext(); // no map placed
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        EventEvaluatorModel model = createModel(SimpleEventEvaluator.class.getName(), "e3", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);
        // now call postHandle – it should report an error about missing map
        handler.postHandle(mic, model);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.errors.size());
        assertTrue(sm.errors.get(0).contains("Could not find EvaluatorMap"));
    }

    /* -------------------------------------------------------------
     * 9. postHandle – handler already in error → early return
     * ------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenHandlerInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        // force error state
        handler.inError = true;
        // push a dummy object to verify that postHandle does nothing
        mic.pushObject(new Object());

        handler.postHandle(mic, null);
        // No new warnings or errors must be recorded
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.errors.isEmpty());
        assertTrue(sm.warns.isEmpty());
        // Stack must remain unchanged
        assertFalse(mic.isObjectStackEmpty());
    }
}
