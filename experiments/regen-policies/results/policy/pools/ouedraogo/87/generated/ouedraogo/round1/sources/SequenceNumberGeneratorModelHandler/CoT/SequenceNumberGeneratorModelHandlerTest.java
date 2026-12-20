package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests use only the public API supplied in the description.
 * No external mocking frameworks are used – concrete stub classes are defined
 * inside this test file.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Very small {@link Context} implementation – only the parts needed for the tests. */
    private static class SimpleContext implements Context {

        private SequenceNumberGenerator sequenceNumberGenerator;
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The remaining methods of PropertyContainer are defaulted or not needed for the tests.
    }

    /** Minimal {@link StatusManager} that just records the last warning message. */
    private static class SimpleStatusManager implements StatusManager {
        String lastWarnMessage = null;

        @Override public void add(Status status) { /* no‑op */ }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { lastWarnMessage = msg; }
        @Override public void addWarn(String msg, Throwable ex) { lastWarnMessage = msg; }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public boolean contains(Status status) { return false; }
        @Override public void add(Status status) { /* duplicate – ignore */ }
    }

    /** Concrete subclass of {@link SequenceNumberGeneratorModel} that lets us set the class name. */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override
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

    /** Helper to read the private field {@code sequenceNumberGenerator}. */
    private SequenceNumberGenerator getInternalGenerator() throws Exception {
        Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        f.setAccessible(true);
        return (SequenceNumberGenerator) f.get(handler);
    }

    /** Helper to read the private field {@code inError}. */
    private boolean isInError() throws Exception {
        Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(handler);
    }

    /* -------------------------------------------------------------
       1. HAPPY‑PATH TESTS
       ------------------------------------------------------------- */

    @Test
    public void testHandleCreatesAndPushesGenerator() throws Exception {
        // "myGen" will be resolved by the MIC import map to the real class name.
        String importKey = "myGen";
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(importKey, fqcn);

        Model model = new TestSequenceNumberGeneratorModel(importKey);

        handler.handle(mic, model);

        // internal generator must be non‑null and of the expected type
        SequenceNumberGenerator gen = getInternalGenerator();
        assertNotNull("Generator should have been instantiated", gen);
        assertTrue(gen instanceof BasicSequenceNumberGenerator);

        // The generator must be on top of the MIC stack
        Object top = mic.peekObject();
        assertSame("Generator must be pushed on the MIC stack", gen, top);
    }

    @Test
    public void testPostHandleRegistersGeneratorAndPopsStack() throws Exception {
        // First run the happy‑path handle to have a generator on the stack
        String importKey = "myGen";
        mic.addImport(importKey, BasicSequenceNumberGenerator.class.getName());
        Model model = new TestSequenceNumberGeneratorModel(importKey);
        handler.handle(mic, model);

        // Ensure stack is not empty before postHandle
        assertFalse("Object stack must contain the generator", mic.isObjectStackEmpty());

        handler.postHandle(mic, model);

        // After postHandle the stack must be empty
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // Context must have received the generator
        SequenceNumberGenerator registered = context.getSequenceNumberGenerator();
        assertNotNull("Context should have the generator registered", registered);
        assertSame("Registered generator must be the same instance created earlier",
                getInternalGenerator(), registered);
    }

    /* -------------------------------------------------------------
       2. EDGE CASE – MISSING className
       ------------------------------------------------------------- */

    @Test
    public void testHandleMissingClassNameSetsErrorFlagAndDoesNotPush() throws Exception {
        Model model = new TestSequenceNumberGeneratorModel(null); // null class name

        handler.handle(mic, model);

        assertTrue("inError flag must be true for missing class name", isInError());
        assertTrue("Object stack must stay empty when class name is missing", mic.isObjectStackEmpty());

        // postHandle must simply return without affecting the context
        handler.postHandle(mic, model);
        assertNull("Context must not have a generator after error path", context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleEmptyClassNameIsTreatedAsMissing() throws Exception {
        Model model = new TestSequenceNumberGeneratorModel("   "); // only blanks

        handler.handle(mic, model);

        assertTrue(isInError());
        assertTrue(mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
       3. EDGE CASE – INVALID className (class does not exist)
       ------------------------------------------------------------- */

    @Test
    public void testHandleInvalidClassNameThrowsException() throws Exception {
        String bogus = "com.nonexistent.FakeGenerator";
        mic.addImport("bogus", bogus);
        Model model = new TestSequenceNumberGeneratorModel("bogus");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because class cannot be loaded");
        } catch (ModelHandlerException e) {
            // expected – internal flag should be true
            assertTrue(isInError());
        }

        // Nothing should have been pushed on the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
       4. EDGE CASE – postHandle with wrong object on the stack
       ------------------------------------------------------------- */

    @Test
    public void testPostHandleWarnsWhenStackTopIsDifferentObject() throws Exception {
        // Normal handle to create a generator and push it
        String importKey = "myGen";
        mic.addImport(importKey, BasicSequenceNumberGenerator.class.getName());
        Model model = new TestSequenceNumberGeneratorModel(importKey);
        handler.handle(mic, model);

        // Replace the top of the stack with a different object
        mic.popObject();                     // remove the real generator
        mic.pushObject(new Object());        // push a dummy object

        // Capture the warning emitted by the handler
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        handler.postHandle(mic, model);

        assertNotNull("A warning should have been recorded", sm.lastWarnMessage);
        assertTrue(sm.lastWarnMessage.contains("hook pushed earlier"));
        // The dummy object must still be on the stack (i.e. not popped)
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof Object && !(mic.peekObject() instanceof SequenceNumberGenerator));

        // Context must not have been set
        assertNull("Context must not receive a generator when stack mismatch occurs", context.getSequenceNumberGenerator());
    }

    /* -------------------------------------------------------------
       5. STATIC FACTORY METHOD TEST
       ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsCorrectHandlerType() {
        ModelHandlerBase mhb = SequenceNumberGeneratorModelHandler.makeInstance(context, mic);
        assertTrue(mhb instanceof SequenceNumberGeneratorModelHandler);
        assertSame("The created handler must hold the same context that was passed", context, mhb.getContext());
    }

    /* -------------------------------------------------------------
       6. getSupportedModelClass returns the correct class
       ------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(SequenceNumberGeneratorModel.class,
                handler.getSupportedModelClass());
    }
}
