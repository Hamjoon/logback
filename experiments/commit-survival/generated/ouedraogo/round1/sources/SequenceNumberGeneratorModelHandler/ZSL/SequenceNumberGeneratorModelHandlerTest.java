package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests use only the public APIs that are part of the supplied source
 * snippets.  No external mocking frameworks are used for the Logback
 * classes – a very small in‑memory {@link Context} implementation is
 * provided instead.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that records the
     * {@link SequenceNumberGenerator} set by the handler.
     */
    private static class SimpleContext implements Context {

        private SequenceNumberGenerator sequenceNumberGenerator;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return this; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The remaining PropertyContainer methods are not needed for these tests.
        @Override public String subst(String ref) { return ref; }

        @Override public void addSubstitutionProperty(String key, String value) { }

        @Override public void addSubstitutionProperties(Properties props) { }

        @Override public void createAppenderBags() { }

        @Override public Model getTopModel() { return null; }

        @Override public void setTopModel(Model topModel) { }

        @Override public void pushModel(Model m) { }

        @Override public Model peekModel() { return null; }

        @Override public boolean isModelStackEmpty() { return true; }

        @Override public Model popModel() { return null; }

        @Override public Stack<Object> getObjectStack() { return new Stack<>(); }

        @Override public boolean isObjectStackEmpty() { return true; }

        @Override public Object peekObject() { return null; }

        @Override public void pushObject(Object o) { }

        @Override public Object popObject() { return null; }

        @Override public Object getObject(int i) { return null; }

        @Override public Object getConfiguratorHint() { return null; }

        @Override public void setConfiguratorHint(Object configuratorHint) { }

        @Override public BeanDescriptionCache getBeanDescriptionCache() { return null; }

        @Override public void addImport(String stem, String fqcn) { }

        @Override public Map<String, String> getImportMapCopy() { return Collections.emptyMap(); }

        @Override public String getImport(String stem) { return stem; }

        @Override public void addDependencyDefinition(DependencyDefinition dd) { }

        @Override public List<DependencyDefinition> getDependencyDefinitions() { return Collections.emptyList(); }

        @Override public List<String> getDependeeNamesForModel(Model model) { return Collections.emptyList(); }

        @Override public boolean hasDependers(String dependeeName) { return false; }

        @Override public void markStartOfNamedDependee(String name) { }

        @Override public boolean isNamedDependeeStarted(String name) { return false; }

        @Override public String getProperty(String key) { return null; }

        @Override public void addSubstitutionProperty(String key, String value) { }

        @Override public void addSubstitutionProperties(Properties props) { }

        @Override public void addImport(String stem, String fqcn) { }

        @Override public String getImport(String stem) { return stem; }

        @Override public Map<String, String> getImportMapCopy() { return Collections.emptyMap(); }

        // ContextAwareBase methods (delegated to this SimpleContext)
        @Override public void setContext(Context context) { /* no‑op */ }

        @Override public Context getContext() { return this; }

        @Override public void addStatus(Status status) { /* no‑op */ }

        @Override public void addInfo(String msg) { /* no‑op */ }

        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addWarn(String msg) { /* no‑op */ }

        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addError(String msg) { /* no‑op */ }

        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} stub – it only satisfies the interface. */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status) { }
        @Override public void addOnConsoleListener(StatusListener listener) { }
        @Override public void removeOnConsoleListener(StatusListener listener) { }
        @Override public void addListener(StatusListener listener) { }
        @Override public void removeListener(StatusListener listener) { }
        @Override public void clear() { }
    }

    /**
     * A concrete {@link SequenceNumberGeneratorModel} that returns a
     * configurable class name.  The real Logback model class stores the
     * class name as an attribute; for the purpose of the test we simply
     * override {@code getClassName()}.
     */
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

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        assertEquals(SequenceNumberGeneratorModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSuccessAndPostHandle() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Use a short name that will be resolved via the import map.
        String shortName = "sg";
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(shortName, fqcn);

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);

        // ---- handle -------------------------------------------------
        handler.handle(mic, model);

        // After a successful handle the generator must be on the MIC stack.
        Object top = mic.peekObject();
        assertNotNull("Generator should have been pushed on the stack", top);
        assertTrue("Pushed object must implement SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        SequenceNumberGenerator generator = (SequenceNumberGenerator) top;

        // ---- postHandle ---------------------------------------------
        handler.postHandle(mic, model);

        // The generator should now be registered with the context.
        assertSame("Context must contain the same generator instance after postHandle",
                generator, ctx.getSequenceNumberGenerator());

        // Stack must be empty after a correct postHandle.
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassNameDoesNotThrow() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Model returns null for class name.
        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(null);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);

        handler.handle(mic, model);

        // No object should be pushed because of the error flag.
        assertTrue("Object stack must remain empty when class name is missing", mic.isObjectStackEmpty());

        // postHandle should simply return without affecting the context.
        handler.postHandle(mic, model);
        assertNull("Context must not have a generator after handling a model with missing class name",
                ctx.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleInvalidClassNameThrowsModelHandlerException() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Use a short name that resolves to a non‑existent class.
        String shortName = "bad";
        mic.addImport(shortName, "non.existent.ClassName");

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to invalid class name");
        } catch (ModelHandlerException e) {
            // Expected path – the underlying OptionHelper threw an exception.
            assertThat(e.getCause(), anyOf(
                    instanceOf(IncompatibleClassException.class),
                    instanceOf(DynamicClassLoadingException.class),
                    instanceOf(ClassNotFoundException.class)));
        }

        // Because an exception was thrown, the error flag is set.
        // postHandle must simply return without changing the context.
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle should not throw even when an earlier error occurred");
        }
        assertNull("No generator should be registered after a failed handle", ctx.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandleMismatchedObjectLogsWarnAndLeavesStackIntact() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String shortName = "sg";
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(shortName, fqcn);

        TestSequenceNumberGeneratorModel model = new TestSequenceNumberGeneratorModel(shortName);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);

        // Successful handle – pushes the correct generator.
        handler.handle(mic, model);
        Object correctGenerator = mic.peekObject();
        assertNotNull(correctGenerator);

        // Replace the top of the stack with a different object.
        mic.popObject();                     // pop the correct generator
        mic.pushObject("I am not a generator"); // push a dummy object

        // Now invoke postHandle – it should detect the mismatch.
        handler.postHandle(mic, model);

        // The dummy object must still be on the stack because the handler
        // does not pop it when the objects differ.
        assertFalse("Stack must not be empty after mismatched postHandle", mic.isObjectStackEmpty());
        assertEquals("Dummy object must remain on top of stack", "I am not a generator", mic.peekObject());

        // The context must still have no generator registered.
        assertNull("Context must not have a generator after mismatched postHandle", ctx.getSequenceNumberGenerator());
    }
}
