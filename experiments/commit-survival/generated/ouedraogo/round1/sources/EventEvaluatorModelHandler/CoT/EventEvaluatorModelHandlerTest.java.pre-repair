package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Unit tests for {@link EventEvaluatorModelHandler}.
 *
 * The tests instantiate real objects (no Mockito) and cover:
 *   • normal handling with a valid evaluator class
 *   • missing class attribute with no default
 *   • invalid class name
 *   • post‑handle behaviour when the object on the stack is not the evaluator
 *   • verification that a LifeCycle evaluator is started and stored in the evaluator map
 */
public class EventEvaluatorModelHandlerTest {

    /* --------------------------------------------------------------------- *
     * Helper classes                                                       *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return this; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    public static class TestEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void addStatus(Status status) { }

        @Override public void addInfo(String msg) { }

        @Override public void addInfo(String msg, Throwable ex) { }

        @Override public void addWarn(String msg) { }

        @Override public void addWarn(String msg, Throwable ex) { }

        @Override public void addError(String msg) { }

        @Override public void addError(String msg, Throwable ex) { }

        @Override public boolean evaluate(Object event) { return false; }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Utility to set private fields via reflection (used for the model). */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     * 1. Basic constructor / supported model class                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        assertNotNull(handler);
        assertEquals(EventEvaluatorModel.class, handler.getSupportedModelClass());
    }

    /* --------------------------------------------------------------------- *
     * 2. makeInstance static factory                                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = EventEvaluatorModelHandler.makeInstance(ctx, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof EventEvaluatorModelHandler);
    }

    /* --------------------------------------------------------------------- *
     * 3. Successful handling with a valid evaluator class                  *
     * --------------------------------------------------------------------- */

    @Test
    public void testHandleWithValidClassAndName() throws Exception {
        // ----- prepare context & evaluator map -----
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        // ----- MIC -----
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // ----- model with className & name -----
        EventEvaluatorModel model = new EventEvaluatorModel();
        setField(model, "className", TestEvaluator.class.getName()); // set class attribute
        setField(model, "name", "myEval");                           // set evaluator name
        setField(model, "tag", "evaluator");                         // tag is used only for defaults

        // ----- handler -----
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // after handle the evaluator must be on the MIC object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof TestEvaluator);
        TestEvaluator evaluator = (TestEvaluator) top;
        assertEquals("myEval", evaluator.getName());

        // ----- postHandle -----
        handler.postHandle(mic, model);

        // evaluator should have been started (LifeCycle)
        assertTrue(evaluator.isStarted());

        // evaluator must have been removed from the stack
        assertTrue(mic.isObjectStackEmpty());

        // evaluator must be stored in the context map under its name
        assertSame(evaluator, evalMap.get("myEval"));
    }

    /* --------------------------------------------------------------------- *
     * 4. Missing class attribute and no default -> error path               *
     * --------------------------------------------------------------------- */

    @Test
    public void testHandleMissingClassAttributeNoDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Ensure the DefaultNestedComponentRegistry returns null for the tag
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        // (registry is empty → findDefaultComponentTypeByTag returns null)

        EventEvaluatorModel model = new EventEvaluatorModel();
        setField(model, "className", null); // no class attribute
        setField(model, "name", "noClassEval");
        setField(model, "tag", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // No object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must return early – map stays empty
        handler.postHandle(mic, model);
        assertTrue(evalMap.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 5. Invalid class name – instantiation failure                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testHandleWithInvalidClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModel model = new EventEvaluatorModel();
        setField(model, "className", "non.existent.ClassName");
        setField(model, "name", "badEval");
        setField(model, "tag", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // Invalid class → nothing pushed
        assertTrue(mic.isObjectStackEmpty());

        // postHandle should do nothing
        handler.postHandle(mic, model);
        assertTrue(evalMap.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 6. postHandle when another object is on top of the stack               *
     * --------------------------------------------------------------------- */

    @Test
    public void testPostHandleWithMismatchedTopObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModel model = new EventEvaluatorModel();
        setField(model, "className", TestEvaluator.class.getName());
        setField(model, "name", "mismatchEval");
        setField(model, "tag", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // push a dummy object after the evaluator – this simulates a stack mismatch
        mic.pushObject(new Object());

        // now call postHandle – it should detect the mismatch and leave the evaluator on the stack
        handler.postHandle(mic, model);

        // the evaluator is still on the stack (top is the dummy object we pushed earlier)
        assertFalse(mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertTrue(top instanceof Object && !(top instanceof TestEvaluator));

        // because of the mismatch the evaluator must NOT have been stored in the map
        assertTrue(evalMap.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 7. Verify that evaluator name substitution works (using MIC properties)
     * --------------------------------------------------------------------- */

    @Test
    public void testEvaluatorNameSubstitution() throws Exception {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("evalName", "substitutedName");

        EventEvaluatorModel model = new EventEvaluatorModel();
        setField(model, "className", TestEvaluator.class.getName());
        setField(model, "name", "${evalName}"); // name contains a property reference
        setField(model, "tag", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);
        handler.postHandle(mic, model);

        // after postHandle the evaluator should be stored under the substituted name
        assertTrue(evalMap.containsKey("substitutedName"));
        EventEvaluator<?> stored = evalMap.get("substitutedName");
        assertNotNull(stored);
        assertEquals("substitutedName", stored.getName());
    }
}
