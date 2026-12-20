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
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultProcessor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API signatures</li>
 *   <li>Basic successful flows</li>
 *   <li>Edge cases such as null model, missing handlers, unsupported model types</li>
 *   <li>Exception handling in handlers</li>
 *   <li>Dependency analysis helpers</li>
 *   <li>Handler instantiation via different constructors</li>
 * </ul>
 */
public class DefaultProcessorTest {

    /** Simple {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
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

    /** Simple {@link ModelHandlerBase} that records method invocations. */
    private static class RecordingHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;
        final Class<? extends Model> supported;

        public RecordingHandler(Context context, Class<? extends Model> supported) {
            super(context);
            this.supported = supported;
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            return supported.isAssignableFrom(model.getClass());
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            handleCalled = true;
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            postHandleCalled = true;
        }
    }

    /** Handler that throws an exception from {@code handle}. */
    private static class ThrowingHandler extends ModelHandlerBase {
        public ThrowingHandler(Context context) { super(context); }
        @Override
        protected boolean isSupportedModelType(Model model) { return true; }
        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            throw new ModelHandlerException("forced");
        }
    }

    /** Handler with a constructor that takes (Context, BeanDescriptionCache). */
    private static class CtxAndBdcHandler extends ModelHandlerBase {
        public CtxAndBdcHandler(Context ctx, BeanDescriptionCache bdc) { super(ctx); }
        @Override
        protected boolean isSupportedModelType(Model model) { return true; }
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler with a constructor that takes only (Context). */
    private static class CtxOnlyHandler extends ModelHandlerBase {
        public CtxOnlyHandler(Context ctx) { super(ctx); }
        @Override
        protected boolean isSupportedModelType(Model model) { return true; }
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler without any recognised constructor – used to test failure path. */
    private static class NoSuitableCtorHandler extends ModelHandlerBase {
        public NoSuitableCtorHandler() { super(null); }
        @Override
        protected boolean isSupportedModelType(Model model) { return true; }
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Minimal {@link ModelInterpretationContext} that lets us control dependency queries. */
    private static class TestMic extends ModelInterpretationContext {
        private List<String> dependeeNames = new ArrayList<>();
        private java.util.Set<String> started = new java.util.HashSet<>();

        public TestMic(Context ctx) { super(ctx); }

        public void setDependeeNames(List<String> names) { this.dependeeNames = names; }

        public void markDependeeStarted(String name) { started.add(name); }

        @Override
        public List<String> getDependeeNamesForModel(Model model) {
            return dependeeNames;
        }

        @Override
        public boolean isNamedDependeeStarted(String name) {
            return started.contains(name);
        }
    }

    private SimpleContext context;
    private TestMic mic;
    private DefaultProcessor processor;

    /** Collects messages sent to {@code addError} for verification. */
    private static class TestProcessor extends DefaultProcessor {
        String lastError = null;
        String lastInfo = null;
        public TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }
        @Override
        public void addError(String msg) { lastError = msg; }
        @Override
        public void addError(String msg, Throwable ex) { lastError = msg + " : " + ex.getMessage(); }
        @Override
        public void addInfo(String msg) { lastInfo = msg; }
    }

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new TestMic(context);
        processor = new TestProcessor(context, mic);
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    //   DefaultProcessor(Context context, ModelInterpretationContext mic)
    //   void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod)
    //   void addAnalyser(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> analyserSupplier)
    //   void process(Model model)
    //   ChainedModelFilter getPhaseOneFilter()
    //   ChainedModelFilter getPhaseTwoFilter()
    //   protected void analyseDependencies(Model model)
    //   protected int mainTraverse(Model model, ModelFilter modelFiler)
    //   protected int secondPhaseTraverse(Model model, ModelFilter modelFilter)
    //   ModelHandlerBase instantiateHandler(Class<? extends ModelHandlerBase> handlerClass)
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddHandlerRegistersHandlerAndUpdatesPhaseFilter() {
        // Arrange: a dummy model class (no @PhaseIndicator -> defaults to FIRST)
        class DummyModel extends Model {}
        ModelHandlerFactoryMethod factory = (ctx, ic) -> new RecordingHandler(ctx, DummyModel.class);

        // Act
        processor.addHandler(DummyModel.class, factory);

        // Assert: the handler map contains the entry
        // (access via reflection because the map is private)
        try {
            java.lang.reflect.Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<Class<? extends Model>, ModelHandlerFactoryMethod> map =
                    (java.util.Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);
            assertTrue("Handler map should contain DummyModel", map.containsKey(DummyModel.class));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // The phase‑one filter must allow this class (i.e. not DENY)
        Model dummyInstance = new DummyModel();
        FilterReply reply = processor.getPhaseOneFilter().decide(dummyInstance);
        assertNotEquals("Phase‑one filter should not deny the model", FilterReply.DENY, reply);
    }

    @Test
    public void testAddAnalyserRegistersSupplier() {
        class DummyModel extends Model {}
        Supplier<ModelHandlerBase> supplier = () -> new RecordingHandler(context, DummyModel.class);
        processor.addAnalyser(DummyModel.class, supplier);

        // Verify via reflection
        try {
            java.lang.reflect.Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                    (java.util.Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);
            assertTrue("Analyser map should contain DummyModel", map.containsKey(DummyModel.class));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testProcessNullModelAddsErrorAndReturns() {
        TestProcessor tp = (TestProcessor) processor;
        tp.process(null);
        assertNotNull("Error should be recorded for null model", tp.lastError);
        assertTrue(tp.lastError.contains("Expecting non null model"));
    }

    @Test
    public void testMainTraverseHandlesUnhandledModel() {
        class DummyModel extends Model {}
        RecordingHandler handler = new RecordingHandler(context, DummyModel.class);
        ModelHandlerFactoryMethod factory = (ctx, ic) -> handler;
        processor.addHandler(DummyModel.class, factory);

        DummyModel model = new DummyModel(); // default is unhandled, not skipped
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals("Handler should have been invoked once", 1, count);
        assertTrue("handle() should have been called", handler.handleCalled);
        assertTrue("postHandle() should have been called", handler.postHandleCalled);
    }

    @Test
    public void testMainTraverseUnsupportedModelTypeLogsWarningAndReturnsZero() {
        class SupportedModel extends Model {}
        class UnsupportedModel extends Model {}
        // Handler supports SupportedModel only
        RecordingHandler handler = new RecordingHandler(context, SupportedModel.class);
        ModelHandlerFactoryMethod factory = (ctx, ic) -> handler;
        processor.addHandler(UnsupportedModel.class, factory);

        UnsupportedModel model = new UnsupportedModel();
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals("Unsupported model type should produce count 0", 0, count);
        assertFalse("handle() must not be called for unsupported type", handler.handleCalled);
    }

    @Test
    public void testSecondPhaseTraverseRespectsDependencies() {
        class DummyModel extends Model {}
        RecordingHandler handler = new RecordingHandler(context, DummyModel.class);
        ModelHandlerFactoryMethod factory = (ctx, ic) -> handler;
        processor.addHandler(DummyModel.class, factory);

        // Mic reports a dependency that is not started
        mic.setDependeeNames(Collections.singletonList("missingDep"));
        // No dependency is marked as started

        DummyModel model = new DummyModel();
        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        // Because dependencies are not started and the model is not a direct submodel,
        // the handler should NOT be invoked.
        assertEquals("Handler should not run when dependencies are missing", 0, count);
        assertFalse(handler.handleCalled);
    }

    @Test
    public void testSecondPhaseTraverseWhenDependencyIsDirectSubmodelAllowsHandling() {
        class DummyModel extends Model {}
        RecordingHandler handler = new RecordingHandler(context, DummyModel.class);
        ModelHandlerFactoryMethod factory = (ctx, ic) -> handler;
        processor.addHandler(DummyModel.class, factory);

        // Mic reports a dependency named "subDep"
        mic.setDependeeNames(Collections.singletonList("subDep"));
        // Dependency not started – but we will make it a direct submodel
        DummyModel model = new DummyModel();

        // Create a NamedComponentModel submodel with matching name
        NamedComponentModel sub = new NamedComponentModel();
        sub.setName("subDep");
        model.addSubModel(sub);

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        // The direct‑submodel shortcut should let the handler run even though the
        // dependency is not started.
        assertEquals("Handler should run because dependency is a direct submodel", 1, count);
        assertTrue(handler.handleCalled);
    }

    @Test
    public void testInstantiateHandlerWithContextConstructor() {
        ModelHandlerBase h = processor.instantiateHandler(CtxOnlyHandler.class);
        assertNotNull("Handler with (Context) ctor should be instantiated", h);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBDcConstructor() {
        ModelHandlerBase h = processor.instantiateHandler(CtxAndBdcHandler.class);
        assertNotNull("Handler with (Context, BeanDescriptionCache) ctor should be instantiated", h);
    }

    @Test
    public void testInstantiateHandlerNoSuitableConstructorReturnsNullAndLogsError() {
        TestProcessor tp = (TestProcessor) processor;
        ModelHandlerBase h = processor.instantiateHandler(NoSuitableCtorHandler.class);
        assertNull("Handler without suitable ctor must return null", h);
        assertNotNull("Error should be logged for missing constructor", tp.lastError);
        assertTrue(tp.lastError.contains("Failed to find suitable constructor"));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testHandlerHandleExceptionIsCaughtAndLogged() {
        class DummyModel extends Model {}
        ModelHandlerFactoryMethod factory = (ctx, ic) -> new ThrowingHandler(ctx);
        processor.addHandler(DummyModel.class, factory);

        DummyModel model = new DummyModel();
        TestProcessor tp = (TestProcessor) processor;
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        // Exception should be caught; traversal should continue returning 0
        assertEquals("Count should be 0 when handler throws", 0, count);
        assertNotNull("Error should be recorded", tp.lastError);
        assertTrue(tp.lastError.contains("Failed to traverse model"));
    }

    @Test
    public void testAllDependenciesStartedTrueWhenNoDependencies() {
        // No dependencies configured => should be true
        assertTrue("When mic returns null/empty list, allDependenciesStarted must be true",
                invokeAllDependenciesStarted(processor, new Model()));
    }

    @Test
    public void testAllDependenciesStartedFalseWhenOneIsMissing() {
        mic.setDependeeNames(java.util.Arrays.asList("a", "b"));
        // Mark only "a" as started
        mic.markDependeeStarted("a");

        Model model = new Model();
        assertFalse("Missing dependency should make allDependenciesStarted return false",
                invokeAllDependenciesStarted(processor, model));
    }

    @Test
    public void testDependencyIsDirectSubmodelTrueWhenMatchFound() throws Exception {
        // Prepare mic to report a dependency named "myComp"
        mic.setDependeeNames(Collections.singletonList("myComp"));

        Model parent = new Model();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("myComp");
        parent.addSubModel(child);

        // Use reflection to invoke the private method
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, parent);
        assertTrue("Should detect direct submodel matching dependency name", result);
    }

    @Test
    public void testDependencyIsDirectSubmodelFalseWhenNoMatch() throws Exception {
        mic.setDependeeNames(Collections.singletonList("other"));
        Model parent = new Model();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("myComp");
        parent.addSubModel(child);

        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, parent);
        assertFalse("Should return false when no submodel matches dependency name", result);
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflection based private calls
    // -------------------------------------------------------------------------
    private boolean invokeAllDependenciesStarted(DefaultProcessor proc, Model model) {
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("allDependenciesStarted", Model.class);
            m.setAccessible(true);
            return (boolean) m.invoke(proc, model);
        } catch (Exception e) {
            fail("Reflection failure: " + e);
            return false;
        }
    }
}
