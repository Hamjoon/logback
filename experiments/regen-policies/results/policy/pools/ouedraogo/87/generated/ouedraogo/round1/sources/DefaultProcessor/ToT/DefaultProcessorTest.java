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
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultProcessor}.
 *
 * <p>The tests avoid any external mocking frameworks – concrete stub
 * implementations are provided for {@link Context}, {@link Model},
 * {@link ModelHandlerBase} and related collaborators.</p>
 *
 * <p>Each public method of {@code DefaultProcessor} is exercised at
 * least once, covering normal flow, edge conditions and error paths.</p>
 */
public class DefaultProcessorTest {

    /** Simple {@link Context} implementation that records messages sent via
     * {@link ContextAwareBase#addInfo(String)},
     * {@link ContextAwareBase#addWarn(String)} and {@link ContextAwareBase#addError(String)}. */
    private static class SimpleContext implements Context {

        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        private class SimpleStatusManager implements StatusManager {
            @Override public void add(Status status) {
                // Record the message in the appropriate list based on its level.
                if (status.getLevel() == Status.ERROR) {
                    errors.add(status.getMessage());
                } else if (status.getLevel() == Status.WARN) {
                    warns.add(status.getMessage());
                } else {
                    infos.add(status.getMessage());
                }
            }
            // The remaining methods are not needed for the tests.
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
            @Override public void addInfo(String msg) { infos.add(msg); }
            @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " " + ex); }
            @Override public void addWarn(String msg) { warns.add(msg); }
            @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " " + ex); }
            @Override public void addError(String msg) { errors.add(msg); }
            @Override public void addError(String msg, Throwable ex) { errors.add(msg + " " + ex); }
        }
    }

    /** Minimal concrete {@link Model} implementation used throughout the tests. */
    private static class SimpleModel extends Model {
        private final List<Model> subModels = new ArrayList<>();
        private String tag = "simple";
        private int lineNumber = 0;
        private boolean unhandled = true; // default as in real Logback models
        private boolean handled = false;
        private boolean skipped = false;

        SimpleModel() {}

        SimpleModel(String tag) {
            this.tag = tag;
        }

        @Override public String getTag() { return tag; }
        @Override public void setTag(String tag) { this.tag = tag; }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

        @Override public List<Model> getSubModels() { return subModels; }
        @Override public void addSubModel(Model m) { subModels.add(m); }

        @Override public boolean isUnhandled() { return unhandled && !handled; }
        @Override public void markAsHandled() { this.handled = true; }
        @Override public boolean isHandled() { return handled; }
        @Override public boolean isSkipped() { return skipped; }
        @Override public void markAsSkipped() { this.skipped = true; }

        // Helper to force a model to be considered “handled” before traversal
        void setHandled(boolean h) { this.handled = h; }
    }

    /** Simple {@link ModelHandlerBase} that records whether its callbacks were invoked. */
    private static class SimpleHandler extends ModelHandlerBase {

        boolean handleCalled = false;
        boolean postHandleCalled = false;
        final Class<? extends Model> supported;

        SimpleHandler(Context ctx, Class<? extends Model> supported) {
            super(ctx);
            this.supported = supported;
        }

        SimpleHandler(Context ctx) {
            this(ctx, SimpleModel.class);
        }

        @Override protected Class<? extends Model> getSupportedModelClass() { return supported; }

        @Override protected boolean isSupportedModelType(Model model) {
            return supported.isInstance(model);
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled = true;
        }
    }

    /** Factory method used in tests to produce a {@link SimpleHandler}. */
    private static class SimpleHandlerFactory implements ModelHandlerFactoryMethod {
        private final Context ctx;
        SimpleHandlerFactory(Context ctx) { this.ctx = ctx; }
        @Override public ModelHandlerBase make(Context context, ModelInterpretationContext ic) {
            return new SimpleHandler(context);
        }
    }

    /** Handler class that defines both possible constructors – used to test
     * {@link DefaultProcessor#instantiateHandler(Class)}. */
    private static class DualConstructorHandler extends ModelHandlerBase {

        boolean ctorWithContextUsed = false;
        boolean ctorWithContextAndBdcUsed = false;

        public DualConstructorHandler(Context ctx) {
            super(ctx);
            ctorWithContextUsed = true;
        }

        public DualConstructorHandler(Context ctx, BeanDescriptionCache bdc) {
            super(ctx);
            ctorWithContextAndBdcUsed = true;
        }

        @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        processor = new DefaultProcessor(context, mic);
    }

    /** --------------------------------------------------------------------- *
     *  Test addHandler – default (no PhaseIndicator) models are placed in
     *  phase‑one filter. The filter must subsequently ACCEPT such models.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddHandlerAddsToPhaseOneFilter() {
        processor.addHandler(SimpleModel.class, new SimpleHandlerFactory(context));
        // By default the filter is empty, after registration the type is allowed
        assertTrue(processor.getPhaseOneFilter().decide(new SimpleModel()) != FilterReply.DENY);
        // Phase‑two filter must still deny the type
        assertEquals(FilterReply.DENY, processor.getPhaseTwoFilter().decide(new SimpleModel()));
    }

    /** --------------------------------------------------------------------- *
     *  Test addAnalyser – the analyser supplier should be stored and later
     *  invoked during {@link DefaultProcessor#analyseDependencies(Model)}.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddAnalyserIsUsedDuringDependencyAnalysis() {
        // analyser that flips a flag when its handle method runs
        class TestAnalyser extends ModelHandlerBase {
            boolean handled = false;
            TestAnalyser(Context ctx) { super(ctx); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) { handled = true; }
        }
        TestAnalyser analyser = new TestAnalyser(context);
        processor.addAnalyser(SimpleModel.class, () -> analyser);
        SimpleModel root = new SimpleModel();
        processor.analyseDependencies(root);
        assertTrue(analyser.handled);
    }

    /** --------------------------------------------------------------------- *
     *  process(null) must log an error and return without NPE.
     *  --------------------------------------------------------------------- */
    @Test
    public void testProcessWithNullModelLogsError() {
        processor.process(null);
        // The SimpleContext records errors via its StatusManager
        assertFalse(context.errors.isEmpty());
        assertTrue(context.errors.get(0).contains("Expecting non null model"));
    }

    /** --------------------------------------------------------------------- *
     *  mainTraverse – a single unhandled model with a registered handler
     *  should be handled exactly once and counted.
     *  --------------------------------------------------------------------- */
    @Test
    public void testMainTraverseHandlesModel() {
        processor.addHandler(SimpleModel.class, new SimpleHandlerFactory(context));
        SimpleModel model = new SimpleModel();
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());
        assertEquals(1, count);
        // verify that the handler's callbacks were invoked
        SimpleHandler handler = (SimpleHandler) processor.createHandler(model);
        // after traversal the handler instance used inside mainTraverse is not exposed,
        // so we verify via side‑effects on the model (it must be marked handled)
        assertTrue(model.isHandled());
    }

    /** --------------------------------------------------------------------- *
     *  secondPhaseTraverse – when no dependencies are declared, the model
     *  should be handled in the second phase as well.
     *  --------------------------------------------------------------------- */
    @Test
    public void testSecondPhaseTraverseHandlesWhenNoDependencies() {
        processor.addHandler(SimpleModel.class, new SimpleHandlerFactory(context));
        SimpleModel model = new SimpleModel();
        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        assertEquals(1, count);
        assertTrue(model.isHandled());
    }

    /** --------------------------------------------------------------------- *
     *  secondPhaseTraverse – when a model has an unmet dependency and the
     *  dependency is **not** a direct sub‑model, the traversal must stop
     *  without handling the model.
     *  --------------------------------------------------------------------- */
    @Test
    public void testSecondPhaseTraverseSkipsWhenDependencyNotMetAndNotDirectSubmodel() {
        // Declare a dependency that is not started
        mic.addDependencyDefinition(new DependencyDefinition("missingDep"));
        SimpleModel model = new SimpleModel();
        // The mic will report the dependency as not started
        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        assertEquals(0, count);
        assertFalse(model.isHandled());
    }

    /** --------------------------------------------------------------------- *
     *  dependencyIsADirectSubmodel – a model that contains a named sub‑model
     *  matching a dependency name should return true.
     *  --------------------------------------------------------------------- */
    @Test
    public void testDependencyIsDirectSubmodel() throws Exception {
        // Prepare dependency name
        mic.addDependencyDefinition(new DependencyDefinition("namedComp"));
        // Model with a NamedComponentModel sub‑model having that name
        SimpleModel parent = new SimpleModel();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("namedComp");
        parent.addSubModel(child);
        // Invoke the private method via reflection
        java.lang.reflect.Method m = DefaultProcessor.class
                .getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, parent);
        assertTrue(result);
    }

    /** --------------------------------------------------------------------- *
     *  allDependenciesStarted – when mic reports all dependencies started,
     *  the method must return true.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAllDependenciesStartedWhenAllStarted() {
        // Register and start a dependency
        mic.addDependencyDefinition(new DependencyDefinition("dep"));
        mic.markStartOfNamedDependee("dep");
        SimpleModel model = new SimpleModel();
        // Use reflection to call the private method
        try {
            java.lang.reflect.Method m = DefaultProcessor.class
                    .getDeclaredMethod("allDependenciesStarted", Model.class);
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(processor, model);
            assertTrue(result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** --------------------------------------------------------------------- *
     *  createHandler – when no factory method is registered the processor
     *  must log an error and return null.
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateHandlerWithoutFactoryLogsError() {
        SimpleModel model = new SimpleModel();
        ModelHandlerBase handler = processor.createHandler(model);
        assertNull(handler);
        assertFalse(context.errors.isEmpty());
        assertTrue(context.errors.get(0).contains("Can't handle model"));
    }

    /** --------------------------------------------------------------------- *
     *  instantiateHandler – prefers the (Context) constructor over the
     *  (Context, BeanDescriptionCache) constructor.
     *  --------------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerPrefersContextConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(DualConstructorHandler.class);
        assertNotNull(handler);
        DualConstructorHandler dch = (DualConstructorHandler) handler;
        assertTrue(dch.ctorWithContextUsed);
        assertFalse(dch.ctorWithContextAndBdcUsed);
    }

    /** --------------------------------------------------------------------- *
     *  instantiateHandler – when no suitable constructor exists, the method
     *  must return null and log an error.
     *  --------------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerWithNoSuitableCtorLogsError() {
        // Handler with a private constructor (no public ones)
        class NoCtorHandler extends ModelHandlerBase {
            private NoCtorHandler() { super(context); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }
        ModelHandlerBase handler = processor.instantiateHandler(NoCtorHandler.class);
        assertNull(handler);
        assertFalse(context.errors.isEmpty());
        assertTrue(context.errors.get(0).contains("Failed to find suitable constructor"));
    }

    /** --------------------------------------------------------------------- *
     *  traversalLoop – ensures that the loop stops early when a traversal
     *  method returns zero.
     *  --------------------------------------------------------------------- */
    @Test
    public void testTraversalLoopStopsWhenZeroReturned() throws Exception {
        // Create a TraverseMethod that returns 1 on first call and 0 afterwards
        DefaultProcessor.TraverseMethod tm = new DefaultProcessor.TraverseMethod() {
            int call = 0;
            @Override public int traverse(Model model, ModelFilter filter) {
                return ++call == 1 ? 1 : 0;
            }
        };
        // Use reflection to invoke private traversalLoop
        java.lang.reflect.Method loop = DefaultProcessor.class
                .getDeclaredMethod("traversalLoop", DefaultProcessor.TraverseMethod.class,
                        Model.class, ModelFilter.class, String.class);
        loop.setAccessible(true);
        // No exception means the loop honoured the early‑exit condition
        loop.invoke(processor, tm, new SimpleModel(), processor.getPhaseTwoFilter(), "test");
        // No assertions – the test passes if no infinite loop occurs
    }

    /** --------------------------------------------------------------------- *
     *  end‑to‑end process – with a simple model tree, verify that the three
     *  phases are executed and the final info message is recorded.
     *  --------------------------------------------------------------------- */
    @Test
    public void testProcessRunsAllPhases() {
        // Register handler for SimpleModel (phase ONE)
        processor.addHandler(SimpleModel.class, new SimpleHandlerFactory(context));
        // Register a second‑phase handler (same class, but we add it again – it will be
        // placed in phase‑two as well because the filter is independent)
        processor.addHandler(SimpleModel.class, new SimpleHandlerFactory(context));

        // Build a tiny model tree: root -> child
        SimpleModel root = new SimpleModel("root");
        SimpleModel child = new SimpleModel("child");
        root.addSubModel(child);

        // Run the full process
        processor.process(root);

        // Both root and child should be marked handled after phase one
        assertTrue(root.isHandled());
        assertTrue(child.isHandled());

        // The final info message must be present
        assertFalse(context.infos.isEmpty());
        assertTrue(context.infos.get(context.infos.size() - 1).contains("End of configuration."));
    }
}
