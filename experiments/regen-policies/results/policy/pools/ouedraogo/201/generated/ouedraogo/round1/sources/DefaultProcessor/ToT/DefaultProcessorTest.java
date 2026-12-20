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
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultProcessor}.
 *
 * <p>This test class creates concrete, minimal implementations of the
 * Logback interfaces ( {@link Context}, {@link StatusManager}, etc.) so
 * that no external mocking framework is required – the tests use only
 * the public API that is present in the supplied source code.</p>
 *
 * <p>Each test method focuses on a single public or protected method of
 * {@code DefaultProcessor}, exercising the normal flow, edge conditions,
 * and error handling.</p>
 */
public class DefaultProcessorTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations                                         */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation used by the tests. */
    static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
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
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} that just records added {@link Status}. */
    static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(this, msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(this, msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(this, msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex, Status.ERROR)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void addInfo(String msg, int i) { addInfo(msg); }
        @Override public void addWarn(String msg, int i) { addWarn(msg); }
        @Override public void addError(String msg, int i) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i) { addError(msg, ex); }
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager}. */
    static class SimpleStatus implements Status {
        private final StatusManager manager;
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(StatusManager manager, String msg, Throwable t, int lvl) {
            this.manager = manager;
            this.message = msg;
            this.throwable = t;
            this.level = lvl;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public StatusManager getStatusManager() { return manager; }
    }

    /** Simple {@link ModelHandlerBase} that records whether its callbacks were invoked. */
    static class SimpleHandler extends ModelHandlerBase {
        boolean handleCalled = false;
        boolean postHandleCalled = false;

        SimpleHandler(Context context) { super(context); }

        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }

        @Override protected boolean isSupportedModelType(Model model) { return true; }

        @Override public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled = true;
        }

        @Override public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled = true;
        }

        @Override public String toString() { return "SimpleHandler"; }
    }

    /** Factory method that always returns a {@link SimpleHandler}. */
    static class SimpleHandlerFactory implements ModelHandlerFactoryMethod {
        @Override public ModelHandlerBase make(Context context, ModelInterpretationContext ic) {
            return new SimpleHandler(context);
        }
    }

    /** A {@link ModelHandlerBase} with a constructor that takes only {@link Context}. */
    public static class HandlerWithContext extends ModelHandlerBase {
        HandlerWithContext(Context context) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** A {@link ModelHandlerBase} with a constructor that takes {@link Context}
     *  and {@link BeanDescriptionCache}. */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {
        HandlerWithContextAndBDC(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Subclass of {@link DefaultProcessor} that captures messages sent to
     *  {@code addError}/{@code addInfo}/{@code addWarn}. */
    static class RecordingProcessor extends DefaultProcessor {
        final List<String> errors = new ArrayList<>();
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();

        RecordingProcessor(Context ctx, ModelInterpretationContext mic) {
            super(ctx, mic);
        }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private RecordingProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        processor = new RecordingProcessor(context, mic);
    }

    /* --------------------------------------------------------------------- */
    /* Test addHandler – phase determination                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddHandlerAddsToCorrectPhase() {
        // Model class without @PhaseIndicator -> defaults to FIRST
        processor.addHandler(Model.class, new SimpleHandlerFactory());
        assertTrue(processor.getPhaseOneFilter().decide(new Model()) != FilterReply.DENY);
        assertTrue(processor.getPhaseTwoFilter().decide(new Model()) == FilterReply.DENY);
    }

    /* --------------------------------------------------------------------- */
    /* Test process – null model handling                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testProcessWithNullModelAddsErrorAndReturns() {
        processor.process(null);
        assertEquals(1, processor.errors.size());
        assertTrue(processor.errors.get(0).contains("Expecting non null model"));
        // No info about "End of configuration." should be present because processing stopped early
        assertFalse(processor.infos.stream().anyMatch(s -> s.contains("End of configuration")));
    }

    /* --------------------------------------------------------------------- */
    /* Test mainTraverse – successful handling of an unhandled model        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMainTraverseHandlesUnhandledModel() {
        // Register a handler for Model
        SimpleHandlerFactory factory = new SimpleHandlerFactory();
        processor.addHandler(Model.class, factory);

        Model root = new Model();
        root.setTag("root");
        // By default a new Model is unhandled and not skipped

        int handled = processor.mainTraverse(root, processor.getPhaseOneFilter());

        assertEquals(1, handled);
        assertTrue(root.isHandled());

        // The factory creates a SimpleHandler – retrieve it via reflection to verify callbacks
        SimpleHandler handler = (SimpleHandler) processor.modelClassToHandlerMap
                .get(Model.class).make(context, mic);
        assertTrue(handler.handleCalled); // handle was invoked
        assertTrue(handler.postHandleCalled); // postHandle was invoked
    }

    /* --------------------------------------------------------------------- */
    /* Test secondPhaseTraverse – handling when dependencies are satisfied */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSecondPhaseTraverseHandlesWhenAllDependenciesStarted() {
        // No dependencies => allDependenciesStarted returns true
        processor.addHandler(Model.class, new SimpleHandlerFactory());

        Model root = new Model();
        root.setTag("secondPhaseRoot");

        int handled = processor.secondPhaseTraverse(root, processor.getPhaseTwoFilter());

        assertEquals(1, handled);
        assertTrue(root.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /* Test allDependenciesStarted – true when no dependencies are defined */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAllDependenciesStartedWhenNoDeps() {
        Model model = new Model();
        // mic has no dependency definitions for this model
        assertTrue(invokeAllDependenciesStarted(processor, model));
    }

    /* --------------------------------------------------------------------- */
    /* Test dependencyIsADirectSubmodel – true when a direct sub‑model matches */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDependencyIsADirectSubmodelDetectsMatch() {
        // Create a NamedComponentModel submodel with name "myDep"
        NamedComponentModel sub = new NamedComponentModel();
        sub.setName("myDep");
        Model parent = new Model();
        parent.addSubModel(sub);

        // Declare a dependency on "myDep" for the parent model
        mic.addDependencyDefinition(new DependencyDefinition("myDep"));
        // Now the private method should return true
        assertTrue(invokeDependencyIsADirectSubmodel(processor, parent));
    }

    /* --------------------------------------------------------------------- */
    /* Test instantiateHandler – picks correct constructor */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInstantiateHandlerSelectsContextConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull(handler);
        assertTrue(handler instanceof HandlerWithContext);
    }

    @Test
    public void testInstantiateHandlerSelectsContextAndBDCConstructor() {
        ModelHandlerBase handler = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull(handler);
        assertTrue(handler instanceof HandlerWithContextAndBDC);
    }

    @Test
    public void testInstantiateHandlerFailsWhenNoSuitableConstructor() {
        class NoCtorHandler extends ModelHandlerBase {
            NoCtorHandler() { super(null); }
            @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
            @Override protected boolean isSupportedModelType(Model model) { return true; }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        ModelHandlerBase handler = processor.instantiateHandler(NoCtorHandler.class);
        assertNull(handler);
        // an error should have been recorded
        assertEquals(1, processor.errors.size());
        assertTrue(processor.errors.get(0).contains("Failed to find suitable constructor"));
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods to invoke protected/private members via reflection   */
    /* --------------------------------------------------------------------- */

    private boolean invokeAllDependenciesStarted(DefaultProcessor proc, Model model) {
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("allDependenciesStarted", Model.class);
            m.setAccessible(true);
            return (boolean) m.invoke(proc, model);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean invokeDependencyIsADirectSubmodel(DefaultProcessor proc, Model model) {
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
            m.setAccessible(true);
            return (boolean) m.invoke(proc, model);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
