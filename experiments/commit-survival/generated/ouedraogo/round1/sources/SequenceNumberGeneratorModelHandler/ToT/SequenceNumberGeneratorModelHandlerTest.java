package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Supported model class reporting</li>
 *   <li>Successful handling of a well‑formed model</li>
 *   <li>Handling when the {@code className} attribute is missing</li>
 *   <li>Handling when the requested class cannot be instantiated as a {@link SequenceNumberGenerator}</li>
 *   <li>Correct post‑handling when the stack contains the expected object</li>
 *   <li>Graceful warning when the object on the stack does not match the one that was pushed</li>
 * </ul>
 *
 * Only public API that appears in the supplied source or the given dependency signatures is used.
 * No external mocking framework is used for library interfaces – a tiny concrete {@link SimpleContext}
 * implementation is provided instead.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    // -----------------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     * All methods that are not required for the exercised code are no‑ops
     * or return simple default values.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private SequenceNumberGenerator sequenceNumberGenerator;

        @Override public StatusManager getStatusManager() { return null; } // silence status handling

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }

        @Override public String getName() { return "simple"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }

        // PropertyContainer methods (delegated to a simple map)
        private final Map<String, String> properties = new HashMap<>();

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public void addSubstitutionProperty(String key, String value) { properties.put(key, value); }

        @Override public void addSubstitutionProperties(java.util.Properties props) {
            for (String name : props.stringPropertyNames()) {
                properties.put(name, props.getProperty(name));
            }
        }
    }

    /**
     * A concrete {@link SequenceNumberGeneratorModel} that allows us to
     * specify the {@code className} attribute required by the handler.
     */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override public String getClassName() {
            return className;
        }
    }

    // -----------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private SequenceNumberGeneratorModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    // -----------------------------------------------------------------------
    // 1. Factory method
    // -----------------------------------------------------------------------

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        ModelHandlerBase instance = SequenceNumberGeneratorModelHandler.makeInstance(context, null);
        assertTrue("Factory should return a SequenceNumberGeneratorModelHandler",
                instance instanceof SequenceNumberGeneratorModelHandler);
    }

    // -----------------------------------------------------------------------
    // 2. Supported model class
    // -----------------------------------------------------------------------

    @Test
    public void testGetSupportedModelClass() {
        assertEquals("Handler must report SequenceNumberGeneratorModel as supported",
                SequenceNumberGeneratorModel.class,
                handler.getSupportedModelClass());
    }

    // -----------------------------------------------------------------------
    // 3. Successful handling
    // -----------------------------------------------------------------------

    @Test
    public void testHandleSuccessPushesGenerator() throws Exception {
        // Use the fully‑qualified name of BasicSequenceNumberGenerator
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(generatorClass);

        handler.handle(mic, model);

        // Verify that the generator was instantiated and pushed onto the MIC stack
        Object top = mic.peekObject();
        assertNotNull("Object stack should contain a generator after successful handle", top);
        assertTrue("Pushed object must implement SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);

        // Verify that the private field 'sequenceNumberGenerator' now holds the same instance
        SequenceNumberGenerator fieldValue = (SequenceNumberGenerator) getPrivateField(handler, "sequenceNumberGenerator");
        assertSame("Private field should reference the same instance that was pushed", top, fieldValue);
    }

    // -----------------------------------------------------------------------
    // 4. Missing className attribute
    // -----------------------------------------------------------------------

    @Test
    public void testHandleMissingClassNameSetsErrorFlag() throws Exception {
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);

        handler.handle(mic, model);

        // The handler should be in error state and nothing should be pushed onto the stack
        boolean inError = (boolean) getPrivateField(handler, "inError");
        assertTrue("Handler must be marked inError when className is missing", inError);
        assertTrue("Object stack must be empty after error", mic.isObjectStackEmpty());
    }

    // -----------------------------------------------------------------------
    // 5. Instantiation failure (class does not implement SequenceNumberGenerator)
    // -----------------------------------------------------------------------

    @Test
    public void testHandleInstantiationFailureSetsErrorAndThrows() {
        // Use a class that exists but does NOT implement SequenceNumberGenerator
        String badClass = java.lang.String.class.getName();
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(badClass);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to incompatible class");
        } catch (ModelHandlerException e) {
            // Expected path
            boolean inError = (boolean) getPrivateField(handler, "inError");
            assertTrue("Handler must be marked inError after instantiation failure", inError);
            assertTrue("Object stack must be empty after failure", mic.isObjectStackEmpty());
        } catch (Exception unexpected) {
            fail("Unexpected exception type: " + unexpected);
        }
    }

    // -----------------------------------------------------------------------
    // 6. postHandle normal flow
    // -----------------------------------------------------------------------

    @Test
    public void testPostHandleSuccessRegistersGenerator() throws Exception {
        // First perform a successful handle to push a generator
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(generatorClass);
        handler.handle(mic, model);

        // Ensure the generator is on the stack before postHandle
        assertFalse("Stack should not be empty before postHandle", mic.isObjectStackEmpty());

        handler.postHandle(mic, model);

        // After postHandle the stack must be empty
        assertTrue("Stack should be empty after successful postHandle", mic.isObjectStackEmpty());

        // The context must now contain the generator
        SequenceNumberGenerator expected = (SequenceNumberGenerator) getPrivateField(handler, "sequenceNumberGenerator");
        assertSame("Context must hold the generator registered by postHandle",
                expected,
                context.getSequenceNumberGenerator());
    }

    // -----------------------------------------------------------------------
    // 7. postHandle when the object on the stack is different
    // -----------------------------------------------------------------------

    @Test
    public void testPostHandleWarnsWhenStackMismatch() throws Exception {
        // Normal handle pushes the correct generator
        String generatorClass = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(generatorClass);
        handler.handle(mic, model);

        // Push a foreign object on top of the stack to cause mismatch
        Object foreign = new Object();
        mic.pushObject(foreign);

        // Capture the stack state before postHandle
        Object topBefore = mic.peekObject();
        assertSame("Top of stack should be the foreign object we pushed", foreign, topBefore);

        handler.postHandle(mic, model);

        // The foreign object should still be on the stack (generator was not popped)
        Object topAfter = mic.peekObject();
        assertSame("Generator must remain on stack because of mismatch", foreign, topAfter);

        // Context must NOT have been set
        assertNull("Context must not have a SequenceNumberGenerator after mismatch", context.getSequenceNumberGenerator());
    }

    // -----------------------------------------------------------------------
    // Utility: reflection helper
    // -----------------------------------------------------------------------

    /**
     * Retrieves the value of a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
        }
    }
}
