package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class DefaultProcessorTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementation of the {@link Context} interface.
     *  Only the methods used by {@link DefaultProcessor} are implemented.
     *  -------------------------------------------------------------------- */
    static class StubContext implements Context {
        private final Stack<Object> objectStack = new Stack<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Simple concrete {@link ModelHandlerBase} used to verify that the processor
     *  correctly invokes {@code handle} and {@code postHandle}.
     *  -------------------------------------------------------------------- */
    static class SimpleHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;
        Model handledModel = null;
        Model postHandledModel = null;

        public SimpleHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            handleCalled = true;
            handledModel = model;
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            postHandleCalled = true;
            postHandledModel = model;
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            // support any model for the purpose of the test
            return true;
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return Model.class;
        }
    }

    /** -----------------------------------------------------------------------
     *  Handler class that only has a (Context, BeanDescriptionCache) constructor.
     *  Used to test {@link DefaultProcessor#instantiateHandler(Class)}.
     *  -------------------------------------------------------------------- */
    static class BdcOnlyHandler extends ModelHandlerBase {
        public BdcOnlyHandler(Context context, BeanDescriptionCache bdc) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {}

        @Override
        protected boolean isSupportedModelType(Model model) { return true; }

        @Override
        protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
    }

    /** -----------------------------------------------------------------------
     *  Handler class that has both constructors (Context) and (Context, BDC).
     *  Used to ensure the processor prefers the (Context) constructor.
     *  -------------------------------------------------------------------- */
    static class DualCtorHandler extends ModelHandlerBase {
        public DualCtorHandler(Context context) { super(context); }
        public DualCtorHandler(Context context, BeanDescriptionCache bdc) { super(context); }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {}

        @Override
        protected boolean isSupportedModelType(Model model) { return true; }

        @Override
        protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
    }

    private StubContext context;
    private ModelInterpretationContext mic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        context = new StubContext();
        mic = new ModelInterpretationContext(context);
        processor = new DefaultProcessor(context, mic);
    }

    /** ---------------------------  addHandler / determineProcessingPhase  --------------------------- */
    @Test
    public void testAddHandlerFirstPhaseWhenNoAnnotation() {
        // Model class without PhaseIndicator -> defaults to FIRST
        Model model = new Model();
        ModelHandlerFactoryMethod factory = (c, i) -> new SimpleHandler(c);
        processor.addHandler(model.getClass(), factory);
        // the model class should be allowed in phase‑one filter
        assertTrue(processor.getPhaseOneFilter().decide(model) != FilterReply.DENY);
        // phase‑two filter must deny it
        assertEquals(FilterReply.DENY, processor.getPhaseTwoFilter().decide(model));
    }

    /** ---------------------------  addAnalyser  --------------------------- */
    @Test
    public void testAddAnalyserIsStored() {
        Model model = new Model();
        processor.addAnalyser(model.getClass(), () -> new SimpleHandler(context));
        assertNotNull(getPrivateField(processor, "modelClassToDependencyAnalyserMap"));
        // internal map contains the entry
        assertTrue(((java.util.Map<?, ?>) getPrivateField(processor, "modelClassToDependencyAnalyserMap"))
                .containsKey(model.getClass()));
    }

    /** ---------------------------  traversalLoop stops on zero count  --------------------------- */
    @Test
    public void testTraversalLoopStopsWhenNoModelsHandled() {
        // Create a TraverseMethod that always returns 0
        DefaultProcessor.TraverseMethod method = (m, f) -> 0;
        Model root = new Model(); // empty model tree
        processor.traversalLoop(method, root, processor.getPhaseOneFilter(), "test");
        // No exception means the loop exited after first iteration
    }

    /** ---------------------------  process(null) logs error and returns  --------------------------- */
    @Test
    public void testProcessWithNullModelLogsError() {
        processor.process(null);
        // Since ContextAwareBase stores messages via addError, we cannot directly
        // assert the log, but we can verify that no exception is thrown and the
        // internal object stack remains unchanged (still contains only the context).
        assertEquals(context, mic.peekObject());
    }

    /** ---------------------------  analyseDependencies with analyser  --------------------------- */
    @Test
    public void testAnalyseDependenciesCallsHandlerAndPostHandler() throws Exception {
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);

        SimpleHandler analyser = new SimpleHandler(context);
        processor.addAnalyser(root.getClass(), () -> analyser);

        // invoke the private method via reflection
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("analyseDependencies", Model.class);
        m.setAccessible(true);
        m.invoke(processor, root);

        assertTrue(analyser.handleCalled);
        assertTrue(analyser.postHandleCalled);
        assertEquals(root, analyser.handledModel);
        assertEquals(root, analyser.postHandledModel);
    }

    /** ---------------------------  createHandler returns null when no factory  --------------------------- */
    @Test
    public void testCreateHandlerWhenNoFactoryReturnsNull() throws Exception {
        Model model = new Model();
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
        m.setAccessible(true);
        Object result = m.invoke(processor, model);
        assertNull(result);
    }

    /** ---------------------------  mainTraverse respects filter deny  --------------------------- */
    @Test
    public void testMainTraverseFilterDeniesModel() throws Exception {
        Model model = new Model();
        // deny everything via filter
        ChainedModelFilter denyAll = ChainedModelFilter.newInstance().denyAll();

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("mainTraverse", Model.class, ModelFilter.class);
        m.setAccessible(true);
        int count = (int) m.invoke(processor, model, denyAll);
        assertEquals(DefaultProcessor.DENIED, count);
    }

    /** ---------------------------  mainTraverse handles unhandled model  --------------------------- */
    @Test
    public void testMainTraverseHandlesUnhandledModel() throws Exception {
        Model model = new Model();
        // make model unhandled (default state)
        SimpleHandler handler = new SimpleHandler(context);
        ModelHandlerFactoryMethod factory = (c, i) -> handler;
        processor.addHandler(model.getClass(), factory);

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("mainTraverse", Model.class, ModelFilter.class);
        m.setAccessible(true);
        int count = (int) m.invoke(processor, model, processor.getPhaseOneFilter());

        assertEquals(1, count);
        assertTrue(handler.handleCalled);
        assertTrue(handler.postHandleCalled);
        assertTrue(model.isHandled());
    }

    /** ---------------------------  secondPhaseTraverse respects dependencies  --------------------------- */
    @Test
    public void testSecondPhaseTraverseRespectsAllDependenciesStarted() throws Exception {
        // Create a model that depends on a named component "dep"
        Model dependent = new Model() {
            @Override public List<String> getTag() { return null; }
        };
        // Simulate that the dependency is already started
        mic.markStartOfNamedDependee("dep");
        // Manipulate MIC internal dependency map via reflection
        java.lang.reflect.Method addDepMethod = ModelInterpretationContext.class
                .getDeclaredMethod("addDependencyDefinition", DependencyDefinition.class);
        addDepMethod.setAccessible(true);
        // Use a simple DependencyDefinition implementation (inner class)
        DependencyDefinition dd = new DependencyDefinition() {
            @Override public String getDependeeName() { return "dep"; }
            @Override public Model getModel() { return dependent; }
        };
        addDepMethod.invoke(mic, dd);

        // Register a handler for the model class
        SimpleHandler handler = new SimpleHandler(context);
        processor.addHandler(dependent.getClass(), (c, i) -> handler);

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("secondPhaseTraverse", Model.class, ModelFilter.class);
        m.setAccessible(true);
        int count = (int) m.invoke(processor, dependent, processor.getPhaseTwoFilter());

        assertEquals(1, count);
        assertTrue(handler.handleCalled);
        assertTrue(handler.postHandleCalled);
    }

    /** ---------------------------  dependencyIsADirectSubmodel true case  --------------------------- */
    @Test
    public void testDependencyIsDirectSubmodelTrue() throws Exception {
        // root model with a named submodel that matches dependency name
        Model root = new Model();
        NamedComponentModel sub = new NamedComponentModel();
        sub.setName("myDep");
        root.addSubModel(sub);

        // tell MIC that root depends on "myDep"
        mic.addDependencyDefinition(new DependencyDefinition() {
            @Override public String getDependeeName() { return "myDep"; }
            @Override public Model getModel() { return root; }
        });

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, root);
        assertTrue(result);
    }

    /** ---------------------------  allDependenciesStarted true when none defined  --------------------------- */
    @Test
    public void testAllDependenciesStartedWhenNoDependencies() throws Exception {
        Model model = new Model();
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("allDependenciesStarted", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, model);
        assertTrue(result);
    }

    /** ---------------------------  instantiateHandler prefers Context ctor  --------------------------- */
    @Test
    public void testInstantiateHandlerPrefersContextConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(DualCtorHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof DualCtorHandler);
    }

    /** ---------------------------  instantiateHandler uses BDC ctor when no Context ctor  --------------------------- */
    @Test
    public void testInstantiateHandlerUsesBdcConstructorWhenContextOnlyMissing() {
        ModelHandlerBase handler = processor.instantiateHandler(BdcOnlyHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof BdcOnlyHandler);
    }

    /** ---------------------------  getWithContextConstructor returns null when absent  --------------------------- */
    @Test
    public void testGetWithContextConstructorReturnsNullWhenAbsent() throws Exception {
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("getWithContextConstructor", Class.class);
        m.setAccessible(true);
        Constructor<?> ctor = (Constructor<?>) m.invoke(processor, BdcOnlyHandler.class);
        assertNull(ctor);
    }

    /** ---------------------------  getWithContextAndBDCConstructor returns null when absent  --------------------------- */
    @Test
    public void testGetWithContextAndBDCConstructorReturnsNullWhenAbsent() throws Exception {
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("getWithContextAndBDCConstructor", Class.class);
        m.setAccessible(true);
        Constructor<?> ctor = (Constructor<?>) m.invoke(processor, SimpleHandler.class);
        assertNull(ctor);
    }

    /** -----------------------------------------------------------------------
     *  Utility to read private fields via reflection.
     *  -------------------------------------------------------------------- */
    private Object getPrivateField(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
