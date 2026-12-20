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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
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
import static org.hamcrest.Matchers.*;

public class DefaultProcessorTest {

    /* -------------------------------------------------------------
     * Minimal test infrastructure – a dummy Context and StatusManager
     * ------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, String s) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addInfo(String s, int i) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addError(String s, int i) {}
        @Override public void addInfo(String s, int i, String s1) {}
        @Override public void addWarn(String s, int i, String s1) {}
        @Override public void addError(String s, int i, String s1) {}
    }

    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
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
    }

    /* -------------------------------------------------------------
     * Simple Model subclasses used in the tests
     * ------------------------------------------------------------- */
    private static class SimpleModel extends Model {
        private final List<Model> subModels = new ArrayList<>();

        @Override public List<Model> getSubModels() { return subModels; }
        @Override public String getTag() { return "simple"; }
        @Override public int getLineNumber() { return 0; }
        @Override public String idString() { return "SimpleModel"; }
    }

    private static class DependentModel extends SimpleModel {
        @Override public String getTag() { return "dependent"; }
        @Override public String idString() { return "DependentModel"; }
    }

    private static class NamedSubModel extends NamedComponentModel {
        private final String name;

        NamedSubModel(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public String getTag() { return "named"; }
        @Override public String idString() { return "NamedSubModel:" + name; }
    }

    /* -------------------------------------------------------------
     * Minimal ModelInterpretationContext that can be instructed about
     * dependencies.
     * ------------------------------------------------------------- */
    private static class TestMic extends ModelInterpretationContext {
        private final Map<Model, List<String>> dependencyMap = new HashMap<>();
        private final Set<String> started = new HashSet<>();

        TestMic(Context context) { super(context); }

        void setDependencies(Model model, List<String> names) {
            dependencyMap.put(model, names);
        }

        void markStarted(String name) {
            started.add(name);
        }

        @Override
        public List<String> getDependeeNamesForModel(Model model) {
            return dependencyMap.getOrDefault(model, Collections.emptyList());
        }

        @Override
        public boolean isNamedDependeeStarted(String name) {
            return started.contains(name);
        }
    }

    /* -------------------------------------------------------------
     * Concrete ModelHandlerBase implementations used for verification
     * ------------------------------------------------------------- */
    private static class TestHandler extends ModelHandlerBase {
        static boolean handled = false;
        static boolean postHandled = false;

        TestHandler(Context context) { super(context); }

        @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandled = true;
        }
    }

    private static class HandlerWithContext extends ModelHandlerBase {
        HandlerWithContext(Context context) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    private static class HandlerWithContextAndBdc extends ModelHandlerBase {
        HandlerWithContextAndBdc(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return SimpleModel.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    private TestContext testContext;
    private TestMic testMic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        testContext = new TestContext();
        testMic = new TestMic(testContext);
        processor = new DefaultProcessor(testContext, testMic);
        // reset static flags
        TestHandler.handled = false;
        TestHandler.postHandled = false;
    }

    /* -------------------------------------------------------------
     * 1. addHandler – default processing phase (no annotation)
     * ------------------------------------------------------------- */
    @Test
    public void testAddHandlerAddsToPhaseOneFilter() {
        ModelHandlerFactoryMethod factory = (ctx, ic) -> new HandlerWithContext(ctx);
        processor.addHandler(SimpleModel.class, factory);

        // The filter should now allow SimpleModel instances
        SimpleModel model = new SimpleModel();
        FilterReply reply = processor.getPhaseOneFilter().decide(model);
        assertThat(reply, is(not(FilterReply.DENY)));
    }

    /* -------------------------------------------------------------
     * 2. process(null) should record an error
     * ------------------------------------------------------------- */
    @Test
    public void testProcessNullModelAddsError() {
        processor.process(null);
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        boolean found = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Expecting non null model to process"));
        assertTrue("Expected error about null model", found);
    }

    /* -------------------------------------------------------------
     * 3. mainTraverse should invoke handler for an unhandled model
     * ------------------------------------------------------------- */
    @Test
    public void testMainTraverseHandlesUnhandledModel() {
        // register a handler for SimpleModel
        ModelHandlerFactoryMethod factory = (ctx, ic) -> new TestHandler(ctx);
        processor.addHandler(SimpleModel.class, factory);

        SimpleModel model = new SimpleModel();

        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(1, count);
        assertTrue("Model should be marked handled", model.isHandled());
        assertTrue("Handler.handle should have been called", TestHandler.handled);
        assertTrue("Handler.postHandle should have been called", TestHandler.postHandled);
    }

    /* -------------------------------------------------------------
     * 4. secondPhaseTraverse respects dependency start state
     * ------------------------------------------------------------- */
    @Test
    public void testSecondPhaseTraverseRespectsUnstartedDependency() {
        // The model depends on a named component that has NOT been started
        DependentModel model = new DependentModel();
        testMic.setDependencies(model, Collections.singletonList("myDep"));

        // Register a handler for DependentModel
        ModelHandlerFactoryMethod factory = (ctx, ic) -> new TestHandler(ctx);
        processor.addHandler(DependentModel.class, factory);

        // Ensure the dependency is NOT marked as started
        // (no call to testMic.markStarted)

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        // Since the dependency is not started, handler.handle must NOT be invoked
        assertEquals(0, count);
        assertFalse("Handler.handle must not be called when dependency not started", TestHandler.handled);
    }

    /* -------------------------------------------------------------
     * 5. secondPhaseTraverse should invoke handler when dependencies are started
     * ------------------------------------------------------------- */
    @Test
    public void testSecondPhaseTraverseWithStartedDependency() {
        DependentModel model = new DependentModel();
        testMic.setDependencies(model, Collections.singletonList("myDep"));
        testMic.markStarted("myDep"); // mark dependency as started

        ModelHandlerFactoryMethod factory = (ctx, ic) -> new TestHandler(ctx);
        processor.addHandler(DependentModel.class, factory);

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        assertEquals(1, count);
        assertTrue("Handler.handle should be called when dependency is started", TestHandler.handled);
        assertTrue("Handler.postHandle should be called", TestHandler.postHandled);
    }

    /* -------------------------------------------------------------
     * 6. instantiateHandler finds the correct constructor (Context only)
     * ------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerWithContextOnly() {
        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull("Handler with Context constructor should be instantiated", handler);
        assertTrue(handler instanceof HandlerWithContext);
    }

    /* -------------------------------------------------------------
     * 7. instantiateHandler finds the constructor with Context & BDC
     * ------------------------------------------------------------- */
    @Test
    public void testInstantiateHandlerWithContextAndBdc() {
        // need a BeanDescriptionCache – it requires a Context
        BeanDescriptionCache bdc = new BeanDescriptionCache(testContext);
        // The processor will pass the BDC from the MIC; we just need a MIC that returns it
        // (ModelInterpretationContext already provides getBeanDescriptionCache())
        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContextAndBdc.class);
        assertNotNull("Handler with Context+BDC constructor should be instantiated", handler);
        assertTrue(handler instanceof HandlerWithContextAndBdc);
    }

    /* -------------------------------------------------------------
     * 8. traversalLoop stops after a pass that returns zero
     * ------------------------------------------------------------- */
    @Test
    public void testTraversalLoopStopsWhenZeroReturned() {
        // Create a TraverseMethod that returns 1 the first time and 0 thereafter
        class CounterTraverseMethod implements DefaultProcessor.TraverseMethod {
            private int calls = 0;
            @Override public int traverse(Model model, ModelFilter filter) {
                calls++;
                return calls == 1 ? 1 : 0;
            }
        }

        CounterTraverseMethod method = new CounterTraverseMethod();
        SimpleModel root = new SimpleModel();

        // Use reflection to invoke the private method (acceptable for unit tests)
        try {
            java.lang.reflect.Method tm = DefaultProcessor.class.getDeclaredMethod(
                    "traversalLoop",
                    DefaultProcessor.TraverseMethod.class,
                    Model.class,
                    ModelFilter.class,
                    String.class);
            tm.setAccessible(true);
            tm.invoke(processor, method, root, processor.getPhaseTwoFilter(), "testPhase");
        } catch (Exception e) {
            fail("Reflection call failed: " + e.getMessage());
        }

        // The method should have been called exactly twice (1 then 0)
        assertEquals(2, method.calls);
    }
}
