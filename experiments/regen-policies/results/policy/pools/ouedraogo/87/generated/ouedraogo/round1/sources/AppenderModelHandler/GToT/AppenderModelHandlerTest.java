package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 tests for {@link AppenderModelHandler}.
 *
 * The tests cover:
 *   1. Normal successful handling – an appender is instantiated,
 *      pushed onto the MIC stack, started and stored in the appender bag.
 *   2. Skipping when the appender is not referenced (no dependers).
 *   3. Error handling when the class cannot be instantiated as an Appender.
 *   4. Edge‑case verification of internal flags (inError, skipped).
 *
 * Real concrete implementations are used for {@link Context},
 * {@link Appender}, and a tiny subclass of {@link ModelInterpretationContext}
 * – no mocking frameworks are employed, as required.
 */
public class AppenderModelHandlerTest {

    /* -------------------------------------------------------------
     * Helper concrete classes used by the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} – only stores statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();
        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
    }

    /** Very small {@link Status} implementation. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable t) { this.message = message; this.throwable = t; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
    }

    /** Simple {@link Appender} that also implements {@link LifeCycle}. */
    private static class SimpleAppender<E> extends ContextAwareBase implements Appender<E> {
        private String name;
        private boolean started = false;
        private Context context;

        @Override public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }
        @Override public void doAppend(E event) throws LogbackException { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
    }

    /**
     * A tiny subclass of {@link ModelInterpretationContext} that allows us
     * to control the behaviour of {@code hasDependers} and {@code getImport}.
     */
    private static class TestMic extends ModelInterpretationContext {
        private final Set<String> knownDependers = new HashSet<>();
        private final Map<String, String> imports = new HashMap<>();

        TestMic(Context context) {
            super(context);
        }

        /** Declare that a given appender name has a depender. */
        void addDepender(String name) {
            knownDependers.add(name);
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return knownDependers.contains(dependeeName);
        }

        @Override
        public String getImport(String stem) {
            return imports.getOrDefault(stem, stem);
        }

        @Override
        public void addImport(String stem, String fqcn) {
            imports.put(stem, fqcn);
        }

        @Override
        public String subst(String ref) {
            // No variable substitution needed for the tests.
            return ref;
        }
    }

    /** Minimal concrete {@link AppenderModel} exposing setters for the test. */
    private static class TestAppenderModel extends AppenderModel {
        private String name;
        private String className;
        private boolean skipped = false;

        @Override public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }

        @Override public void markAsSkipped() { this.skipped = true; }
        public boolean isSkippedFlag() { return this.skipped; }
    }

    /* -------------------------------------------------------------
     * 1.  Public method list (for documentation purpose only)
     * ------------------------------------------------------------- */
    // Constructor: AppenderModelHandler(Context)
    // static ModelHandlerBase makeInstance(Context, ModelInterpretationContext)
    // void handle(ModelInterpretationContext, Model) throws ModelHandlerException
    // void postHandle(ModelInterpretationContext, Model) throws ModelHandlerException

    /* -------------------------------------------------------------
     * 2.  Basic functional test – successful handling
     * ------------------------------------------------------------- */
    @Test
    public void testHandleCreatesAppenderAndPushesOnStack() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();                                   // creates internal APPENDER_BAG map
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());

        // declare that the appender will be referenced
        String appenderName = "myAppender";
        mic.addDepender(appenderName);

        // import mapping: logical class name -> real class name
        String logicalClassName = "myAppenderClass";
        mic.addImport(logicalClassName, SimpleAppender.class.getName());

        // build the model
        TestAppenderModel model = new TestAppenderModel();
        model.setName(appenderName);
        model.setClassName(logicalClassName);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert – the appender instance should be on top of the MIC stack
        Object top = mic.peekObject();
        assertTrue("Appender should be pushed onto the object stack", top instanceof SimpleAppender);
        SimpleAppender<?> app = (SimpleAppender<?>) top;
        assertEquals("Appender name must be set by the handler", appenderName, app.getName());
        assertSame("Appender must have the same context as the handler", ctx, app.getContext());
    }

    /* -------------------------------------------------------------
     * 3.  postHandle – start lifecycle and store in APPENDER_BAG
     * ------------------------------------------------------------- */
    @Test
    public void testPostHandleAddsAppenderToBagAndStartsIt() throws Exception {
        // Arrange – reuse the successful handle setup
        SimpleContext ctx = new SimpleContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());

        String appenderName = "myAppender2";
        mic.addDepender(appenderName);
        String logicalClassName = "myAppenderClass2";
        mic.addImport(logicalClassName, SimpleAppender.class.getName());

        TestAppenderModel model = new TestAppenderModel();
        model.setName(appenderName);
        model.setClassName(logicalClassName);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);               // push the appender onto the stack

        // Act
        handler.postHandle(mic, model);

        // Assert – appender should be started
        SimpleAppender<?> app = (SimpleAppender<?>) mic.peekObject(); // after postHandle the stack is empty
        assertTrue("Appender should have been started by postHandle", app.isStarted());

        // Assert – appender should be stored in the APPENDER_BAG map
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        assertNotNull("APPENDER_BAG must exist", bag);
        assertTrue("APPENDER_BAG must contain the appender by its name", bag.containsKey(appenderName));
        assertSame("Stored appender must be the same instance", app, bag.get(appenderName));

        // Assert – the object stack must be empty (appender popped)
        assertTrue("Object stack must be empty after successful postHandle", mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     * 4.  Skipping when the appender is not referenced
     * ------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenNoDependers() throws Exception {
        // Arrange – MIC reports no dependers for the given name
        SimpleContext ctx = new SimpleContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());

        String appenderName = "unusedAppender";
        // No call to mic.addDepender(appenderName) → hasDependers will be false

        String logicalClassName = "unusedClass";
        mic.addImport(logicalClassName, SimpleAppender.class.getName());

        TestAppenderModel model = new TestAppenderModel();
        model.setName(appenderName);
        model.setClassName(logicalClassName);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert – the model must be marked as skipped
        assertTrue("AppenderModel should be marked as skipped", model.isSkippedFlag());

        // Assert – nothing should have been pushed onto the stack
        assertTrue("Object stack must stay empty when skipped", mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        handler.postHandle(mic, model);
        // still empty and no exception
        assertTrue("Object stack must still be empty after postHandle on skipped model", mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     * 5.  Error handling – class cannot be instantiated as Appender
     * ------------------------------------------------------------- */
    @Test
    public void testHandleErrorWhenInstantiationFails() throws Exception {
        // Arrange – provide a class name that does not implement Appender
        SimpleContext ctx = new SimpleContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());

        String appenderName = "badAppender";
        mic.addDepender(appenderName);

        // Use java.lang.String – it does not extend ch.qos.logback.core.Appender
        String bogusClassName = "java.lang.String";
        mic.addImport(bogusClassName, bogusClassName); // import maps to itself

        TestAppenderModel model = new TestAppenderModel();
        model.setName(appenderName);
        model.setClassName(bogusClassName);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act & Assert – a ModelHandlerException must be thrown
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to instantiation failure");
        } catch (ModelHandlerException e) {
            // Expected path
            // Verify that the handler has recorded the error state
            java.lang.reflect.Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            boolean inError = (boolean) inErrorField.get(handler);
            assertTrue("Handler should set inError flag when instantiation fails", inError);
        }

        // postHandle must do nothing when inError is true
        handler.postHandle(mic, model);
        assertTrue("Object stack must stay empty after error scenario", mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     * 6.  makeInstance static factory method sanity check
     * ------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsAppenderModelHandler() {
        SimpleContext ctx = new SimpleContext();
        TestMic mic = new TestMic(ctx);
        ModelHandlerBase mh = AppenderModelHandler.makeInstance(ctx, mic);
        assertTrue("makeInstance should return an AppenderModelHandler", mh instanceof AppenderModelHandler);
    }
}
