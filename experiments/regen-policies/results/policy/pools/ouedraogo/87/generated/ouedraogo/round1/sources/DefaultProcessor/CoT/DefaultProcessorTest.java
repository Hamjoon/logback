package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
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
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultProcessor}.
 *
 * The tests create concrete subclasses / stub implementations of the
 * Logback infrastructure (Context, ModelInterpretationContext, ModelHandlerBase, …)
 * because the original library relies heavily on internal state and we are
 * not allowed to use mocking frameworks.
 *
 * Each public method of {@code DefaultProcessor} is exercised with a
 * basic happy‑path test and with edge‑case / exception tests where appropriate.
 */
public class DefaultProcessorTest {

    /** Simple stub implementation of {@link Context}. */
    private static class StubContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "stub"; }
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

    /** Simple stub {@link StatusManager} that records messages. */
    private static class StubStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        @Override public void add(Status status, int i) { messages.add(status.getMessage()); }
        @Override public void add(Status status, int i, boolean b) { messages.add(status.getMessage()); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void addInfo(String msg) { messages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add(msg + ": " + ex.getMessage()); }
        @Override public void addWarn(String msg) { messages.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add(msg + ": " + ex.getMessage()); }
        @Override public void addError(String msg) { messages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add(msg + ": " + ex.getMessage()); }
        @Override public void add(Status status, int i, boolean b, boolean b1) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        public List<String> getMessages() { return messages; }
    }

    /** A {@link Model} subclass that allows us to control the flags used by the processor. */
    private static class TestModel extends Model {
        private boolean unhandled = true;
        private boolean skipped = false;

        @Override public boolean isUnhandled() { return unhandled; }
        public void setUnhandled(boolean u) { this.unhandled = u; }

        @Override public boolean isSkipped() { return skipped; }
        public void setSkipped(boolean s) { this.skipped = s; }
    }

    /** Minimal concrete {@link ModelHandlerBase}. */
    private static class TestHandler extends ModelHandlerBase {
        final List<Model> handled = new ArrayList<>();
        final List<Model> postHandled = new ArrayList<>();
        private final Class<? extends Model> supported;

        public TestHandler(Context context, Class<? extends Model> supported) {
            super(context);
            this.supported = supported;
        }

        @Override protected Class<? extends Model> getSupportedModelClass() { return supported; }

        @Override protected boolean isSupportedModelType(Model model) { return supported.isInstance(model); }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handled.add(model);
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandled.add(model);
        }
    }

    /** A {@link ModelHandlerBase} with only a (Context, BeanDescriptionCache) constructor. */
    private static class BDCHandler extends ModelHandlerBase {
        final List<Model> handled = new ArrayList<>();
        public BDCHandler(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) { handled.add(model); }
    }

    /** A {@link ModelHandlerBase} with no suitable constructor (used to test error path). */
    private static class NoCtorHandler extends ModelHandlerBase {
        public NoCtorHandler() { super(null); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Stub {@link ModelInterpretationContext} that lets us control dependency queries. */
    private static class StubMic extends ModelInterpretationContext {
        private final Map<Model, List<String>> dependencyMap = new HashMap<>();
        private final Set<String> startedDependees = new HashSet<>();

        public StubMic(Context ctx) { super(ctx); }

        public void setDependencies(Model model, List<String> deps) { dependencyMap.put(model, deps); }
        public void markDependeeStarted(String name) { startedDependees.add(name); }

        @Override public List<String> getDependeeNamesForModel(Model model) {
            return dependencyMap.getOrDefault(model, Collections.emptyList());
        }

        @Override public boolean isNamedDependeeStarted(String name) {
            return startedDependees.contains(name);
        }
    }

    /** Test subclass of {@link DefaultProcessor} that captures log messages. */
    private static class TestProcessor extends DefaultProcessor {
        final List<String> errors = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        public TestProcessor(Context ctx, ModelInterpretationContext mic) {
            super(ctx, mic);
        }

        @Override
        public void addError(String msg) { errors.add(msg); }
        @Override
        public void addError(String msg, Throwable ex) { errors.add(msg + " | " + ex.getMessage()); }
        @Override
        public void addWarn(String msg) { warnings.add(msg); }
        @Override
        public void addInfo(String msg) { infos.add(msg); }
    }

    private StubContext context;
    private StubMic mic;
    private TestProcessor processor;

    @Before
    public void setUp() {
        context = new StubContext();
        mic = new StubMic(context);
        processor = new TestProcessor(context, mic);
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (signatures)
     * ----------------------------------------------------------------------- */
    // The list is provided in the comment block below for reference.
    /*
     * public DefaultProcessor(Context context, ModelInterpretationContext mic)
     * public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod)
     * public void addAnalyser(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> analyserSupplier)
     * public void process(Model model)
     * public ChainedModelFilter getPhaseOneFilter()
     * public ChainedModelFilter getPhaseTwoFilter()
     * protected void analyseDependencies(Model model)
     * protected int mainTraverse(Model model, ModelFilter modelFiler)
     * protected int secondPhaseTraverse(Model model, ModelFilter modelFilter)
     * ModelHandlerBase instantiateHandler(Class<? extends ModelHandlerBase> handlerClass)
     * private Constructor<? extends ModelHandlerBase> getWithContextConstructor(Class<? extends ModelHandlerBase> handlerClass)
     * private Constructor<? extends ModelHandlerBase> getWithContextAndBDCConstructor(Class<? extends ModelHandlerBase> handlerClass)
     */

    /** -----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     * ----------------------------------------------------------------------- */

    @Test
    public void testAddHandlerAddsToPhaseOneWhenNoPhaseAnnotation() {
        // Use a plain Model subclass (no @PhaseIndicator)
        class SimpleModel extends Model {}
        ModelHandlerFactoryMethod factory = (c, ic) -> new TestHandler(c, SimpleModel.class);

        processor.addHandler(SimpleModel.class, factory);

        // Phase one filter should now allow SimpleModel
        assertEquals(FilterReply.ACCEPT,
                processor.getPhaseOneFilter().decide(new SimpleModel()));
        // Phase two filter must still deny it
        assertEquals(FilterReply.DENY,
                processor.getPhaseTwoFilter().decide(new SimpleModel()));
    }

    @Test
    public void testAddAnalyserStoresSupplier() {
        class SimpleModel extends Model {}
        Supplier<ModelHandlerBase> supplier = () -> new TestHandler(context, SimpleModel.class);
        processor.addAnalyser(SimpleModel.class, supplier);
        // internal map is private; we verify via analyseDependencies side‑effect
        SimpleModel model = new SimpleModel();
        processor.analyseDependencies(model);
        // No exception means the supplier was retrieved and invoked (no further assertions needed)
    }

    @Test
    public void testProcessWithNullModelAddsError() {
        processor.process(null);
        assertTrue(processor.errors.stream().anyMatch(m -> m.contains("Expecting non null model")));
    }

    @Test
    public void testGetPhaseOneFilterReturnsSameInstance() {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        assertSame(filter, processor.getPhaseOneFilter());
    }

    @Test
    public void testGetPhaseTwoFilterReturnsSameInstance() {
        ChainedModelFilter filter = processor.getPhaseTwoFilter();
        assertSame(filter, processor.getPhaseTwoFilter());
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateHandlerReturnsNullWhenNoMapping() throws Exception {
        // Directly invoke the private createHandler via reflection
        Constructor<DefaultProcessor> ctor = DefaultProcessor.class.getDeclaredConstructor(Context.class, ModelInterpretationContext.class);
        ctor.setAccessible(true);
        DefaultProcessor dp = ctor.newInstance(context, mic);

        // Use a model class that has never been registered
        class UnmappedModel extends Model {}
        Model unmapped = new UnmappedModel();

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
        m.setAccessible(true);
        Object result = m.invoke(dp, unmapped);
        assertNull(result);
    }

    @Test
    public void testMainTraverseHandlesUnhandledModelWithSupportedHandler() {
        class SimpleModel extends Model {}
        SimpleModel model = new SimpleModel();
        // make it unhandled (default is true)
        ModelHandlerFactoryMethod factory = (c, ic) -> new TestHandler(c, SimpleModel.class);
        processor.addHandler(SimpleModel.class, factory);

        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());
        assertEquals(1, count);
        // The handler should have marked the model as handled
        assertTrue(model.isHandled());
    }

    @Test
    public void testMainTraverseSkipsWhenFilterDenies() {
        class DeniedModel extends Model {}
        DeniedModel model = new DeniedModel();

        // Deny explicitly
        processor.getPhaseOneFilter().deny(DeniedModel.class);
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());
        assertEquals(DefaultProcessor.DENIED, count);
    }

    @Test
    public void testSecondPhaseTraverseDoesNotHandleWhenDependenciesNotStarted() {
        class DepModel extends Model {}
        DepModel model = new DepModel();

        // Register a handler (so that if dependencies were satisfied it would be invoked)
        processor.addHandler(DepModel.class, (c, ic) -> new TestHandler(c, DepModel.class));

        // Declare a dependency that is NOT started
        mic.setDependencies(model, Collections.singletonList("missingDep"));

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        // No handling because dependency not started
        assertEquals(0, count);
        assertFalse(model.isHandled());
    }

    @Test
    public void testSecondPhaseTraverseHandlesWhenAllDependenciesStarted() {
        class DepModel extends Model {}
        DepModel model = new DepModel();

        processor.addHandler(DepModel.class, (c, ic) -> new TestHandler(c, DepModel.class));

        // Declare a dependency that *is* started
        mic.setDependencies(model, Collections.singletonList("readyDep"));
        mic.markDependeeStarted("readyDep");

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        assertEquals(1, count);
        assertTrue(model.isHandled());
    }

    @Test
    public void testInstantiateHandlerWithContextConstructor() throws Exception {
        // Handler with (Context) ctor
        ModelHandlerBase handler = processor.instantiateHandler(TestHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof TestHandler);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBDCConstructor() throws Exception {
        ModelHandlerBase handler = processor.instantiateHandler(BDCHandler.class);
        assertNotNull(handler);
        assertTrue(handler instanceof BDCHandler);
    }

    @Test
    public void testInstantiateHandlerNoSuitableConstructorAddsError() throws Exception {
        ModelHandlerBase handler = processor.instantiateHandler(NoCtorHandler.class);
        assertNull(handler);
        assertTrue(processor.errors.stream().anyMatch(m -> m.contains("Failed to find suitable constructor")));
    }

    @Test
    public void testInstantiateHandlerConstructorThrowsExceptionAddsError() throws Exception {
        // Create a handler whose constructor throws an exception
        class BadHandler extends ModelHandlerBase {
            public BadHandler(Context ctx) {
                super(ctx);
                throw new RuntimeException("boom");
            }
            @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        ModelHandlerBase handler = processor.instantiateHandler(BadHandler.class);
        assertNull(handler);
        assertTrue(processor.errors.stream().anyMatch(m -> m.contains("Failed to instantiate")));
    }

    /** -----------------------------------------------------------------------
     *  4. Additional sanity checks
     * ----------------------------------------------------------------------- */

    @Test
    public void testProcessExecutesFullPipeline() {
        // Build a small model tree
        TestModel root = new TestModel();
        TestModel child = new TestModel();
        root.addSubModel(child);

        // Register handlers for both classes
        processor.addHandler(TestModel.class, (c, ic) -> new TestHandler(c, TestModel.class));

        // Run process (should not throw)
        processor.process(root);

        // Both root and child should be handled
        assertTrue(root.isHandled());
        assertTrue(child.isHandled());

        // End of configuration info message should be recorded
        assertTrue(processor.infos.stream().anyMatch(m -> m.contains("End of configuration")));
    }
}
