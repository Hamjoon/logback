package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal handling – a valid class name is resolved and the generator is registered.</li>
 *   <li>Missing class name – the handler goes into error state without throwing.</li>
 *   <li>Instantiation failure – an invalid class name causes a {@link ModelHandlerException}.</li>
 *   <li>postHandle normal flow – the generator is popped from the stack and stored in the context.</li>
 *   <li>postHandle when the top‑of‑stack object is different – a warning is emitted.</li>
 * </ul>
 *
 * No external mocking frameworks are used; tiny concrete test implementations of the
 * {@link Context}, {@link StatusManager} and a custom {@link SequenceNumberGeneratorModel}
 * are provided inside the test class.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Minimal {@link Context} implementation used by the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
        private SequenceNumberGenerator seqGen;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.seqGen = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} that records statuses for later inspection. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(Status status) { statuses.add(status); }
        @Override public void addWarn(Status status) { statuses.add(status); }
        @Override public void addError(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }
    }

    /** Simple immutable {@link Status} implementation used by {@link TestStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
    }

    /** Test‑specific subclass of {@link SequenceNumberGeneratorModel} exposing the class name. */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override public String getClassName() {
            return className;
        }
    }

    private TestContext testContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
    }

    /** Helper to retrieve the private {@code inError} flag via reflection. */
    private boolean getInErrorFlag(SequenceNumberGeneratorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(testContext, null);
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler);
    }

    @Test
    public void testHandleWithValidClassName() throws Exception {
        // Arrange – use a short name and map it to the real generator class
        String shortName = "basicGen";
        mic.addImport(shortName, BasicSequenceNumberGenerator.class.getName());

        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);

        // Act
        handler.handle(mic, model);

        // Assert – the generator should be on the MIC stack and no error flag set
        assertFalse(getInErrorFlag(handler));
        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof SequenceNumberGenerator);
    }

    @Test
    public void testHandleMissingClassNameSetsErrorFlag() throws Exception {
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);

        handler.handle(mic, model);

        assertTrue(getInErrorFlag(handler));
        // stack must remain unchanged
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleEmptyClassNameSetsErrorFlag() throws Exception {
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel("   ");
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);

        handler.handle(mic, model);

        assertTrue(getInErrorFlag(handler));
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleInstantiationFailureThrowsExceptionAndSetsErrorFlag() {
        // Use a class that exists but does NOT implement SequenceNumberGenerator
        String shortName = "stringClass";
        mic.addImport(shortName, java.lang.String.class.getName());

        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException");
        } catch (ModelHandlerException e) {
            // Expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // after failure the handler must be in error state
        try {
            assertTrue(getInErrorFlag(handler));
        } catch (Exception refl) {
            fail("Reflection error: " + refl);
        }
        // stack should be empty because push never happened
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleNormalFlowRegistersGeneratorInContext() throws Exception {
        // First call handle() with a valid generator
        String shortName = "basicGen";
        mic.addImport(shortName, BasicSequenceNumberGenerator.class.getName());
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);
        handler.handle(mic, model);

        // Now invoke postHandle()
        handler.postHandle(mic, model);

        // The generator should have been popped from the stack
        assertTrue(mic.isObjectStackEmpty());

        // And registered in the context
        SequenceNumberGenerator registered = testContext.getSequenceNumberGenerator();
        assertNotNull(registered);
        assertTrue(registered instanceof BasicSequenceNumberGenerator);
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        // Simulate an error state
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);
        handler.handle(mic, model); // this will set inError

        // Push a dummy object to ensure postHandle would have something to pop if it ran
        mic.pushObject(new Object());

        // Run postHandle – it should return early
        handler.postHandle(mic, model);

        // Stack must still contain the dummy object (i.e. nothing was popped)
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(Object.class, mic.peekObject().getClass());
        // Context must still have no generator registered
        assertNull(testContext.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandleWarnsWhenTopOfStackIsDifferent() throws Exception {
        // Normal handle to push a valid generator
        String shortName = "basicGen";
        mic.addImport(shortName, BasicSequenceNumberGenerator.class.getName());
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(testContext);
        handler.handle(mic, model);

        // Replace the top of the stack with a different object
        mic.popObject(); // remove the real generator
        mic.pushObject(new Object()); // push a foreign object

        // Capture the number of warnings before invoking postHandle
        int warningsBefore = countWarnings(testContext.getStatusManager());

        handler.postHandle(mic, model);

        int warningsAfter = countWarnings(testContext.getStatusManager());
        assertEquals(warningsBefore + 1, warningsAfter);
    }

    /** Utility to count WARN level messages stored in a {@link StatusManager}. */
    private int countWarnings(StatusManager sm) {
        int cnt = 0;
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getLevel() == Status.WARN) {
                cnt++;
            }
        }
        return cnt;
    }
}
