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
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.INamedModel;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultProcessor}.  The tests use only the public
 * APIs that are listed in the problem description and create tiny concrete
 * implementations for the few abstract types (Context, ModelHandlerBase, etc.).
 */
public class DefaultProcessorTest {

    // ------------------------------------------------------------------------
    // Minimal stub implementations required for the tests
    // ------------------------------------------------------------------------

    /** Very small {@link Context} implementation. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // PropertyContainer methods (default implementations are fine)
    }

    /** Simple {@link StatusManager} that stores messages in a list. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public List<Status> getStatusList() { return statusList; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, String s1) {}
    }

    /** A concrete {@link ModelHandlerBase} that records calls. */
    static class RecordingHandler extends ModelHandlerBase {
        final List<String> events = new ArrayList<>();

        public RecordingHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return Model.class; // accept any Model
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            return true;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            events.add("handle:" + model.getTag());
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            events.add("postHandle:" + model.getTag());
        }
    }

    /** Handler with a (Context, BeanDescriptionCache) constructor. */
    static class HandlerWithTwoArgs extends ModelHandlerBase {
        public HandlerWithTwoArgs(Context context, BeanDescriptionCache bdc) {
            super(context);
        }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler with only a (Context) constructor. */
    static class HandlerWithOneArg extends ModelHandlerBase {
        public HandlerWithOneArg(Context context) {
            super(context);
        }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    // ------------------------------------------------------------------------
    // Test fixtures
    // ------------------------------------------------------------------------

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        processor = new DefaultProcessor(context, mic);
    }

    // ------------------------------------------------------------------------
    // Tests for addHandler
    // ------------------------------------------------------------------------

    @Test
    public void addHandlerRegistersHandlerAndAddsToPhaseOneFilter() {
        // arrange
        ModelHandlerFactoryMethod factory = (c, ic) -> new RecordingHandler(c);
        // act
        processor.addHandler(Model.class, factory);
        // assert
        assertTrue(processor.getPhaseOneFilter().decide(new Model()) != FilterReply.DENY);
        // The handler map must contain the entry.
        // (Reflection is not needed – we can simply invoke a traversal that will use it.)
        Model root = new Model();
        root.setTag("root");
        int handled = processor.mainTraverse(root, processor.getPhaseOneFilter());
        assertEquals(1, handled);
    }

    // ------------------------------------------------------------------------
    // Tests for process (null model)
    // ------------------------------------------------------------------------

    @Test
    public void processWithNullModelLogsErrorAndDoesNotPushObject() {
        // act
        processor.process(null);
        // The object stack should stay empty because initialObjectPush is skipped.
        assertTrue(mic.isObjectStackEmpty());
        // The status manager should contain at least one error message.
        assertFalse(context.getStatusManager().getCopyOfStatusList().isEmpty());
    }

    // ------------------------------------------------------------------------
    // Tests for mainTraverse handling
    // ------------------------------------------------------------------------

    @Test
    public void mainTraverseInvokesHandlerAndPostHandleWhenModelIsUnhandled() {
        // arrange
        RecordingHandler handler = new RecordingHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;
        processor.addHandler(Model.class, factory);

        Model model = new Model();
        model.setTag("testModel");

        // act
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        // assert
        assertEquals(1, count);
        assertEquals(Arrays.asList("handle:testModel", "postHandle:testModel"), handler.events);
        assertTrue(model.isHandled());
    }

    // ------------------------------------------------------------------------
    // Tests for dependency analysis (analyseDependencies)
    // ------------------------------------------------------------------------

    @Test
    public void analyseDependenciesInvokesAnalyserWhenRegisteredAndModelNotSkipped() {
        // arrange
        RecordingHandler analyser = new RecordingHandler(context);
        Supplier<ModelHandlerBase> supplier = () -> analyser;
        processor.addAnalyser(Model.class, supplier);

        Model model = new Model();
        model.setTag("depModel");
        // act
        processor.analyseDependencies(model);
        // assert
        // The analyser should have been called twice: handle then postHandle
        assertEquals(Arrays.asList("handle:depModel", "postHandle:depModel"), analyser.events);
    }

    // ------------------------------------------------------------------------
    // Tests for secondPhaseTraverse with dependencies
    // ------------------------------------------------------------------------

    @Test
    public void secondPhaseTraverseHandlesModelOnlyWhenAllDependenciesStarted() {
        // arrange
        RecordingHandler handler = new RecordingHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;
        processor.addHandler(Model.class, factory);

        // Model that depends on a named component "myComp"
        Model model = new Model();
        model.setTag("dependent");
        mic.addDependencyDefinition(new DependencyDefinition("myComp", null)); // dummy definition
        // mic will report the dependency name
        // Initially the dependency is not started
        // act - first call (dependency not started)
        int countBefore = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());
        // start the dependency
        mic.markStartOfNamedDependee("myComp");
        // act - second call (dependency started)
        int countAfter = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        // assert
        assertEquals(0, countBefore);
        assertEquals(1, countAfter);
        assertEquals(Collections.singletonList("handle:dependent"), handler.events);
    }

    // ------------------------------------------------------------------------
    // Tests for instantiateHandler constructor selection
    // ------------------------------------------------------------------------

    @Test
    public void instantiateHandlerPrefersContextConstructorWhenAvailable() {
        // arrange
        // HandlerWithOneArg has only the (Context) ctor
        ModelHandlerBase instance = processor.instantiateHandler(HandlerWithOneArg.class);
        // assert
        assertNotNull(instance);
        assertTrue(instance instanceof HandlerWithOneArg);
    }

    @Test
    public void instantiateHandlerUsesContextAndBDCConstructorWhenContextOnlyMissing() {
        // arrange
        // HandlerWithTwoArgs has only the (Context, BeanDescriptionCache) ctor
        ModelHandlerBase instance = processor.instantiateHandler(HandlerWithTwoArgs.class);
        // assert
        assertNotNull(instance);
        assertTrue(instance instanceof HandlerWithTwoArgs);
    }

    // ------------------------------------------------------------------------
    // Tests for allDependenciesStarted
    // ------------------------------------------------------------------------

    @Test
    public void allDependenciesStartedReturnsTrueWhenNoDependencies() {
        Model model = new Model();
        assertTrue(processor.allDependenciesStarted(model));
    }

    @Test
    public void allDependenciesStartedReturnsFalseWhenADependeeNotStarted() {
        // arrange a dependency name that is not marked as started
        Model model = new Model();
        mic.addDependencyDefinition(new DependencyDefinition("missingDep", null));
        // act
        boolean result = processor.allDependenciesStarted(model);
        // assert
        assertFalse(result);
    }

    @Test
    public void allDependenciesStartedReturnsTrueWhenAllDependeesStarted() {
        Model model = new Model();
        mic.addDependencyDefinition(new DependencyDefinition("readyDep", null));
        mic.markStartOfNamedDependee("readyDep");
        assertTrue(processor.allDependenciesStarted(model));
    }

    // ------------------------------------------------------------------------
    // Tests for dependencyIsADirectSubmodel
    // ------------------------------------------------------------------------

    @Test
    public void dependencyIsADirectSubmodelDetectsMatchingNamedComponent() {
        // arrange a model with a NamedComponentModel child named "compA"
        Model parent = new Model();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("compA");
        parent.addSubModel(child);
        // declare a dependency on "compA"
        mic.addDependencyDefinition(new DependencyDefinition("compA", null));

        // act
        boolean result = processor.dependencyIsADirectSubmodel(parent);
        // assert
        assertTrue(result);
    }

    @Test
    public void dependencyIsADirectSubmodelReturnsFalseWhenNoMatchingSubmodel() {
        // arrange a model with a NamedComponentModel child named "other"
        Model parent = new Model();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("other");
        parent.addSubModel(child);
        // declare a dependency on "compB"
        mic.addDependencyDefinition(new DependencyDefinition("compB", null));

        // act
        boolean result = processor.dependencyIsADirectSubmodel(parent);
        // assert
        assertFalse(result);
    }

    // ------------------------------------------------------------------------
    // Tests for traversalLoop (indirectly via process)
    // ------------------------------------------------------------------------

    @Test
    public void processExecutesSecondPhaseTraverseWithLoopLimit() {
        // arrange a handler that will be invoked in the second phase
        RecordingHandler secondHandler = new RecordingHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> secondHandler;
        processor.addHandler(Model.class, factory);

        // second phase filter must allow Model
        processor.getPhaseTwoFilter().allow(Model.class);

        Model root = new Model();
        root.setTag("root");

        // act
        processor.process(root);

        // The second phase is called inside a loop that repeats up to 3 times.
        // Since the model is handled the first time, subsequent iterations find
        // no unhandled models, so the handler should be called exactly once.
        assertEquals(Collections.singletonList("handle:root"), secondHandler.events);
    }
}
