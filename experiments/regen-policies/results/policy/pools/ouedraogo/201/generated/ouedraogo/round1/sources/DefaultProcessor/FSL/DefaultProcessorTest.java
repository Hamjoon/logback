package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.DefaultProcessor.TraverseMethod;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultProcessor}.  The tests construct real
 * {@link Model}, {@link ModelHandlerBase} and {@link Context} objects – no
 * mocking of Logback library classes is performed.
 */
public class DefaultProcessorTest {

    /* --------------------------------------------------------------
     * Minimal implementations of library interfaces required for the
     * tests.  They deliberately do the bare minimum needed.
     * -------------------------------------------------------------- */
    static class MinimalContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final StatusManager statusManager = new MinimalStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    static class MinimalStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String s) { add(new SimpleStatus(s)); }
        @Override public void addInfo(String s, Throwable t) { add(new SimpleStatus(s, t)); }
        @Override public void addWarn(String s) { add(new SimpleStatus(s)); }
        @Override public void addWarn(String s, Throwable t) { add(new SimpleStatus(s, t)); }
        @Override public void addError(String s) { add(new SimpleStatus(s)); }
        @Override public void addError(String s, Throwable t) { add(new SimpleStatus(s, t)); }
        @Override public void addInfo(String s, int i) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addError(String s, int i) {}
        @Override public void addInfo(String s, Throwable t, int i) {}
        @Override public void addWarn(String s, Throwable t, int i) {}
        @Override public void addError(String s, Throwable t, int i) {}
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void addInfo(String s, Object o) {}
        @Override public void addInfo(String s, Object o, Throwable t) {}
        @Override public void addWarn(String s, Object o) {}
        @Override public void addWarn(String s, Object o, Throwable t) {}
        @Override public void addError(String s, Object o) {}
        @Override public void addError(String s, Object o, Throwable t) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int j) {}
    }

    static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable throwable) { this.message = message; this.throwable = throwable; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public String toString() { return message; }
    }

    /** Simple concrete Model used for the tests. */
    static class SimpleModel extends Model {
        private final List<Model> subModels = new ArrayList<>();
        private String tag = "simple";
        private int lineNumber = 0;
        private boolean skipped = false;
        private boolean handled = false;

        @Override public String getTag() { return tag; }
        @Override public void setTag(String tag) { this.tag = tag; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
        @Override public List<Model> getSubModels() { return subModels; }
        @Override public void addSubModel(Model m) { subModels.add(m); }
        @Override public boolean isSkipped() { return skipped; }
        @Override public void markAsSkipped() { this.skipped = true; }
        @Override public boolean isUnhandled() { return !handled; }
        @Override public void markAsHandled() { this.handled = true; }
        @Override public String idString() { return tag + ":" + lineNumber; }
    }

    /** Model annotated with {@code @PhaseIndicator(ProcessingPhase.FIRST)} */
    @PhaseIndicator(phase = ProcessingPhase.FIRST)
    static class FirstPhaseModel extends SimpleModel {}

    /** Model annotated with {@code @PhaseIndicator(ProcessingPhase.SECOND)} */
    @PhaseIndicator(phase = ProcessingPhase.SECOND)
    static class SecondPhaseModel extends SimpleModel {}

    /** Minimal handler that records calls to {@code handle} and {@code postHandle}. */
    static class RecordingHandler extends ModelHandlerBase {
        final List<Model> handled = new ArrayList<>();
        final List<Model> postHandled = new ArrayList<>();

        public RecordingHandler(Context context) { super(context); }

        @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }

        @Override protected boolean isSupportedModelType(Model model) {
            // accept every SimpleModel (including subclasses)
            return SimpleModel.class.isAssignableFrom(model.getClass());
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handled.add(model);
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandled.add(model);
        }
    }

    /** Factory method returning a new {@link RecordingHandler}. */
    static class RecordingHandlerFactory implements ModelHandlerFactoryMethod {
        @Override public ModelHandlerBase make(Context context, ModelInterpretationContext ic) {
            return new RecordingHandler(context);
        }
    }

    /* --------------------------------------------------------------
     * Helper to create a DefaultProcessor with a minimal context.
     * -------------------------------------------------------------- */
    private DefaultProcessor createProcessor() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        return new DefaultProcessor(ctx, mic);
    }

    /* --------------------------------------------------------------
     * Tests for addHandler – the method decides the processing phase
     * from the {@code @PhaseIndicator} annotation.
     * -------------------------------------------------------------- */
    @Test
    public void testAddHandlerFirstPhase() {
        DefaultProcessor dp = createProcessor();

        // register a handler for FirstPhaseModel (annotated with FIRST)
        dp.addHandler(FirstPhaseModel.class, new RecordingHandlerFactory());

        // the handler map must contain the entry
        assertNotNull(dp.modelClassToHandlerMap.get(FirstPhaseModel.class));

        // the phase‑one filter must allow the model class
        assertEquals(FilterReply.ACCEPT,
                dp.getPhaseOneFilter().decide(new FirstPhaseModel()));
        // phase‑two filter must deny it (default is DENY)
        assertEquals(FilterReply.DENY,
                dp.getPhaseTwoFilter().decide(new FirstPhaseModel()));
    }

    @Test
    public void testAddHandlerSecondPhase() {
        DefaultProcessor dp = createProcessor();

        dp.addHandler(SecondPhaseModel.class, new RecordingHandlerFactory());

        assertNotNull(dp.modelClassToHandlerMap.get(SecondPhaseModel.class));

        assertEquals(FilterReply.ACCEPT,
                dp.getPhaseTwoFilter().decide(new SecondPhaseModel()));
        assertEquals(FilterReply.DENY,
                dp.getPhaseOneFilter().decide(new SecondPhaseModel()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddHandlerUnexpectedPhase() {
        // Create a dummy annotation with an unsupported enum value.
        // Instead we trick the code by passing a class that has
        // @PhaseIndicator with a value that is not FIRST or SECOND.
        @PhaseIndicator(phase = ProcessingPhase.DEPENDENCY_ANALYSIS)
        class BadPhaseModel extends SimpleModel {}

        DefaultProcessor dp = createProcessor();
        dp.addHandler(BadPhaseModel.class, new RecordingHandlerFactory());
    }

    /* --------------------------------------------------------------
     * Tests for the private method {@code traversalLoop}.  We invoke it
     * via reflection and verify that it stops early when the supplied
     * {@link TraverseMethod} returns 0.
     * -------------------------------------------------------------- */
    @Test
    public void testTraversalLoopStopsWhenZeroReturned() throws Exception {
        DefaultProcessor dp = createProcessor();

        // a TraverseMethod that returns 0 on the first call and counts calls
        class CounterTraverse implements TraverseMethod {
            int calls = 0;
            @Override public int traverse(Model model, ModelFilter filter) {
                calls++;
                return 0; // signal stop
            }
        }

        CounterTraverse ct = new CounterTraverse();

        // use reflection to reach the private method
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod(
                "traversalLoop", TraverseMethod.class, Model.class, ModelFilter.class, String.class);
        m.setAccessible(true);
        m.invoke(dp, ct, new SimpleModel(), dp.getPhaseOneFilter(), "test");

        assertEquals(1, ct.calls);
    }

    @Test
    public void testTraversalLoopIteratesUpToLimit() throws Exception {
        DefaultProcessor dp = createProcessor();

        class CounterTraverse implements TraverseMethod {
            int calls = 0;
            @Override public int traverse(Model model, ModelFilter filter) {
                calls++;
                return 1; // non‑zero forces the loop to continue
            }
        }

        CounterTraverse ct = new CounterTraverse();

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod(
                "traversalLoop", TraverseMethod.class, Model.class, ModelFilter.class, String.class);
        m.setAccessible(true);
        m.invoke(dp, ct, new SimpleModel(), dp.getPhaseOneFilter(), "test");

        // LIMIT is defined as 3 inside the method
        assertEquals(3, ct.calls);
    }

    /* --------------------------------------------------------------
     * Tests for {@code createHandler}.  The method should return null
     * when no factory is registered, otherwise it must return a handler
     * that supports the model type.
     * -------------------------------------------------------------- */
    @Test
    public void testCreateHandlerWhenNoFactoryRegistered() throws Exception {
        DefaultProcessor dp = createProcessor();

        // use reflection to call the private method
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
        m.setAccessible(true);
        Model dummy = new SimpleModel();

        Object result = m.invoke(dp, dummy);
        assertNull(result);
    }

    @Test
    public void testCreateHandlerReturnsSupportedHandler() throws Exception {
        DefaultProcessor dp = createProcessor();
        dp.addHandler(SimpleModel.class, new RecordingHandlerFactory());

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
        m.setAccessible(true);
        SimpleModel model = new SimpleModel();

        ModelHandlerBase handler = (ModelHandlerBase) m.invoke(dp, model);
        assertNotNull(handler);
        assertTrue(handler instanceof RecordingHandler);
    }

    /* --------------------------------------------------------------
     * Tests for dependency handling helpers.
     * -------------------------------------------------------------- */
    @Test
    public void testAllDependenciesStartedWhenNoneDefined() {
        // mic with no dependency definitions
        DefaultProcessor dp = createProcessor();
        SimpleModel model = new SimpleModel();

        java.lang.reflect.Method m = getPrivateMethod("allDependenciesStarted", Model.class);
        boolean result = (boolean) invoke(m, dp, model);
        assertTrue(result);
    }

    @Test
    public void testAllDependenciesStartedReturnsFalseIfOneIsNotStarted() throws Exception {
        // custom MIC that pretends there is a dependency named "dep"
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext()) {
            @Override public List<String> getDependeeNamesForModel(Model model) {
                return Collections.singletonList("dep");
            }
            @Override public boolean isNamedDependeeStarted(String name) {
                return false; // not started
            }
        };
        DefaultProcessor dp = new DefaultProcessor(new MinimalContext(), mic);
        SimpleModel model = new SimpleModel();

        java.lang.reflect.Method m = getPrivateMethod("allDependenciesStarted", Model.class);
        boolean result = (boolean) invoke(m, dp, model);
        assertFalse(result);
    }

    @Test
    public void testDependencyIsDirectSubmodelTrue() throws Exception {
        // mic that reports a dependency named "myComp"
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext()) {
            @Override public List<String> getDependeeNamesForModel(Model model) {
                return Collections.singletonList("myComp");
            }
        };
        DefaultProcessor dp = new DefaultProcessor(new MinimalContext(), mic);

        SimpleModel parent = new SimpleModel();
        NamedComponentModel child = new NamedComponentModel() {
            @Override public String getName() { return "myComp"; }
            @Override public void setName(String name) {}
        };
        parent.addSubModel(child);

        java.lang.reflect.Method m = getPrivateMethod("dependencyIsADirectSubmodel", Model.class);
        boolean result = (boolean) invoke(m, dp, parent);
        assertTrue(result);
    }

    @Test
    public void testDependencyIsDirectSubmodelFalseWhenNoMatch() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext()) {
            @Override public List<String> getDependeeNamesForModel(Model model) {
                return Collections.singletonList("other");
            }
        };
        DefaultProcessor dp = new DefaultProcessor(new MinimalContext(), mic);

        SimpleModel parent = new SimpleModel();
        NamedComponentModel child = new NamedComponentModel() {
            @Override public String getName() { return "myComp"; }
            @Override public void setName(String name) {}
        };
        parent.addSubModel(child);

        java.lang.reflect.Method m = getPrivateMethod("dependencyIsADirectSubmodel", Model.class);
        boolean result = (boolean) invoke(m, dp, parent);
        assertFalse(result);
    }

    /* --------------------------------------------------------------
     * Tests for the mainTraverse and secondPhaseTraverse logic.
     * -------------------------------------------------------------- */
    @Test
    public void testMainTraverseHandlesModelAndSubmodels() throws Exception {
        DefaultProcessor dp = createProcessor();
        dp.addHandler(SimpleModel.class, new RecordingHandlerFactory());

        SimpleModel root = new SimpleModel();
        SimpleModel child = new SimpleModel();
        root.addSubModel(child);

        // both models are initially unhandled
        int count = dp.mainTraverse(root, dp.getPhaseOneFilter());
        assertEquals(2, count);

        // the handler recorded both handle and postHandle calls
        RecordingHandler handler = (RecordingHandler) dp.modelClassToHandlerMap
                .get(SimpleModel.class).make(dp.getContext(), dp.mic);
        assertEquals(2, handler.handled.size());
        assertEquals(2, handler.postHandled.size());
    }

    @Test
    public void testSecondPhaseTraverseRespectsDependencies() throws Exception {
        // mic that declares a dependency "dep" which is already started
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext()) {
            @Override public List<String> getDependeeNamesForModel(Model model) {
                return Collections.singletonList("dep");
            }
            @Override public boolean isNamedDependeeStarted(String name) {
                return true; // dependency satisfied
            }
        };
        DefaultProcessor dp = new DefaultProcessor(new MinimalContext(), mic);
        dp.addHandler(SimpleModel.class, new RecordingHandlerFactory());

        SimpleModel model = new SimpleModel(); // unhandled
        int count = dp.secondPhaseTraverse(model, dp.getPhaseTwoFilter());
        // No handler was added to phase‑two filter, therefore the model is denied
        // and count should be 0.
        assertEquals(0, count);
    }

    @Test
    public void testSecondPhaseTraverseHandlesWhenAllDependenciesStarted() throws Exception {
        // mic with no dependencies (all satisfied)
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext());
        DefaultProcessor dp = new DefaultProcessor(new MinimalContext(), mic);
        dp.addHandler(SimpleModel.class, new RecordingHandlerFactory());

        // allow the model type for phase‑two
        dp.getPhaseTwoFilter().allow(SimpleModel.class);

        SimpleModel model = new SimpleModel();
        int count = dp.secondPhaseTraverse(model, dp.getPhaseTwoFilter());
        assertEquals(1, count);
    }

    /* --------------------------------------------------------------
     * Tests for instantiateHandler – verifies both constructor variants.
     * -------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerWithContextOnlyConstructor() {
        DefaultProcessor dp = createProcessor();

        class CtorOnlyHandler extends ModelHandlerBase {
            public CtorOnlyHandler(Context ctx) { super(ctx); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        ModelHandlerBase handler = dp.instantiateHandler(CtorOnlyHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof CtorOnlyHandler);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBDCConstructor() {
        DefaultProcessor dp = createProcessor();

        class CtorWithBDCHandler extends ModelHandlerBase {
            public CtorWithBDCHandler(Context ctx, BeanDescriptionCache bdc) { super(ctx); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        ModelHandlerBase handler = dp.instantiateHandler(CtorWithBDCHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof CtorWithBDCHandler);
    }

    @Test
    public void testInstantiateHandlerReturnsNullWhenNoSuitableConstructor() {
        DefaultProcessor dp = createProcessor();

        class NoCtorHandler extends ModelHandlerBase {
            // No public constructor matching the signatures expected by DefaultProcessor
            private NoCtorHandler() { super(null); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        ModelHandlerBase handler = dp.instantiateHandler(NoCtorHandler.class);
        assertNull(handler);
    }

    /* --------------------------------------------------------------
     * Helper reflection utilities used by a few tests.
     * -------------------------------------------------------------- */
    private static java.lang.reflect.Method getPrivateMethod(String name, Class<?>... params) {
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object invoke(java.lang.reflect.Method m, Object target, Object... args) {
        try {
            return m.invoke(target, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
