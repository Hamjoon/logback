package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import java.lang.reflect.Constructor;

/**
 * JUnit‑4 test suite for {@link DefaultProcessor}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API (addHandler, addAnalyser, process, getters)</li>
 *   <li>protected traversal methods (mainTraverse, secondPhaseTraverse)</li>
 *   <li>handler instantiation logic (different constructors, missing ctor)</li>
 *   <li>edge cases – null model, unsupported handler, handler throwing exceptions,
 *       dependency‑analysis phase, filter denial, etc.</li>
 * </ul>
 *
 * No external mocking framework is used; all required collaborators are
 * implemented as tiny concrete test doubles inside this file.
 */
public class DefaultProcessorTest {

    /* ---------------------------------------------------------------------- */
    /*  Test doubles                                                         */
    /* ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records messages via a simple {@link StatusManager}. */
    static class FakeContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "fake"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that only records the textual representation of statuses. */
    static class SimpleStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.toString()); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { messages.add("[INFO] " + msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add("[INFO] " + msg + " : " + ex); }
        @Override public void addWarn(String msg) { messages.add("[WARN] " + msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add("[WARN] " + msg + " : " + ex); }
        @Override public void addError(String msg) { messages.add("[ERROR] " + msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add("[ERROR] " + msg + " : " + ex); }
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, int i1) {}
        @Override public void addInfo(Status status) {}
        @Override public void addInfo(Status status, int i) {}
        @Override public void addWarn(Status status) {}
        @Override public void addWarn(Status status, int i) {}
        @Override public void addError(Status status) {}
        @Override public void addError(Status status, int i) {}
        @Override public boolean isResetResistant(Status status) { return false; }
        @Override public void reset() {}
        @Override public void clear() { messages.clear(); }
        @Override public List<Status> getCopyOfStatusList(int i, int i1) { return Collections.emptyList(); }
        @Override public void add(Status status, int i, int i1, int i2) {}
        @Override public void add(Status status, int i, int i1, long l) {}
        @Override public void add(Status status, int i, int i1, long l, int i2) {}
        List<String> getMessages() { return messages; }
    }

    /** Simple {@link ModelHandlerBase} that records whether its methods have been invoked. */
    static class SimpleHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;

        public SimpleHandler(Context context) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled = true;
        }
    }

    /** Handler that throws a {@link ModelHandlerException} from {@code handle}. */
    static class ExceptionThrowingHandler extends ModelHandlerBase {
        public ExceptionThrowingHandler(Context context) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            throw new ModelHandlerException("boom");
        }
    }

    /** Handler that does *not* support the model type (used to test the “unsupported” branch). */
    static class UnsupportedHandler extends ModelHandlerBase {
        public UnsupportedHandler(Context context) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return false; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler with the two‑argument constructor (Context, BeanDescriptionCache). */
    static class BdcHandler extends ModelHandlerBase {
        public BdcHandler(Context context, BeanDescriptionCache bdc) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Class that has *no* suitable constructor – used to provoke the “no ctor” error path. */
    static class NoCtorHandler extends ModelHandlerBase {
        // Private constructor – not visible to DefaultProcessor
        private NoCtorHandler() { super(null); }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** A {@link Model} subclass annotated with {@code @PhaseIndicator(SECOND)} to test phase‑two handling. */
    @PhaseIndicator(ProcessingPhase.SECOND)
    static class SecondPhaseModel extends Model {}

    /** Minimal {@link ModelInterpretationContext} that can be pre‑programmed with dependency data. */
    static class TestMic extends ModelInterpretContext {
        private final Map<Model, List<String>> dependencyMap = new HashMap<>();
        private final Set<String> startedDependees = new HashSet<>();

        public TestMic(Context ctx) { super(ctx); }

        /** Define the dependencies for a given model. */
        void setDependencies(Model model, List<String> deps) {
            dependencyMap.put(model, deps);
        }

        /** Mark a dependee as already started. */
        void markDependeeStarted(String name) {
            startedDependees.add(name);
        }

        @Override
        public List<String> getDependeeNamesForModel(Model model) {
            return dependencyMap.getOrDefault(model, Collections.emptyList());
        }

        @Override
        public boolean isNamedDependeeStarted(String name) {
            return startedDependees.contains(name);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                     */
    /* ---------------------------------------------------------------------- */

    /** Returns the {@link SimpleStatusManager} attached to the supplied {@link FakeContext}. */
    private SimpleStatusManager getStatusManager(FakeContext ctx) {
        return (SimpleStatusManager) ctx.getStatusManager();
    }

    /** Convenience factory method for a {@link ModelHandlerFactoryMethod} that returns the supplied handler. */
    private ModelHandlerFactoryMethod factoryFor(final ModelHandlerBase handler) {
        return (c, ic) -> handler;
    }

    /* ---------------------------------------------------------------------- */
    /*  Actual test cases                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddHandler_DefaultPhaseIsFirst() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // add handler for a plain Model (no @PhaseIndicator → FIRST)
        processor.addHandler(Model.class, factoryFor(new SimpleHandler(ctx)));

        // the phase‑one filter must now allow Model.class
        assertEquals(FilterReply.NEUTRAL,
                processor.getPhaseOneFilter().decide(new Model()));
        // phase‑two filter must still deny it
        assertEquals(FilterReply.DENY,
                processor.getPhaseTwoFilter().decide(new Model()));
    }

    @Test
    public void testAddHandler_SecondPhase() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // SecondPhaseModel is annotated with @PhaseIndicator(SECOND)
        processor.addHandler(SecondPhaseModel.class, factoryFor(new SimpleHandler(ctx)));

        // phase‑two filter must now allow SecondPhaseModel
        assertEquals(FilterReply.NEUTRAL,
                processor.getPhaseTwoFilter().decide(new SecondPhaseModel()));
        // phase‑one filter must still deny it
        assertEquals(FilterReply.DENY,
                processor.getPhaseOneFilter().decide(new SecondPhaseModel()));
    }

    @Test
    public void testProcess_NullModelAddsError() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        processor.process(null);

        List<String> msgs = getStatusManager(ctx).getMessages();
        assertTrue("An error message should have been recorded", msgs.stream()
                .anyMatch(m -> m.contains("Expecting non null model to process")));
    }

    @Test
    public void testMainTraverse_HandlesUnhandledModel() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        SimpleHandler handler = new SimpleHandler(ctx);
        processor.addHandler(Model.class, factoryFor(handler));

        Model model = new Model(); // a fresh model is unhandled by default
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(1, count);
        assertTrue("Handler.handle should have been invoked", handler.handleCalled);
        assertTrue("Handler.postHandle should have been invoked", handler.postHandleCalled);
        assertTrue("Model must be marked as handled", model.isHandled());
    }

    @Test
    public void testMainTraverse_UnsupportedHandlerIsIgnored() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        processor.addHandler(Model.class, factoryFor(new UnsupportedHandler(ctx)));

        Model model = new Model();
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(0, count);
        assertFalse("Model should stay unhandled", model.isHandled());
    }

    @Test
    public void testMainTraverse_HandlerThrowsExceptionAddsError() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        processor.addHandler(Model.class, factoryFor(new ExceptionThrowingHandler(ctx)));

        Model model = new Model();
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(0, count);
        List<String> msgs = getStatusManager(ctx).getMessages();
        assertTrue("Error from handler must be recorded", msgs.stream()
                .anyMatch(m -> m.contains("Failed to traverse model")));
    }

    @Test
    public void testSecondPhaseTraverse_DependencyNotStartedStopsTraversal() {
        FakeContext ctx = new FakeContext();
        TestMic mic = new TestMic(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // No handler is added – we are only interested in the early‑exit logic
        Model parent = new Model();
        Model child  = new Model();
        parent.addSubModel(child);

        // parent depends on "foo" which is *not* started
        mic.setDependencies(parent, Collections.singletonList("foo"));

        int count = processor.secondPhaseTraverse(parent, processor.getPhaseTwoFilter());

        assertEquals(0, count);
    }

    @Test
    public void testInstantiateHandler_WithContextCtor() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(SimpleHandler.class);
        assertNotNull("Handler with (Context) ctor must be instantiated", handler);
    }

    @Test
    public void testInstantiateHandler_WithContextAndBDCCtor() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(BdcHandler.class);
        assertNotNull("Handler with (Context, BeanDescriptionCache) ctor must be instantiated", handler);
    }

    @Test
    public void testInstantiateHandler_NoSuitableCtor() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(NoCtorHandler.class);
        assertNull("Handler without a suitable public ctor must return null", handler);
        List<String> msgs = getStatusManager(ctx).getMessages();
        assertTrue("An error about missing ctor should be recorded",
                msgs.stream().anyMatch(m -> m.contains("Failed to find suitable constructor")));
    }

    @Test
    public void testTraversalLoop_StopsWhenNoModelsHandled() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // create a Traversable that always returns 0 – the loop should break after the first iteration
        DefaultProcessor.TraverseMethod noop = (model, filter) -> 0;

        // Use reflection to invoke the private method (allowed for test purposes)
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod(
                    "traversalLoop", DefaultProcessor.TraverseMethod.class, Model.class, ModelFilter.class, String.class);
            m.setAccessible(true);
            m.invoke(processor, noop, new Model(), processor.getPhaseTwoFilter(), "phase 2");
            // No exception → success
        } catch (Exception e) {
            fail("Invocation of traversalLoop failed: " + e);
        }
    }

    @Test
    public void testAddAnalyser_RegistersSupplier() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        Supplier<ModelHandlerBase> supplier = () -> new SimpleHandler(ctx);
        processor.addAnalyser(Model.class, supplier);

        // Verify that the internal map contains the supplier (via reflection)
        try {
            java.lang.reflect.Field f = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            HashMap<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                    (HashMap<Class<? extends Model>, Supplier<ModelHandlerBase>>) f.get(processor);
            assertTrue("Analyser supplier must be stored", map.containsKey(Model.class));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * A concrete subclass exposing the protected {@code analyseDependencies} method
     * so that it can be exercised directly.
     */
    static class TestProcessor extends DefaultProcessor {
        TestProcessor(Context ctx, ModelInterpretationContext mic) {
            super(ctx, mic);
        }

        @Override
        public void analyseDependencies(Model model) {
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies_InvokesAnalyserHandleAndPostHandle() {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestProcessor processor = new TestProcessor(ctx, mic);

        SimpleHandler analyser = new SimpleHandler(ctx);
        processor.addAnalyser(Model.class, () -> analyser);

        Model model = new Model();
        processor.analyseDependencies(model);

        assertTrue("Analyser.handle must have been called", analyser.handleCalled);
        assertTrue("Analyser.postHandle must have been called", analyser.postHandleCalled);
    }

    @Test
    public void testDetermineProcessingPhase_NoAnnotationDefaultsToFirst() throws Exception {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("determineProcessingPhase", Class.class);
        m.setAccessible(true);
        ProcessingPhase phase = (ProcessingPhase) m.invoke(processor, Model.class);
        assertEquals(ProcessingPhase.FIRST, phase);
    }

    @Test
    public void testDetermineProcessingPhase_WithAnnotationReturnsSecond() throws Exception {
        FakeContext ctx = new FakeContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("determineProcessingPhase", Class.class);
        m.setAccessible(true);
        ProcessingPhase phase = (ProcessingPhase) m.invoke(processor, SecondPhaseModel.class);
        assertEquals(ProcessingPhase.SECOND, phase);
    }
}
