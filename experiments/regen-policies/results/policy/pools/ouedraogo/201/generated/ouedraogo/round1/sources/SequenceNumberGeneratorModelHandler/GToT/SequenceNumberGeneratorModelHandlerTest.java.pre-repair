package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The suite follows the steps described in the task:
 *   1. List public methods.
 *   2. Provide basic functional tests.
 *   3. Identify edge‑cases / exception scenarios.
 *   4. Add tests for those edge cases.
 *   5. Merge everything into a single test class.
 *
 * Only classes, constructors and methods that appear in the supplied source
 * or in the allowed API list are used.  No external mocking framework is used.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper classes – minimal concrete implementations required
     *  for the test.  They implement the interfaces that are part of
     *  the public API but not instantiated directly in the production
     *  code.
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation – sufficient for the
     *  tests. All optional operations are no‑ops. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final List<ConfigurationEventListener> listeners = new ArrayList<>();
        private final List<ScheduledFuture<?>> scheduledFutures = new ArrayList<>();
        private SequenceNumberGenerator seqGen;
        private String name = "simple-context";
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();
        private final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutorService; }
        @Override public ExecutorService getExecutorService() { return executorService; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { scheduledFutures.add(scheduledFuture); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.seqGen = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { listeners.add(listener); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { listeners.remove(listener); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        /* The PropertyContainer interface (super‑type of Context) does not have
         * any methods that are required for these tests, therefore no extra
         * implementation is needed. */
    }

    /** Very small {@link StatusManager} that stores statuses in a list
     *  so that tests can inspect them. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        // The remaining methods are not needed for the tests – provide defaults.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void addStatus(Status status) { add(status); }
        @Override public void addInfo(String msg, Object... args) { addInfo(String.format(msg, args)); }
        @Override public void addWarn(String msg, Object... args) { addWarn(String.format(msg, args)); }
        @Override public void addError(String msg, Object... args) { addError(String.format(msg, args)); }
        @Override public void addInfo(String msg, Throwable ex, Object... args) { addInfo(String.format(msg, args), ex); }
        @Override public void addWarn(String msg, Throwable ex, Object... args) { addWarn(String.format(msg, args), ex); }
        @Override public void addError(String msg, Throwable ex, Object... args) { addError(String.format(msg, args), ex); }
    }

    /** Minimal {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, Throwable throwable, int level) {
            this.message = message;
            this.throwable = throwable;
            this.level = level;
        }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return level; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return "test"; }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public void add(Status status) { /* no‑op */ }
    }

    /** Test‑specific subclass that records calls to {@code addWarn} so that
     *  we can verify warning messages without needing a full StatusManager. */
    private static class TestableHandler extends SequenceNumberGeneratorModelHandler {
        final List<String> warnings = new ArrayList<>();

        TestableHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    /** A tiny concrete subclass of {@link SequenceNumberGeneratorModel}
     *  exposing a mutable {@code className} property. */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }

        public void setClassName(String className) {
            this.className = className;
        }
    }

    /* -------------------------------------------------------------
     *  1. Public methods of SequenceNumberGeneratorModelHandler
     * -------------------------------------------------------------
     *
     *  public SequenceNumberGeneratorModelHandler(Context context)
     *  public static ModelHandlerBase makeInstance(Context context,
     *                                              ModelInterpretationContext ic)
     *  public void handle(ModelInterpretationContext mic, Model model)
     *           throws ModelHandlerException
     *  public void postHandle(ModelInterpretationContext mic, Model model)
     *           throws ModelHandlerException
     *
     * (The protected method getSupportedModelClass() is not exercised
     *  directly in the tests.)
     */

    /* -------------------------------------------------------------
     *  2. Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void constructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        assertSame("Handler should retain the Context passed to the constructor",
                ctx, handler.getContext());
    }

    @Test
    public void makeInstance_returnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = SequenceNumberGeneratorModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory method must return a SequenceNumberGeneratorModelHandler",
                mh instanceof SequenceNumberGeneratorModelHandler);
        assertSame("Returned handler must keep the supplied Context",
                ctx, mh.getContext());
    }

    @Test
    public void handle_createsAndPushesGenerator_whenClassNameIsValid() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // use the fully qualified name of a concrete generator present in the API
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn); // make getImport return the same string

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(fqcn);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);

        handler.handle(mic, model);

        // the generator must be on the top of the MIC stack
        Object top = mic.peekObject();
        assertNotNull("Stack top must not be null after successful handle()", top);
        assertTrue("Stack top must be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        // the generator stored inside the handler must be the same instance
        assertSame("Handler's internal generator must be the same as the one pushed on the stack",
                top, getInternalGenerator(handler));
    }

    @Test
    public void postHandle_registersGeneratorWithContext_whenNoErrorAndStackIntact() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn);

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(fqcn);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        handler.handle(mic, model);               // puts generator on stack

        handler.postHandle(mic, model);          // should pop and register

        assertTrue("Object stack must be empty after successful postHandle",
                mic.isObjectStackEmpty());
        assertSame("Context must hold the generator after postHandle",
                getInternalGenerator(handler), ctx.getSequenceNumberGenerator());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case & exception scenarios
     * ------------------------------------------------------------- */

    @Test
    public void handle_setsErrorFlag_andReturns_whenClassNameIsMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null); // missing className
        TestableHandler handler = new TestableHandler(ctx);

        handler.handle(mic, model);

        // internal flag should be true – we reach it via reflection
        assertTrue("Handler must be in error state when className is missing",
                (boolean) getPrivateField(handler, "inError"));
        // nothing should have been pushed onto the stack
        assertTrue("Object stack must stay empty when handling fails early",
                mic.isObjectStackEmpty());
        // a warning should have been recorded
        assertFalse("A warning message must have been added", handler.warnings.isEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void handle_throwsModelHandlerException_whenInstantiationFails() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String bogus = "non.existent.ClassName";
        mic.addImport(bogus, bogus);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(bogus);
        TestableHandler handler = new TestableHandler(ctx);

        try {
            handler.handle(mic, model);
        } finally {
            // after exception the error flag must be true
            assertTrue("Handler must be in error state after instantiation failure",
                    (boolean) getPrivateField(handler, "inError"));
        }
    }

    @Test
    public void postHandle_ignoresWhenInErrorFlagIsSet() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);
        TestableHandler handler = new TestableHandler(ctx);

        // cause error flag to be true
        handler.handle(mic, model);
        assertTrue((boolean) getPrivateField(handler, "inError"));

        // now call postHandle – it must return without touching the stack or context
        handler.postHandle(mic, model);
        assertTrue("Object stack must stay empty when postHandle is short‑circuited",
                mic.isObjectStackEmpty());
        assertNull("Context must not have a generator when postHandle is short‑circuited",
                ctx.getSequenceNumberGenerator());
    }

    @Test
    public void postHandle_warnsWhenStackTopIsNotThePushedGenerator() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(fqcn);
        TestableHandler handler = new TestableHandler(ctx);

        // normal handle – pushes the correct generator
        handler.handle(mic, model);
        // replace the top object with something else
        mic.popObject(); // remove the generator
        mic.pushObject("someOtherObject");

        // now postHandle – should emit a warning and leave the stack unchanged
        handler.postHandle(mic, model);
        assertFalse("A warning must have been recorded when stack top mismatches",
                handler.warnings.isEmpty());
        assertEquals("Stack top must remain the mismatched object after warning",
                "someOtherObject", mic.peekObject());
        // generator must NOT be registered in the context
        assertNull("Context must not receive a generator when mismatch occurs",
                ctx.getSequenceNumberGenerator());
    }

    /* -------------------------------------------------------------
     *  Helper reflection utilities – keep test code independent of
     *  internal visibility.
     * ------------------------------------------------------------- */

    /** Access private field {@code inError} for verification. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Retrieve the private {@code sequenceNumberGenerator} field from the handler. */
    private static SequenceNumberGenerator getInternalGenerator(SequenceNumberGeneratorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        f.setAccessible(true);
        return (SequenceNumberGenerator) f.get(handler);
    }
}
