package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface (constructor, {@code makeInstance}, {@code handle},
 *   {@code postHandle})</li>
 *   <li>Normal flow – a valid {@link BasicSequenceNumberGenerator} class name</li>
 *   <li>Edge cases – missing class name, unknown class name, stack mismatch</li>
 *   <li>Verification that error/warn flags are set correctly (via reflection)</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are simple
 * concrete stubs built inside the test class.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Minimal {@link Context} implementation required for the tests. */
    private static class SimpleContext implements Context {

        private SequenceNumberGenerator sequenceNumberGenerator;
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // Unused methods from PropertyContainer (inherited via Context)
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
        @Override public void setProperty(String key, String value) {}
    }

    /** Minimal {@link StatusManager} that records the last status message. */
    private static class SimpleStatusManager implements StatusManager {
        private String lastInfo;
        private String lastWarn;
        private String lastError;

        @Override public void add(Status status) {
            // Simplified – we just keep the message string based on the status level.
            String msg = status.getMessage();
            if (status.getLevel() == Status.INFO) {
                lastInfo = msg;
            } else if (status.getLevel() == Status.WARN) {
                lastWarn = msg;
            } else if (status.getLevel() == Status.ERROR) {
                lastError = msg;
            }
        }

        @Override public int getCount() { return 0; }
        @Override public int getCountForLevel(int level) { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int level) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { lastInfo = msg; }
        @Override public void addInfo(String msg, Throwable ex) { lastInfo = msg; }
        @Override public void addWarn(String msg) { lastWarn = msg; }
        @Override public void addWarn(String msg, Throwable ex) { lastWarn = msg; }
        @Override public void addError(String msg) { lastError = msg; }
        @Override public void addError(String msg, Throwable ex) { lastError = msg; }

        String getLastInfo()   { return lastInfo; }
        String getLastWarn()   { return lastWarn; }
        String getLastError()  { return lastError; }
    }

    /** Helper to create a {@link SequenceNumberGeneratorModel} with a given class name. */
    private static SequenceNumberGeneratorModel createModelWithClassName(String className) throws Exception {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // The actual field name inside ComponentModel is not part of the public API.
        // We set it via reflection – this is safe for unit‑test purposes.
        java.lang.reflect.Field f = model.getClass().getSuperclass()
                .getDeclaredField("className"); // ComponentModel defines it
        f.setAccessible(true);
        f.set(model, className);
        return model;
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
    }

    /** --------------------------------------------------------------------- *
     *  PUBLIC API TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(context, mic);
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler);
        assertSame(context, ((SequenceNumberGeneratorModelHandler) handler).getContext());
    }

    @Test
    public void testHandleWithValidClassNameInstantiatesGenerator() throws Exception {
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(generatorClass);

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        handler.handle(mic, model);

        // Verify that the generator was created and pushed onto the MIC stack
        Object top = mic.peekObject();
        assertNotNull("Generator should be on the MIC stack", top);
        assertTrue(top instanceof BasicSequenceNumberGenerator);
    }

    @Test
    public void testPostHandleRegistersGeneratorInContext() throws Exception {
        // First handle to push a valid generator
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(generatorClass);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        handler.handle(mic, model);

        // Now post‑handle – it should register the generator with the Context
        handler.postHandle(mic, model);

        SequenceNumberGenerator registered = context.getSequenceNumberGenerator();
        assertNotNull("Generator must be registered in the Context", registered);
        assertTrue(registered instanceof BasicSequenceNumberGenerator);
        assertTrue(mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  EDGE‑CASE & EXCEPTION TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleMissingClassNameSetsErrorFlag() throws Exception {
        SequenceNumberGeneratorModel model = createModelWithClassName(null);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        handler.handle(mic, model);

        // Access private field 'inError' via reflection
        java.lang.reflect.Field errField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        errField.setAccessible(true);
        boolean inError = (boolean) errField.get(handler);
        assertTrue("inError should be true when className is missing", inError);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleInvalidClassNameThrowsExceptionAndSetsErrorFlag() throws Exception {
        String bogusClass = "non.existent.FooBar";
        SequenceNumberGeneratorModel model = createModelWithClassName(bogusClass);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to unknown class name");
        } catch (ModelHandlerException e) {
            // expected
        }

        // Verify that the error flag was set
        java.lang.reflect.Field errField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        errField.setAccessible(true);
        boolean inError = (boolean) errField.get(handler);
        assertTrue("inError should be true after instantiation failure", inError);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenStackMismatchedLogsWarningAndLeavesStackIntact() throws Exception {
        // Normal handling first
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(generatorClass);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        handler.handle(mic, model);

        // Push a different object on top of the stack to simulate mismatch
        mic.pushObject("some other object");

        // Capture warning message via our SimpleStatusManager
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        handler.postHandle(mic, model);

        // The warning should have been recorded
        assertNotNull("A warning must have been logged for stack mismatch", sm.getLastWarn());
        assertTrue(sm.getLastWarn().contains("The object at the of the stack is not the hook pushed earlier"));

        // The original generator should still be on the stack (second element)
        Object top = mic.peekObject();
        assertEquals("Top of stack should be the mismatched object", "some other object", top);
        // Pop the mismatched object and verify the generator is next
        mic.popObject();
        assertTrue(mic.peekObject() instanceof BasicSequenceNumberGenerator);
    }

    /** --------------------------------------------------------------------- *
     *  HELPERS / REFLECTION UTILITIES
     *  --------------------------------------------------------------------- */

    // No additional helpers needed – reflection is performed inline where required.
}
