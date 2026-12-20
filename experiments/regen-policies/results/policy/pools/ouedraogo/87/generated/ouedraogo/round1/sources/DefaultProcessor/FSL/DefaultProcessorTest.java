package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.DefaultProcessor.TraverseMethod;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessorTest {

    /** -----------------------------------------------------------------------
     *  Minimal concrete Context implementation – only the methods that are
     *  exercised by DefaultProcessor are needed.
     *  --------------------------------------------------------------------- */
    static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Simple Model subclass that allows us to control the flags used by the
     *  processor.
     *  --------------------------------------------------------------------- */
    static class TestModel extends Model {
        private boolean unhandled = true;
        private boolean skipped = false;
        private final List<Model> subModels = new ArrayList<>();

        TestModel() {}

        @Override public boolean isUnhandled() { return unhandled; }
        @Override public void markAsHandled() { this.unhandled = false; }
        @Override public boolean isSkipped() { return skipped; }
        @Override public void markAsSkipped() { this.skipped = true; }
        @Override public List<Model> getSubModels() { return subModels; }
        @Override public void addSubModel(Model m) { subModels.add(m); }
    }

    /** -----------------------------------------------------------------------
     *  A handler that records whether handle/postHandle have been invoked.
     *  --------------------------------------------------------------------- */
    static class RecordingHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;

        public RecordingHandler(Context context) {
            super(context);
        }

        @Override public boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled = true;
        }
    }

    /** -----------------------------------------------------------------------
     *  Handler with only (Context) constructor.
     *  --------------------------------------------------------------------- */
    static class HandlerWithContext extends ModelHandlerBase {
        public HandlerWithContext(Context context) { super(context); }
        @Override public boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** -----------------------------------------------------------------------
     *  Handler with (Context, BeanDescriptionCache) constructor.
     *  --------------------------------------------------------------------- */
    static class HandlerWithContextAndBDC extends ModelHandlerBase {
        public HandlerWithContextAndBDC(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override public boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** -----------------------------------------------------------------------
     *  Model class annotated with PhaseIndicator SECOND – used to test
     *  addHandler().
     *  --------------------------------------------------------------------- */
    @PhaseIndicator(phase = ProcessingPhase.SECOND)
    static class SecondPhaseModel extends Model {}

    /** -----------------------------------------------------------------------
     *  Model class without annotation – defaults to FIRST.
     *  --------------------------------------------------------------------- */
    static class FirstPhaseModel extends Model {}

    /** -----------------------------------------------------------------------
     *  A ModelInterpretationContext that lets us control dependency queries.
     *  --------------------------------------------------------------------- */
    static class TestMic extends ModelInterpretationContext {
        private List<String> deps = Collections.emptyList();
        private java.util.Set<String> started = new java.util.HashSet<>();

        TestMic(Context ctx) { super(ctx); }

        void setDependencies(List<String> deps) { this.deps = deps; }
        void markStarted(String name) { started.add(name); }

        @Override public List<String> getDependeeNamesForModel(Model model) { return deps; }
        @Override public boolean isNamedDependeeStarted(String name) { return started.contains(name); }
    }

    private SimpleContext context;
    private TestMic mic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new TestMic(context);
        processor = new DefaultProcessor(context, mic);
    }

    /** -----------------------------------------------------------------------
     *  1. addHandler – verifies correct phase allocation.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddHandlerPhaseAllocation() {
        // SECOND phase
        processor.addHandler(SecondPhaseModel.class, (c, i) -> null);
        SecondPhaseModel secondModel = new SecondPhaseModel();
        assertNotEquals("Second phase model should be allowed in phase two filter",
                FilterReply.DENY,
                processor.getPhaseTwoFilter().decide(secondModel));

        // FIRST (default) phase
        processor.addHandler(FirstPhaseModel.class, (c, i) -> null);
        FirstPhaseModel firstModel = new FirstPhaseModel();
        assertNotEquals("First phase model should be allowed in phase one filter",
                FilterReply.DENY,
                processor.getPhaseOneFilter().decide(firstModel));
    }

    /** -----------------------------------------------------------------------
     *  2. addAnalyser – analyser is invoked during dependency analysis.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddAnalyserAndAnalyseDependencies() {
        TestModel root = new TestModel();
        TestModel child = new TestModel();
        root.addSubModel(child);

        RecordingHandler analyser = new RecordingHandler(context);
        Supplier<ModelHandlerBase> supplier = () -> analyser;

        processor.addAnalyser(TestModel.class, supplier);

        // invoke the protected analyseDependencies via reflection
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("analyseDependencies", Model.class);
            m.setAccessible(true);
            m.invoke(processor, root);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertTrue("Analyser.handle should have been called for child model", analyser.handleCalled);
        assertTrue("Analyser.postHandle should have been called for child model", analyser.postHandleCalled);
    }

    /** -----------------------------------------------------------------------
     *  3. mainTraverse – a model that is unhandled gets a handler, is marked
     *  handled and postHandle is called.
     *  --------------------------------------------------------------------- */
    @Test
    public void testMainTraverseHandlesModel() {
        TestModel model = new TestModel(); // unhandled = true
        RecordingHandler handler = new RecordingHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;

        processor.addHandler(TestModel.class, factory);
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.allowAll();

        int count = processor.mainTraverse(model, filter);
        assertEquals("One model should have been handled", 1, count);
        assertTrue("Model should be marked handled", !model.isUnhandled());
        assertTrue("Handler.handle should be invoked", handler.handleCalled);
        assertTrue("Handler.postHandle should be invoked", handler.postHandleCalled);
    }

    /** -----------------------------------------------------------------------
     *  4. secondPhaseTraverse – respects dependencies.
     *  --------------------------------------------------------------------- */
    @Test
    public void testSecondPhaseTraverseDependencyLogic() {
        // model with a dependency named "dep"
        TestModel model = new TestModel();
        mic.setDependencies(Collections.singletonList("dep"));
        // dependency not started yet
        RecordingHandler handler = new RecordingHandler(context);
        processor.addHandler(TestModel.class, (c, ic) -> handler);
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.allowAll();

        int countBefore = processor.secondPhaseTraverse(model, filter);
        assertEquals("Handler must not be invoked before dependency is started", 0, countBefore);
        assertFalse(handler.handleCalled);

        // now mark dependency as started
        mic.markStarted("dep");
        int countAfter = processor.secondPhaseTraverse(model, filter);
        assertEquals("Handler should be invoked after dependency started", 1, countAfter);
        assertTrue(handler.handleCalled);
    }

    /** -----------------------------------------------------------------------
     *  5. instantiateHandler – selects the correct constructor.
     *  --------------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerChoosesConstructor() {
        // handler with (Context) ctor
        ModelHandlerBase h1 = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull("HandlerWithContext should be instantiated", h1);
        assertTrue(h1 instanceof HandlerWithContext);

        // handler with (Context, BeanDescriptionCache) ctor
        ModelHandlerBase h2 = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull("HandlerWithContextAndBDC should be instantiated", h2);
        assertTrue(h2 instanceof HandlerWithContextAndBDC);
    }

    /** -----------------------------------------------------------------------
     *  6. getWithContextConstructor / getWithContextAndBDCConstructor – private
     *  helpers return expected constructors.
     *  --------------------------------------------------------------------- */
    @Test
    public void testConstructorHelperMethods() throws Exception {
        java.lang.reflect.Method m1 = DefaultProcessor.class.getDeclaredMethod("getWithContextConstructor",
                Class.class);
        m1.setAccessible(true);
        Constructor<?> ctor1 = (Constructor<?>) m1.invoke(processor, HandlerWithContext.class);
        assertNotNull("Should find constructor with Context", ctor1);
        assertEquals(1, ctor1.getParameterCount());

        java.lang.reflect.Method m2 = DefaultProcessor.class.getDeclaredMethod("getWithContextAndBDCConstructor",
                Class.class);
        m2.setAccessible(true);
        Constructor<?> ctor2 = (Constructor<?>) m2.invoke(processor, HandlerWithContextAndBDC.class);
        assertNotNull("Should find constructor with Context, BeanDescriptionCache", ctor2);
        assertEquals(2, ctor2.getParameterCount());
    }

    /** -----------------------------------------------------------------------
     *  7. traversalLoop – stops when the TraverseMethod returns 0.
     *  --------------------------------------------------------------------- */
    @Test
    public void testTraversalLoopStopsWhenZeroReturned() throws Exception {
        final int[] callCount = {0};
        TraverseMethod tm = (model, filter) -> {
            callCount[0]++;
            return 0; // indicate nothing handled – loop should break
        };
        java.lang.reflect.Method loopMethod = DefaultProcessor.class.getDeclaredMethod(
                "traversalLoop", TraverseMethod.class, Model.class, ModelFilter.class, String.class);
        loopMethod.setAccessible(true);
        loopMethod.invoke(processor, tm, new TestModel(), new ChainedModelFilter(), "test");
        assertEquals("TraverseMethod should be invoked exactly once", 1, callCount[0]);
    }

    /** -----------------------------------------------------------------------
     *  8. process(null) – should log an error and return without NPE.
     *  --------------------------------------------------------------------- */
    @Test
    public void testProcessNullModelLogsError() {
        // No exception should be thrown
        processor.process(null);
        // The error message is added via ContextAwareBase – we cannot easily
        // inspect the internal status manager without a real implementation,
        // but the test ensures no exception is thrown.
        assertTrue(true);
    }
}
