package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DefaultProcessorTest {

    /** --------------------------------------------------------------------- *
     *  Helper / stub implementations used throughout the test suite          *
     *  --------------------------------------------------------------------- */

    /** Minimal Context implementation – just enough for the processor. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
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

    /** Simple StatusManager that just stores the last error message for inspection. */
    private static class SimpleStatusManager implements StatusManager {
        private String lastError;

        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public int getCountByLevel(int i) { return 0; }
        @Override public boolean contains(Status status) { return false; }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) { lastError = s; }
        @Override public void addError(String s, Throwable throwable) { lastError = s; }
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, String s, int i) {}
        @Override public void add(Status status, String s, Throwable throwable) {}
        @Override public void add(Status status, String s, Throwable throwable, int i) {}
        @Override public void add(Status status, String s, String s1) {}
        @Override public void add(Status status, String s, String s1, int i) {}
        @Override public void add(Status status, String s, String s1, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, Throwable throwable, int i) {}
        @Override public void add(Status status, String s, String s1, String s2) {}
        @Override public void add(Status status, String s, String s1, String s2, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, Throwable throwable, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, Throwable throwable, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, Throwable throwable, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, int i) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable, int i) {}

        String getLastError() {
            return lastError;
        }
    }

    /** Simple concrete Model subclass exposing a constructor that sets the “unhandled” flag. */
    private static class SimpleModel extends Model {
        public SimpleModel() {
            // By default a Model is unhandled.
        }
    }

    /** Simple handler that records invocations of handle/postHandle. */
    private static class SimpleHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;

        public SimpleHandler(Context context) {
            super(context);
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled = true;
        }
    }

    /** Handler with two possible constructors – used to test instantiateHandler logic. */
    private static class DualConstructorHandler extends ModelHandlerBase {
        public DualConstructorHandler(Context context) {
            super(context);
        }

        public DualConstructorHandler(Context context, BeanDescriptionCache cache) {
            super(context);
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Test‑specific ModelInterpretationContext that allows us to inject dependencies. */
    private static class TestMic extends ModelInterpretationContext {
        private List<String> dependeeNames = new ArrayList<>();
        private final List<String> startedDependees = new ArrayList<>();

        public TestMic(Context ctx) {
            super(ctx);
        }

        void setDependeeNames(List<String> names) {
            this.dependeeNames = names;
        }

        @Override public List<String> getDependeeNamesForModel(Model model) {
            return dependeeNames;
        }

        @Override public boolean isNamedDependeeStarted(String name) {
            return startedDependees.contains(name);
        }

        void markDependeeStarted(String name) {
            if (!startedDependees.contains(name)) {
                startedDependees.add(name);
            }
        }
    }

    /** A subclass of DefaultProcessor that exposes the protected error‑logging method for assertions. */
    private static class TestableProcessor extends DefaultProcessor {
        private final SimpleStatusManager statusManager;

        public TestableProcessor(Context ctx, ModelInterpretationContext mic, SimpleStatusManager sm) {
            super(ctx, mic);
            this.statusManager = sm;
        }

        @Override public void addError(String msg) {
            super.addError(msg);
            statusManager.addError(msg);
        }

        @Override public void addError(String msg, Throwable t) {
            super.addError(msg, t);
            statusManager.addError(msg);
        }
    }

    private SimpleContext context;
    private SimpleStatusManager statusManager;
    private TestMic mic;
    private TestableProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
        mic = new TestMic(context);
        processor = new TestableProcessor(context, mic, statusManager);
    }

    /** --------------------------------------------------------------------- *
     *  1.  addHandler – basic functionality and phase filter registration       *
     *  --------------------------------------------------------------------- */

    @Test
    public void testAddHandlerRegistersInPhaseOneFilter() {
        // Arrange – a simple model class without @PhaseIndicator (defaults to FIRST)
        Class<? extends Model> modelClass = SimpleModel.class;
        ModelHandlerFactoryMethod factory = (c, ic) -> new SimpleHandler(c);

        // Act
        processor.addHandler(modelClass, factory);

        // Assert – phase‑one filter should allow this class, phase‑two should deny it
        assertEquals(FilterReply.NEUTRAL, processor.getPhaseOneFilter().decide(new SimpleModel()));
        assertEquals(FilterReply.DENY, processor.getPhaseTwoFilter().decide(new SimpleModel()));
    }

    /** --------------------------------------------------------------------- *
     *  2.  process – null model handling (error path)                         *
     *  --------------------------------------------------------------------- */

    @Test
    public void testProcessWithNullModelLogsError() {
        // Act
        processor.process(null);

        // Assert – the error message should have been recorded
        assertNotNull("Error should be logged for null model", statusManager.getLastError());
        assertTrue(statusManager.getLastError().contains("Expecting non null model"));
    }

    /** --------------------------------------------------------------------- *
     *  3.  process – normal handling of a model with a registered handler   *
     *  --------------------------------------------------------------------- */

    @Test
    public void testProcessInvokesHandlerAndMarksModelHandled() {
        // Arrange
        SimpleModel model = new SimpleModel();
        SimpleHandler handler = new SimpleHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;
        processor.addHandler(SimpleModel.class, factory);

        // Act
        processor.process(model);

        // Assert – the model should be marked handled and handler methods called
        assertTrue("Model should be marked as handled", model.isHandled());
        assertTrue("Handler.handle should have been called", handler.handleCalled);
        assertTrue("Handler.postHandle should have been called", handler.postHandleCalled);
    }

    /** --------------------------------------------------------------------- *
     *  4.  analyseDependencies – analyser supplied via addAnalyser           *
     *  --------------------------------------------------------------------- */

    @Test
    public void testAnalyseDependenciesCallsAnalyserHandleAndPostHandle() {
        // Arrange
        SimpleModel model = new SimpleModel();
        SimpleHandler analyser = new SimpleHandler(context);
        processor.addAnalyser(SimpleModel.class, () -> analyser);

        // Act – invoke the protected analyseDependencies via reflection
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("analyseDependencies", Model.class);
            m.setAccessible(true);
            m.invoke(processor, model);
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
        }

        // Assert – both handle and postHandle should have been called once
        assertTrue(analyser.handleCalled);
        assertTrue(analyser.postHandleCalled);
    }

    /** --------------------------------------------------------------------- *
     *  5.  instantiateHandler – constructor selection logic                    *
     *  --------------------------------------------------------------------- */

    @Test
    public void testInstantiateHandlerSelectsContextConstructor() {
        // Arrange – a handler class that only has the (Context) constructor
        Constructor<? extends ModelHandlerBase> ctor = null;
        try {
            ctor = DualConstructorHandler.class.getConstructor(Context.class);
        } catch (NoSuchMethodException ignored) {}

        // Act
        ModelHandlerBase instance = processor.instantiateHandler(DualConstructorHandler.class);

        // Assert
        assertNotNull("Handler should be instantiated via Context constructor", instance);
        assertTrue(instance instanceof DualConstructorHandler);
    }

    /** --------------------------------------------------------------------- *
     *  6.  secondPhaseTraverse – respects dependencies (not started)        *
     *  --------------------------------------------------------------------- */

    @Test
    public void testSecondPhaseTraverseSkipsHandlerWhenDependencyNotStarted() {
        // Arrange – model with a dependency name that is NOT started
        SimpleModel model = new SimpleModel();
        mic.setDependeeNames(Collections.singletonList("depA")); // model depends on "depA"
        // No call to mic.markDependeeStarted("depA") -> dependency remains not started

        SimpleHandler handler = new SimpleHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;
        processor.addHandler(SimpleModel.class, factory);

        // Act – invoke secondPhaseTraverse directly (via reflection)
        int handledCount;
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("secondPhaseTraverse", Model.class, ModelFilter.class);
            m.setAccessible(true);
            handledCount = (int) m.invoke(processor, model, processor.getPhaseTwoFilter());
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
            return;
        }

        // Assert – handler should NOT have been called because dependency not started
        assertEquals("No models should be handled", 0, handledCount);
        assertFalse(handler.handleCalled);
    }

    /** --------------------------------------------------------------------- *
     *  7.  secondPhaseTraverse – handles when all dependencies started      *
     *  --------------------------------------------------------------------- */

    @Test
    public void testSecondPhaseTraverseHandlesWhenDependencyStarted() {
        // Arrange – model depends on "depA" which we mark as started
        SimpleModel model = new SimpleModel();
        mic.setDependeeNames(Collections.singletonList("depA"));
        mic.markDependeeStarted("depA");

        SimpleHandler handler = new SimpleHandler(context);
        ModelHandlerFactoryMethod factory = (c, ic) -> handler;
        processor.addHandler(SimpleModel.class, factory);

        // Ensure the model is unhandled (default) and not skipped
        // Act
        int handledCount;
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("secondPhaseTraverse", Model.class, ModelFilter.class);
            m.setAccessible(true);
            handledCount = (int) m.invoke(processor, model, processor.getPhaseTwoFilter());
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
            return;
        }

        // Assert
        assertEquals("Model should be handled once", 1, handledCount);
        assertTrue(handler.handleCalled);
        assertTrue(handler.postHandleCalled);
    }

    /** --------------------------------------------------------------------- *
     *  8.  traversalLoop – stops when traverse returns 0                     *
     *  --------------------------------------------------------------------- */

    @Test
    public void testTraversalLoopStopsEarlyWhenZeroReturned() {
        // Arrange – a TraverseMethod that returns 1 the first call, then 0
        DefaultProcessor.TraverseMethod tm = new DefaultProcessor.TraverseMethod() {
            int calls = 0;
            @Override public int traverse(Model m, ModelFilter f) {
                return ++calls == 1 ? 1 : 0;
            }
        };

        // Use reflection to call the private traversalLoop
        try {
            java.lang.reflect.Method loopMethod = DefaultProcessor.class.getDeclaredMethod(
                    "traversalLoop", DefaultProcessor.TraverseMethod.class, Model.class, ModelFilter.class, String.class);
            loopMethod.setAccessible(true);
            loopMethod.invoke(processor, tm, new SimpleModel(), processor.getPhaseOneFilter(), "test");
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
        }

        // No explicit assertion – the test passes if no exception occurs and the loop terminates.
    }

    /** --------------------------------------------------------------------- *
     *  9.  createHandler – returns null when no factory registered          *
     *  --------------------------------------------------------------------- */

    @Test
    public void testCreateHandlerReturnsNullWhenNoFactory() throws Exception {
        // Arrange – a model class that has not been added via addHandler
        SimpleModel model = new SimpleModel();

        // Act – invoke private createHandler via reflection
        ModelHandlerBase result;
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
            m.setAccessible(true);
            result = (ModelHandlerBase) m.invoke(processor, model);
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
            return;
        }

        // Assert
        assertNull("createHandler should return null when no factory is present", result);
    }

    /** --------------------------------------------------------------------- *
     *  10.  allDependenciesStarted – true when no dependencies defined      *
     *  --------------------------------------------------------------------- */

    @Test
    public void testAllDependenciesStartedWhenNoneDefined() throws Exception {
        SimpleModel model = new SimpleModel(); // no dependencies set in mic
        // Act
        java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("allDependenciesStarted", Model.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(processor, model);
        // Assert
        assertTrue("Should return true when model has no dependencies", result);
    }
}
