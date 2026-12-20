package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Minimal {@link Context} implementation used only for unit‑testing
 * {@link ModelInterpretationContext}.  All methods return harmless defaults
 * – the class does **not** attempt to be a full Logback context.
 */
class SimpleContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final Map<String, String> propertyMap = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    @Override public StatusManager getStatusManager() { return null; }
    @Override public Object getObject(String key) { return objectMap.get(key); }
    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    @Override public String getProperty(String key) { return propertyMap.get(key); }
    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    @Override public String getName() { return "SimpleContext"; }
    @Override public void setName(String name) { /* ignore */ }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return lock; }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public void register(LifeCycle component) { /* ignore */ }
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* ignore */ }
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* ignore */ }
    // Default methods from Context are fine as‑is.
}

/**
 * Unit tests that exercise every public method of {@link ModelInterpretationContext}.
 */
public class ModelInterpretationContextTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    // -------------------------------------------------------------------------
    // Basic constructor behaviour
    // -------------------------------------------------------------------------

    @Test
    public void constructorInitialisesFields() {
        ModelInterpretationContext mic = newMic();

        // objectMap starts empty – createAppenderBags must be called explicitly
        assertTrue(mic.getObjectMap().isEmpty());

        // stacks are empty
        assertTrue(mic.isObjectStackEmpty());
        assertTrue(mic.isModelStackEmpty());

        // defaultNestedComponentRegistry is never null
        assertNotNull(mic.getDefaultNestedComponentRegistry());

        // bean description cache is also non‑null
        assertNotNull(mic.getBeanDescriptionCache());

        // no configurator hint by default
        assertNull(mic.getConfiguratorHint());
    }

    // -------------------------------------------------------------------------
    // Object map & appender bags
    // -------------------------------------------------------------------------

    @Test
    public void createAppenderBagsPopulatesObjectMap() {
        ModelInterpretationContext mic = newMic();
        mic.createAppenderBags();

        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));

        // both values must be empty maps
        assertTrue(((Map<?, ?>) map.get(JoranConstants.APPENDER_BAG)).isEmpty());
        assertTrue(((Map<?, ?>) map.get(JoranConstants.APPENDER_REF_BAG)).isEmpty());
    }

    // -------------------------------------------------------------------------
    // Top model getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void topModelGetterSetterWork() {
        ModelInterpretationContext mic = newMic();
        Model model = new Model();
        mic.setTopModel(model);
        assertSame(model, mic.getTopModel());
    }

    // -------------------------------------------------------------------------
    // Model stack operations
    // -------------------------------------------------------------------------

    @Test
    public void modelStackPushPeekPopBehaveCorrectly() {
        ModelInterpretationContext mic = newMic();
        Model m1 = new Model();
        Model m2 = new Model();

        assertTrue(mic.isModelStackEmpty());

        mic.pushModel(m1);
        assertFalse(mic.isModelStackEmpty());
        assertSame(m1, mic.peekModel());

        mic.pushModel(m2);
        assertSame(m2, mic.peekModel());

        assertSame(m2, mic.popModel());
        assertSame(m1, mic.peekModel());

        assertSame(m1, mic.popModel());
        assertTrue(mic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    // Object stack operations
    // -------------------------------------------------------------------------

    @Test
    public void objectStackOperationsWork() {
        ModelInterpretationContext mic = newMic();
        String s = "hello";
        Integer i = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(s);
        mic.pushObject(i);

        assertFalse(mic.isObjectStackEmpty());
        assertEquals(i, mic.peekObject());
        assertEquals(i, mic.getObject(1));
        assertEquals(s, mic.getObject(0));

        assertEquals(i, mic.popObject());
        assertEquals(s, mic.peekObject());
        assertEquals(s, mic.popObject());

        assertTrue(mic.isObjectStackEmpty());
    }

    // -------------------------------------------------------------------------
    // Configurator hint getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void configuratorHintCanBeSetAndRetrieved() {
        ModelInterpretationContext mic = newMic();
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    // -------------------------------------------------------------------------
    // BeanDescriptionCache accessor
    // -------------------------------------------------------------------------

    @Test
    public void beanDescriptionCacheIsAccessible() {
        ModelInterpretationContext mic = newMic();
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache);
    }

    // -------------------------------------------------------------------------
    // Variable substitution (subst) and property handling
    // -------------------------------------------------------------------------

    @Test
    public void substReturnsUnchangedWhenNoProperty() {
        ModelInterpretationContext mic = newMic();
        String input = "no-substitution";
        assertSame(input, mic.subst(input));
    }

    @Test
    public void substPerformsVariableSubstitution() {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("myKey", "myValue");
        // VariableSubstitutionsHelper uses the ${key} syntax internally.
        // We do not depend on the exact syntax; we only verify that the helper
        // replaces the placeholder with the supplied value.
        String result = mic.subst("${myKey}");
        assertEquals("myValue", result);
    }

    // -------------------------------------------------------------------------
    // Dependency handling
    // -------------------------------------------------------------------------

    @Test
    public void dependencyDefinitionLifecycle() {
        ModelInterpretationContext mic = newMic();
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "someDependee");

        mic.addDependencyDefinition(dd);

        // getDependencyDefinitions should return an unmodifiable view
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(1, list.size());
        assertSame(dd, list.get(0));
        try {
            list.add(dd);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // getDependeeNamesForModel must return the dependee name for matching depender
        List<String> dependees = mic.getDependeeNamesForModel(depender);
        assertEquals(Collections.singletonList("someDependee"), dependees);

        // hasDependers – true when there is a matching dependee name
        assertTrue(mic.hasDependers("someDependee"));
        // false for unknown name
        assertFalse(mic.hasDependers("unknown"));
        // false for null / empty – method does not throw
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers("   "));
    }

    // -------------------------------------------------------------------------
    // Named dependee start tracking
    // -------------------------------------------------------------------------

    @Test
    public void namedDependeeStartTrackingWorks() {
        ModelInterpretationContext mic = newMic();
        String name = "myDependee";

        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    // -------------------------------------------------------------------------
    // Import map handling
    // -------------------------------------------------------------------------

    @Test
    public void importMapOperations() {
        ModelInterpretationContext mic = newMic();

        // unknown stem returns stem itself
        assertEquals("java.util.List", mic.getImport("java.util.List"));

        // null stem returns null
        assertNull(mic.getImport(null));

        // add import and retrieve
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
        // unknown after adding still returns stem
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));

        // copy of map is independent
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals("java.util.List", copy.get("List"));
        copy.put("Another", "value");
        assertNull(mic.getImport("Another"));
    }

    // -------------------------------------------------------------------------
    // Configurator supplier getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void configuratorSupplierGetterSetter() {
        ModelInterpretationContext mic = newMic();

        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    // -------------------------------------------------------------------------
    // Copy‑constructor copies mutable state but leaves original untouched
    // -------------------------------------------------------------------------

    @Test
    public void copyConstructorCopiesImportAndPropertiesAndCreatesAppenderBags() {
        // original MIC
        ModelInterpretationContext original = newMic();
        original.addImport("Foo", "com.example.Foo");
        original.addSubstitutionProperty("key", "value");
        original.createAppenderBags(); // ensure original also has bags

        // copy
        ModelInterpretationContext copy = new ModelInterpretationContext(original);

        // imports are a deep copy
        assertEquals("com.example.Foo", copy.getImport("Foo"));
        copy.addImport("Bar", "com.example.Bar");
        assertNull(original.getImport("Bar"));

        // substitution properties are copied
        assertEquals("value", copy.getProperty("key"));
        copy.addSubstitutionProperty("key", "newValue");
        assertEquals("newValue", copy.getProperty("key"));
        assertEquals("value", original.getProperty("key"));

        // appender bags exist in the copy (original already had them)
        Map<String, Object> copyMap = copy.getObjectMap();
        assertTrue(copyMap.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(copyMap.containsKey(JoranConstants.APPENDER_REF_BAG));
    }

    // -------------------------------------------------------------------------
    // Miscellaneous getters
    // -------------------------------------------------------------------------

    @Test
    public void gettersReturnNonNullInstances() {
        ModelInterpretationContext mic = newMic();
        assertNotNull(mic.getDefaultNestedComponentRegistry());
        assertNotNull(mic.getBeanDescriptionCache());
        assertNotNull(mic.getObjectMap());
    }
}
