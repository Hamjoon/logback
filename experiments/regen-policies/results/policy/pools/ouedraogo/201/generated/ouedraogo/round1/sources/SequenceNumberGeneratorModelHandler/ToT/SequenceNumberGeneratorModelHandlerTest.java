package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Supported model class</li>
 *   <li>Handling of missing, invalid and valid class names</li>
 *   <li>postHandle behaviour in error and success paths</li>
 *   <li>Interaction with {@link ModelInterpretationContext} and {@link Context}</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are real concrete
 * implementations (or minimal test‑doubles) built inside this file.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Simple {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private volatile SequenceNumberGenerator sequenceNumberGenerator;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} that just records statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void add(Status status) { statuses.add(status); }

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
            @Override public long getDate() { return System.currentTimeMillis(); }
            @Override public String getOrigin() { return "SimpleStatus"; }
        }
    }

    /** Helper subclass that allows us to inject a class name for the model. */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        public String getClassName() {
            return className;
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private SequenceNumberGeneratorModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(SequenceNumberGeneratorModel.class,
                handler.getSupportedModelClass());
    }

    @Test
    public void testHandle_MissingClassName_TriggersWarningAndErrorState() throws Exception {
        // className = null => should be treated as missing
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);

        handler.handle(mic, model);

        // After handling, the handler must be in error state (inError = true)
        // We cannot access the private field directly, but the error state
        // prevents any object from being pushed onto the MIC stack.
        assertTrue("Object stack must stay empty after error", mic.isObjectStackEmpty());

        // Verify that the context's status manager received a WARN status.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Missing className"));
        assertTrue("A warning about missing className should be recorded", foundWarn);
    }

    @Test
    public void testHandle_EmptyClassName_TriggersWarningAndErrorState() throws Exception {
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel("   ");

        handler.handle(mic, model);
        assertTrue("Stack must be empty when className is empty", mic.isObjectStackEmpty());

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Missing className"));
        assertTrue("Warning about empty className should be recorded", foundWarn);
    }

    @Test
    public void testHandle_InvalidClassName_ThrowsExceptionAndSetsErrorState() {
        String bogusClass = "com.nonexistent.FooBarGenerator";
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(bogusClass);

        try {
            handler.handle(mic, model);
            fail("ModelHandlerException expected for non‑existent class");
        } catch (ModelHandlerException e) {
            // expected path
            Throwable cause = e.getCause();
            assertNotNull("Cause should be present", cause);
            assertTrue("Cause should be IncompatibleClassException or DynamicClassLoadingException",
                    cause instanceof IncompatibleClassException ||
                    cause instanceof DynamicClassLoadingException);
        }

        // after error, nothing should be on the stack
        assertTrue(mic.isObjectStackEmpty());

        // a WARN status is also recorded (the handler adds a WARN before the exception)
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not create a SequenceNumberGenerator"));
        assertTrue("Error status should be recorded", foundError);
    }

    @Test
    public void testHandle_ValidClassName_InstantiatesGeneratorAndPushesIt() throws Exception {
        // Use a short name and register an import in the MIC.
        String shortName = "BasicSeqGen";
        String fullName = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(shortName, fullName);

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);

        handler.handle(mic, model);

        // The object stack should now contain the instantiated generator.
        assertFalse("Object stack must not be empty after successful handle", mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertTrue("Top object must be a SequenceNumberGenerator", top instanceof SequenceNumberGenerator);
        assertTrue("Generated instance must be a BasicSequenceNumberGenerator",
                top instanceof BasicSequenceNumberGenerator);

        // No error status should have been recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean anyError = statuses.stream().anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No error status should be recorded for valid class", anyError);
    }

    @Test
    public void testPostHandle_ErrorState_NoActionPerformed() throws Exception {
        // Force the handler into an error state by providing a bad class name.
        TestSequenceNumberGeneratorModel badModel = new TestSequenceNumberGeneratorModel("non.existent.Class");
        try {
            handler.handle(mic, badModel);
        } catch (ModelHandlerException ignored) { }

        // At this point the handler is in error mode. Calling postHandle must be a no‑op.
        handler.postHandle(mic, badModel);

        // Context must still have a null SequenceNumberGenerator.
        assertNull("Context should not have a sequence number generator after error", context.getSequenceNumberGenerator());

        // The MIC stack must remain unchanged (still empty).
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandle_SuccessfulFlow_RegistersGenerator() throws Exception {
        // Prepare a valid model with import.
        String shortName = "BasicSeqGen";
        String fullName = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(shortName, fullName);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);

        // First, handle – should push generator onto the stack.
        handler.handle(mic, model);
        Object pushed = mic.peekObject();
        assertNotNull("Generator should be on the stack after handle", pushed);
        assertTrue(pushed instanceof SequenceNumberGenerator);

        // Now invoke postHandle – should pop the object and register it with the context.
        handler.postHandle(mic, model);

        // Stack must be empty now.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // Context must contain the same generator instance.
        SequenceNumberGenerator fromContext = context.getSequenceNumberGenerator();
        assertNotNull("Context must have the generator registered", fromContext);
        assertSame("Generator registered in context must be the one that was pushed", pushed, fromContext);
    }

    @Test
    public void testPostHandle_ObjectMismatch_LogsWarningButDoesNotFail() throws Exception {
        // Simulate a scenario where the object on the stack is *not* the one the handler pushed.
        // We'll push a different object manually.
        mic.pushObject(new Object());

        // Call postHandle – it should detect the mismatch, log a warning, and leave the stack untouched.
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel("does.not.matter");
        handler.postHandle(mic, model);

        // The stack should still contain the foreign object.
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof Object && !(mic.peekObject() instanceof SequenceNumberGenerator));

        // Verify a WARN status was added.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("The object at the of the stack is not the hook pushed earlier"));
        assertTrue("A warning about stack mismatch should be recorded", foundWarn);
    }
}
