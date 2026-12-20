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
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class DefaultProcessorTest {

    /* -------------------------------------------------------------
     * Minimal stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation – all methods are no‑ops
     *  or return harmless defaults. */
    private static class StubContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return new StubStatusManager(); }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} implementation – does nothing. */
    private static class StubStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void add(Status status, int i, int i1, boolean b) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, int i1) {}
        @Override public void addInfo(String msg, int i, int i1, boolean b) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, int i1) {}
        @Override public void addWarn(String msg, int i, int i1, boolean b) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, int i, int i1) {}
        @Override public void addError(String msg, int i, int i1, boolean b) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1) {}
        @Override public void add(Status status, int i, boolean b, boolean b1) {}
        @Override public void addInfo(String msg, int i, boolean b) {}
        @Override public void addWarn(String msg, int i, boolean b) {}
        @Override public void addError(String msg, int i, boolean b) {}
        @Override public void addInfo(String msg, Throwable ex, int i, boolean b) {}
        @Override public void addWarn(String msg, Throwable ex, int i, boolean b) {}
        @Override public void addError(String msg, Throwable ex, int i, boolean b) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1, boolean b) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1, boolean b) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1, boolean b) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1, boolean b, boolean b1) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1, boolean b, boolean b1) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1, boolean b, boolean b1) {}
        @Override public void addInfo(String msg, Throwable ex, int i, boolean b, boolean b1) {}
        @Override public void addWarn(String msg, Throwable ex, int i, boolean b, boolean b1) {}
        @Override public void addError(String msg, Throwable ex, int i, boolean b, boolean b1) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1, boolean b, boolean b1, boolean b2) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1, boolean b, boolean b1, boolean b2) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1, boolean b, boolean b1, boolean b2) {}
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i, int i1) { return Collections.emptyList(); }
    }

    /** Simple {@link ModelHandlerBase} implementation that records invocations. */
    private static class RecordingHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;
        final boolean supported;

        public RecordingHandler(Context context, boolean supported) {
            super(context);
            this.supported = supported;
        }

        @Override protected Class<? extends Model> getSupportedModelClass() {
            return Model.class;
        }

        @Override protected boolean isSupportedModelType(Model model) {
            return supported;
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            postHandleCalled = true;
        }
    }

    /** Test‑specific {@link ModelInterpretationContext} that allows us to
     *  control dependency information. */
    private static class TestMic extends ModelInterpretationContext {
        private final Map<Model, List<String>> dependencyMap = new HashMap<>();
        private final Set<String> startedDependees = new HashSet<>();

        public TestMic(Context ctx) {
            super(ctx);
        }

        public void setDependencies(Model model, List<String> names) {
            dependencyMap.put(model, names);
        }

        public void markDependeeStarted(String name) {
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

    /* -------------------------------------------------------------
     * Helper factories
     * ------------------------------------------------------------- */

    private static ModelHandlerFactoryMethod factoryForHandler(final RecordingHandler handler) {
        return (context, mic) -> handler;
    }

    private static ModelHandlerFactoryMethod factoryForHandlerClass(final Class<? extends ModelHandlerBase> cls) {
        return (context, mic) -> {
            try {
                // use the constructor with (Context) – the tests only need a concrete instance
                return cls.getConstructor(Context.class).newInstance(context);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    /* -------------------------------------------------------------
     * Actual tests
     * ------------------------------------------------------------- */

    @Test
    public void testAddHandlerAddsToPhaseOneFilter() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        RecordingHandler handler = new RecordingHandler(ctx, true);
        processor.addHandler(Model.class, factoryForHandler(handler));

        // The class should be allowed in phase‑one filter
        Model m = new Model();
        assertEquals(FilterReply.ACCEPT, processor.getPhaseOneFilter().decide(m));
        // Phase‑two filter should *not* accept it (default is NEUTRAL → treated as DENY later)
        assertEquals(FilterReply.NEUTRAL, processor.getPhaseTwoFilter().decide(m));
    }

    @Test
    public void testMainTraverseInvokesHandlerWhenModelIsUnhandled() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        RecordingHandler handler = new RecordingHandler(ctx, true);
        processor.addHandler(Model.class, factoryForHandler(handler));

        Model model = new Model(); // by default unhandled
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(1, count);
        assertTrue(handler.handleCalled);
        assertTrue(handler.postHandleCalled);
        assertTrue(model.isHandled());
    }

    @Test
    public void testMainTraverseSkipsHandlerWhenUnsupported() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // Handler reports that the model type is not supported
        RecordingHandler handler = new RecordingHandler(ctx, false);
        processor.addHandler(Model.class, factoryForHandler(handler));

        Model model = new Model();
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(0, count);
        assertFalse(handler.handleCalled);
        assertFalse(handler.postHandleCalled);
        assertFalse(model.isHandled());
    }

    @Test
    public void testSecondPhaseTraverseHandlesWhenDependenciesStarted() {
        StubContext ctx = new StubContext();
        TestMic mic = new TestMic(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // Make the model depend on a name that we will mark as started
        Model parent = new Model();
        mic.setDependencies(parent, Arrays.asList("dep"));
        mic.markDependeeStarted("dep");

        // Register a handler for Model and explicitly allow it in phase‑two filter
        RecordingHandler handler = new RecordingHandler(ctx, true);
        processor.addHandler(Model.class, factoryForHandler(handler));
        processor.getPhaseTwoFilter().allow(Model.class);

        int count = processor.secondPhaseTraverse(parent, processor.getPhaseTwoFilter());

        assertEquals(1, count);
        assertTrue(handler.handleCalled);
        assertTrue(handler.postHandleCalled);
        assertTrue(parent.isHandled());
    }

    @Test
    public void testSecondPhaseTraverseDoesNotHandleWhenDependencyNotStartedAndNotDirectSubmodel() {
        StubContext ctx = new StubContext();
        TestMic mic = new TestMic(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        Model parent = new Model();
        mic.setDependencies(parent, Arrays.asList("dep"));
        // do NOT mark "dep" as started

        RecordingHandler handler = new RecordingHandler(ctx, true);
        processor.addHandler(Model.class, factoryForHandler(handler));
        processor.getPhaseTwoFilter().allow(Model.class);

        int count = processor.secondPhaseTraverse(parent, processor.getPhaseTwoFilter());

        assertEquals(0, count);
        assertFalse(handler.handleCalled);
        assertFalse(handler.postHandleCalled);
        assertFalse(parent.isHandled());
    }

    @Test
    public void testSecondPhaseTraverseRecursesWhenDependencyIsDirectSubmodel() {
        StubContext ctx = new StubContext();
        TestMic mic = new TestMic(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        Model parent = new Model();
        mic.setDependencies(parent, Arrays.asList("dep"));
        // dependency not started -> parent must not be handled

        // Create a NamedComponentModel submodel whose name matches the dependency
        NamedComponentModel sub = new NamedComponentModel();
        sub.setName("dep");
        parent.addSubModel(sub);

        // Handler for submodel
        RecordingHandler subHandler = new RecordingHandler(ctx, true);
        processor.addHandler(NamedComponentModel.class, factoryForHandler(subHandler));
        processor.getPhaseTwoFilter().allow(NamedComponentModel.class);

        int count = processor.secondPhaseTraverse(parent, processor.getPhaseTwoFilter());

        // Only the submodel should be handled
        assertEquals(1, count);
        assertTrue(subHandler.handleCalled);
        assertTrue(subHandler.postHandleCalled);
        assertTrue(sub.isHandled());
        assertFalse(parent.isHandled());
    }

    @Test
    public void testAnalyseDependenciesInvokesAnalyserForModelAndSubModels() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // Analyser that records invocations
        RecordingHandler analyser = new RecordingHandler(ctx, true);
        processor.addAnalyser(Model.class, () -> analyser);

        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);

        processor.analyseDependencies(root);

        // Both root and child should have been processed by the analyser
        assertTrue(analyser.handleCalled);
        assertTrue(analyser.postHandleCalled);
        // Because the same analyser instance is reused for both calls, the flags are true after the first call.
        // To be extra sure, we verify that the child was not skipped.
        assertFalse(child.isSkipped());
    }

    @Test
    public void testInstantiateHandlerWithContextOnlyConstructor() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContextOnly.class);
        assertNotNull(handler);
        assertTrue(handler instanceof HandlerWithContextOnly);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBDCConstructor() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull(handler);
        assertTrue(handler instanceof HandlerWithContextAndBDC);
    }

    @Test
    public void testInstantiateHandlerReturnsNullWhenNoSuitableConstructor() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithoutSupportedCtor.class);
        assertNull(handler);
    }

    /* -------------------------------------------------------------
     * Helper handler classes for instantiateHandler tests
     * ------------------------------------------------------------- */

    /** Has a constructor taking only {@link Context}. */
    public static class HandlerWithContextOnly extends ModelHandlerBase {
        public HandlerWithContextOnly(Context context) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Has a constructor taking {@link Context} and {@link BeanDescriptionCache}. */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {
        public HandlerWithContextAndBDC(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** No constructor that matches the expectations of {@link DefaultProcessor#instantiateHandler}. */
    public static class HandlerWithoutSupportedCtor extends ModelHandlerBase {
        public HandlerWithoutSupportedCtor() { super(null); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }
}
