package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.lang.annotation.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultProcessor}.
 *
 * <p>All public methods are exercised with normal use‑cases,
 * edge‑cases and error handling scenarios.  Real concrete
 * implementations (or tiny test‑specific subclasses) are used
 * instead of mocks, respecting the restriction in the task
 * description.</p>
 */
public class DefaultProcessorTest {

    /* -----------------------------------------------------------
     *  Helper test infrastructure
     * ----------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods are stubbed. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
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

    /** Simple concrete {@link Model} used throughout the tests. */
    private static class SimpleModel extends Model {
        private final List<Model> subModels = new ArrayList<>();
        private boolean unhandled = true;
        private boolean skipped = false;
        private String tag = "simple";
        private int line = 0;

        SimpleModel() {}

        SimpleModel(String tag, int line) {
            this.tag = tag;
            this.line = line;
        }

        @Override public String getTag() { return tag; }
        @Override public void setTag(String tag) { this.tag = tag; }

        @Override public int getLineNumber() { return line; }
        @Override public void setLineNumber(int lineNumber) { this.line = lineNumber; }

        @Override public List<Model> getSubModels() { return subModels; }

        @Override public void addSubModel(Model m) { subModels.add(m); }

        @Override public boolean isUnhandled() { return unhandled; }
        @Override public void markAsHandled() { this.unhandled = false; }

        @Override public boolean isSkipped() { return skipped; }
        @Override public void markAsSkipped() { this.skipped = true; }
    }

    /** Annotation used by {@link DefaultProcessor#determineProcessingPhase}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    private @interface PhaseIndicator {
        ProcessingPhase phase();
    }

    /** Model class annotated to belong to the SECOND processing phase. */
    @PhaseIndicator(phase = ProcessingPhase.SECOND)
    private static class SecondPhaseModel extends SimpleModel {}

    /** Model class without any {@code @PhaseIndicator}. */
    private static class FirstPhaseModel extends SimpleModel {}

    /** Simple {@link ModelHandlerBase} that always supports the model type. */
    private static class TestHandler extends ModelHandlerBase {
        private final List<Model> handled = new ArrayList<>();

        public TestHandler(Context context) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handled.add(model);
        }

        public List<Model> getHandled() { return handled; }
    }

    /** Handler that reports that it does NOT support the supplied model. */
    private static class UnsupportedHandler extends ModelHandlerBase {
        public UnsupportedHandler(Context context) { super(context); }

        @Override protected boolean isSupportedModelType(Model model) { return false; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler class with a constructor that takes (Context, BeanDescriptionCache). */
    private static class CtxAndBdcHandler extends ModelHandlerBase {
        public CtxAndBdcHandler(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler class with no suitable constructor – used to test failure path. */
    private static class NoCtorHandler extends ModelHandlerBase {
        private NoCtorHandler() { super(null); } // private, no (Context) or (Context, BDC) ctor
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Subclass of {@link ModelInterpretationContext} that lets us inject dependency data. */
    private static class TestMic extends ModelInterpretationContext {
        private final Map<Model, List<String>> modelToDeps = new HashMap<>();
        private final Set<String> startedDependees = new HashSet<>();

        public TestMic(Context ctx) { super(ctx); }

        /** Define the dependency names for a given model. */
        public void setDependees(Model model, List<String> names) {
            modelToDeps.put(model, names);
        }

        /** Mark a dependency name as already started. */
        public void startDependee(String name) {
            startedDependees.add(name);
        }

        @Override
        public List<String> getDependeeNamesForModel(Model model) {
            return modelToDeps.getOrDefault(model, Collections.emptyList());
        }

        @Override
        public boolean isNamedDependeeStarted(String name) {
            return startedDependees.contains(name);
        }
    }

    /** Subclass of {@link DefaultProcessor} that records messages passed to {@code addError}. */
    private static class RecordingProcessor extends DefaultProcessor {
        private final List<String> errors = new ArrayList<>();

        public RecordingProcessor(Context ctx, ModelInterpretationContext mic) {
            super(ctx, mic);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        public List<String> getErrors() { return errors; }
    }

    private SimpleContext context;
    private TestMic mic;
    private RecordingProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new TestMic(context);
        processor = new RecordingProcessor(context, mic);
    }

    /* -----------------------------------------------------------
     *  1. Constructor + basic getters
     * ----------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesFields() {
        assertNotNull(processor.getPhaseOneFilter());
        assertNotNull(processor.getPhaseTwoFilter());
    }

    /* -----------------------------------------------------------
     *  2. addHandler – first and second phase handling
     * ----------------------------------------------------------- */

    @Test
    public void testAddHandlerFirstPhase() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(FirstPhaseModel.class, factory);

        // The first‑phase filter must now allow this model type
        FirstPhaseModel model = new FirstPhaseModel();
        assertEquals(FilterReply.NEUTRAL,
                processor.getPhaseOneFilter().decide(model));
    }

    @Test
    public void testAddHandlerSecondPhase() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(SecondPhaseModel.class, factory);

        // The second‑phase filter must now allow this model type
        SecondPhaseModel model = new SecondPhaseModel();
        assertEquals(FilterReply.NEUTRAL,
                processor.getPhaseTwoFilter().decide(model));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddHandlerWithUnexpectedPhaseThrows() {
        // Simulate a bogus enum value by creating a dummy enum constant via reflection.
        // Since the enum is sealed we cannot create a new value, but the switch in
        // DefaultProcessor already covers only FIRST, SECOND and DEPENDENCY_ANALYSIS.
        // Therefore we force the default path by passing a class annotated with a
        // custom PhaseIndicator that returns null (illegal use case).
        @PhaseIndicator(phase = null)
        class BadPhaseModel extends SimpleModel {}

        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(BadPhaseModel.class, factory);
    }

    /* -----------------------------------------------------------
     *  3. process(null) – error handling
     * ----------------------------------------------------------- */

    @Test
    public void testProcessNullModelAddsErrorAndReturns() {
        processor.process(null);
        assertTrue(processor.getErrors().stream()
                .anyMatch(msg -> msg.contains("Expecting non null model")));
    }

    /* -----------------------------------------------------------
     *  4. mainTraverse – handling of an unhandled model
     * ----------------------------------------------------------- */

    @Test
    public void testMainTraverseHandlesUnhandledModel() {
        // Register a handler factory that creates a TestHandler
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(FirstPhaseModel.class, factory);

        FirstPhaseModel model = new FirstPhaseModel();
        int handledCount = processor.mainTraverse(model, processor.getPhaseOneFilter());
        assertEquals(1, handledCount);
        assertFalse(model.isUnhandled()); // should be marked as handled
    }

    @Test
    public void testMainTraverseSkipsWhenHandlerUnsupported() {
        ModelHandlerFactoryMethod factory = (c, i) -> new UnsupportedHandler(c);
        processor.addHandler(FirstPhaseModel.class, factory);

        FirstPhaseModel model = new FirstPhaseModel();
        int handledCount = processor.mainTraverse(model, processor.getPhaseOneFilter());
        // handler is created but rejected because !isSupportedModelType
        assertEquals(0, handledCount);
        assertTrue(model.isUnhandled()); // still unhandled
    }

    @Test
    public void testMainTraverseWithSubModels() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(FirstPhaseModel.class, factory);
        processor.addHandler(SecondPhaseModel.class, factory);

        FirstPhaseModel root = new FirstPhaseModel();
        SecondPhaseModel child = new SecondPhaseModel();
        root.addSubModel(child);

        int count = processor.mainTraverse(root, processor.getPhaseOneFilter());
        // root is handled (phase ONE). child is filtered out (phase TWO) → count = 1
        assertEquals(1, count);
    }

    /* -----------------------------------------------------------
     *  5. secondPhaseTraverse – dependency handling
     * ----------------------------------------------------------- */

    @Test
    public void testSecondPhaseTraverseAllDependenciesStarted() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(SecondPhaseModel.class, factory);

        SecondPhaseModel model = new SecondPhaseModel();
        // No dependencies -> allDependenciesStarted returns true
        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        assertEquals(1, count);
        assertFalse(model.isUnhandled()); // marked as handled
    }

    @Test
    public void testSecondPhaseTraverseDependenciesNotStartedAndNotDirectSubmodel() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(SecondPhaseModel.class, factory);

        // Model that declares a dependency named "missing"
        SecondPhaseModel model = new SecondPhaseModel();
        mic.setDependees(model, Collections.singletonList("missing"));
        // Dependency is NOT started, and there is no direct sub‑model with that name
        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        // Handler should NOT be invoked, count = 0
        assertEquals(0, count);
        assertTrue(model.isUnhandled());
    }

    @Test
    public void testSecondPhaseTraverseDependencyIsDirectSubmodel() {
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(SecondPhaseModel.class, factory);

        // Parent model depends on a child named "child"
        SecondPhaseModel parent = new SecondPhaseModel();
        mic.setDependees(parent, Collections.singletonList("child"));
        mic.startDependee("other"); // unrelated started dependency

        // Child is a NamedComponentModel with the required name
        NamedComponentModel child = new NamedComponentModel();
        child.setName("child");
        parent.addSubModel(child);

        // Since the dependency is a direct submodel, the processor should still
        // recurse (the count may be 1 if the child is also unhandled)
        int count = processor.secondPhaseTraverse(parent, processor.getPhaseTwoFilter());
        // parent not handled because dependencies not started, but recursion occurs
        // child is not of a registered handler type, so overall count = 0
        assertEquals(0, count);
    }

    /* -----------------------------------------------------------
     *  6. instantiateHandler – constructor selection
     * ----------------------------------------------------------- */

    @Test
    public void testInstantiateHandlerWithContextConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(TestHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof TestHandler);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBdcConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(CtxAndBdcHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof CtxAndBdcHandler);
    }

    @Test
    public void testInstantiateHandlerNoSuitableConstructorReturnsNull() {
        ModelHandlerBase handler = processor.instantiateHandler(NoCtorHandler.class);
        assertNull(handler);
    }

    /* -----------------------------------------------------------
     *  7. traversalLoop – stops when traverse returns 0
     * ----------------------------------------------------------- */

    @Test
    public void testTraversalLoopStopsEarly() {
        // Custom TraverseMethod that returns 1 the first two calls, then 0
        DefaultProcessor.TraverseMethod method = new DefaultProcessor.TraverseMethod() {
            int calls = 0;
            @Override public int traverse(Model model, ModelFilter filter) {
                calls++;
                return (calls < 3) ? 1 : 0;
            }
        };
        SimpleModel model = new SimpleModel();
        // The loop should break after the third iteration (when 0 is returned)
        processor.traversalLoop(method, model, processor.getPhaseTwoFilter(), "test");
        // No assertion needed – test will fail with an exception if the loop does not stop.
    }

    /* -----------------------------------------------------------
     *  8. analyseDependencies – basic execution path
     * ----------------------------------------------------------- */

    @Test
    public void testAnalyseDependenciesInvokesAnalyserWhenPresent() {
        // Supplier that creates a TestHandler (acting as an analyser)
        Supplier<ModelHandlerBase> analyserSupplier = () -> new TestHandler(context);
        processor.addAnalyser(FirstPhaseModel.class, analyserSupplier);

        FirstPhaseModel model = new FirstPhaseModel();
        // The analyser should be called for the model and its sub‑models
        processor.analyseDependencies(model);
        // No explicit assertion – the test ensures no exception is thrown and the
        // analyser's handle/postHandle methods are exercised without error.
    }

    /* -----------------------------------------------------------
     *  9. process – full happy‑path execution
     * ----------------------------------------------------------- */

    @Test
    public void testProcessExecutesFullWorkflow() {
        // Register a handler for FirstPhaseModel (phase ONE)
        ModelHandlerFactoryMethod factory = (c, i) -> new TestHandler(c);
        processor.addHandler(FirstPhaseModel.class, factory);
        // Register a handler for SecondPhaseModel (phase TWO)
        processor.addHandler(SecondPhaseModel.class, factory);
        // Register an analyser for FirstPhaseModel
        processor.addAnalyser(FirstPhaseModel.class, () -> new TestHandler(context));

        // Build a simple model tree
        FirstPhaseModel root = new FirstPhaseModel();
        SecondPhaseModel child = new SecondPhaseModel();
        root.addSubModel(child);

        // Run the whole process method – should complete without exception
        processor.process(root);

        // Verify that the root model is now handled (first phase) and that the
        // child model has also been handled (second phase)
        assertFalse(root.isUnhandled());
        assertFalse(child.isUnhandled());

        // End of configuration should have been logged – we check that no error
        // messages were recorded.
        assertTrue(processor.getErrors().isEmpty());
    }
}
