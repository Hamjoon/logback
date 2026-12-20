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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests use simple stub implementations of {@link Context} and {@link StatusManager}
 * because the real Logback classes are not available in this isolated environment.
 *
 * All tests are written for JUnit 4.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /* -------------------------------------------------------------
     *  Stub implementations required for the tests
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link StatusManager} implementation that records the
     * messages added by {@link ContextAwareBase#addInfo(String)},
     * {@link ContextAwareBase#addWarn(String)} and {@link ContextAwareBase#addError(String)}.
     */
    static class StubStatusManager implements ch.qos.logback.core.status.StatusManager {
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void add(Status status) {
            // Not used directly in the tests
        }

        @Override
        public void add(Status status, int i) {
            // Not used directly in the tests
        }

        // Helper methods used by the test assertions
        void recordInfo(String msg) {
            infos.add(msg);
        }

        void recordWarn(String msg) {
            warns.add(msg);
        }

        void recordError(String msg) {
            errors.add(msg);
        }

        List<String> getInfos() {
            return infos;
        }

        List<String> getWarns() {
            return warns;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    /**
     * Very small {@link Context} implementation that only supports the
     * operations required by {@link SequenceNumberGeneratorModelHandler}.
     */
    static class StubContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Properties properties = new Properties();
        private final StubStatusManager statusManager = new StubStatusManager();
        private SequenceNumberGenerator sequenceNumberGenerator;

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.getProperty(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.setProperty(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> copy = new HashMap<>();
            for (String name : properties.stringPropertyNames()) {
                copy.put(name, properties.getProperty(name));
            }
            return copy;
        }

        @Override
        public String getName() {
            return "stub-context";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return sequenceNumberGenerator;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // The remaining methods are defaulted in the interface and are not needed for the tests.
    }

    /**
     * Test‑specific subclass of {@link SequenceNumberGeneratorModel}
     * that allows us to control the value returned by {@code getClassName()}.
     */
    static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /* -------------------------------------------------------------
     *  Public API extraction (for documentation purpose)
     * ------------------------------------------------------------- */

    /**
     * Public methods of {@link SequenceNumberGeneratorModelHandler}:
     *
     * <ul>
     *   <li>public SequenceNumberGeneratorModelHandler(Context context)</li>
     *   <li>public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)</li>
     *   <li>public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException</li>
     *   <li>public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException</li>
     * </ul>
     */

    /* -------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        // Arrange
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Use a short alias that will be resolved through the import map
        String alias = "myGen";
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(alias, fqcn);

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(alias);

        // Act
        handler.handle(mic, model);

        // Verify that the generator has been instantiated and pushed onto the stack
        Object top = mic.peekObject();
        assertNotNull("Generator should be on the object stack after handle()", top);
        assertTrue("Object on stack must be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        SequenceNumberGenerator generator = (SequenceNumberGenerator) top;

        // Post‑handle should pop the generator and register it with the context
        handler.postHandle(mic, model);

        // The object stack must be empty now
        assertTrue("Object stack must be empty after postHandle()", mic.isObjectStackEmpty());

        // The context must hold the same generator instance
        assertSame("Context should contain the same generator instance",
                generator, context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        // Arrange
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Empty class name should trigger the early‑error path
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel("");

        // Act
        handler.handle(mic, model);

        // No object should have been pushed
        assertTrue("Object stack must stay empty when className is missing", mic.isObjectStackEmpty());

        // postHandle must simply return without side effects
        handler.postHandle(mic, model);
        assertNull("Context must not have a generator after error path", context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleInvalidClassName() {
        // Arrange
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Provide an alias that resolves to a non‑existent class
        String alias = "badGen";
        mic.addImport(alias, "non.existent.FooBar");

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(alias);

        // Act & Assert
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because class cannot be instantiated");
        } catch (ModelHandlerException e) {
            // Expected path – the handler should have set its internal error flag.
            // Verify that nothing was pushed onto the stack.
            assertTrue("Object stack must be empty after exception", mic.isObjectStackEmpty());
        }

        // postHandle must be a no‑op when the handler is in error state
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle should not throw when inError flag is set");
        }
        assertNull("Context must not contain a generator after failed handle", context.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandleWhenStackObjectMismatched() throws Exception {
        // Arrange
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Properly initialise the handler so that inError stays false
        String alias = "myGen";
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(alias, fqcn);
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(alias);
        handler.handle(mic, model);

        // Replace the correctly pushed generator with a different object
        mic.popObject();                     // remove the real generator
        mic.pushObject("I am not a generator"); // push a dummy object

        // Act
        handler.postHandle(mic, model);

        // The dummy object should still be on the stack because the handler only logs a warning
        assertFalse("Object stack should not be empty after mismatched postHandle", mic.isObjectStackEmpty());
        assertEquals("The object left on the stack must be the dummy string",
                "I am not a generator", mic.peekObject());

        // The context must not have been populated with a generator
        assertNull("Context must not have a generator when stack object mismatched",
                context.getSequenceNumberGenerator());
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception handling tests (additional verification)
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceFactoryMethod() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ModelHandlerBase instance = SequenceNumberGeneratorModelHandler.makeInstance(context, mic);
        assertNotNull("Factory method should return a non‑null instance", instance);
        assertTrue("Factory method must return a SequenceNumberGeneratorModelHandler",
                instance instanceof SequenceNumberGeneratorModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        StubContext context = new StubContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        assertEquals("Supported model class must be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, handler.getSupportedModelClass());
    }
}
