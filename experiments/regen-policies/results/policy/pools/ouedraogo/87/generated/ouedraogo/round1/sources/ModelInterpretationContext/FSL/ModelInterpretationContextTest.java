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
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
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
import java.util.function.Supplier;

/**
 * Unit tests for {@link ModelInterpretationContext}.
 * <p>
 * The tests use a very small {@link SimpleContext} implementation that satisfies
 * the {@link Context} contract without pulling in the whole Logback runtime.
 * No mocking frameworks are used – all objects are real instances.
 */
public class ModelInterpretationContextTest {

    /** Minimal {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    @Test
    public void testConstructorAndBasicFields() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // objectStack and modelStack must be empty initially
        assertTrue(mic.isObjectStackEmpty());
        assertTrue(mic.isModelStackEmpty());

        // bean description cache must be created
        assertNotNull(mic.getBeanDescriptionCache());

        // default nested component registry must be non‑null
        assertNotNull(mic.getDefaultNestedComponentRegistry());

        // appender bags are not created automatically; must call createAppenderBags()
        assertTrue(mic.getObjectMap().isEmpty());
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));
        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    @Test
    public void testTopModelGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        mic.setTopModel(model);
        assertSame(model, mic.getTopModel());
    }

    @Test
    public void testModelStackOperations() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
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

    @Test
    public void testObjectStackOperations() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String s1 = "first";
        Integer i2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(s1);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(s1, mic.peekObject());
        assertEquals(s1, mic.getObject(0));

        mic.pushObject(i2);
        assertEquals(i2, mic.peekObject());
        assertEquals(i2, mic.getObject(1));

        assertEquals(i2, mic.popObject());
        assertEquals(s1, mic.popObject());

        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testVariableSubstitutionAndInfoLogging() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("myKey", "myValue");

        // No substitution needed
        assertEquals("plain", mic.subst("plain"));

        // Substitution using ${...} syntax – VariableSubstitutionsHelper supports this pattern
        assertEquals("myValue", mic.subst("${myKey}"));
    }

    @Test
    public void testDependencyDefinitionsAndQueries() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Model depender1 = new Model();
        Model depender2 = new Model();

        DependencyDefinition dd1 = new DependencyDefinition(depender1, "depA");
        DependencyDefinition dd2 = new DependencyDefinition(depender1, "depB");
        DependencyDefinition dd3 = new DependencyDefinition(depender2, "depC");

        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);

        // getDependencyDefinitions returns an unmodifiable view
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(3, defs.size());
        assertTrue(defs.contains(dd1));
        try {
            defs.add(dd1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // getDependeeNamesForModel
        List<String> dependeesForDepender1 = mic.getDependeeNamesForModel(depender1);
        assertEquals(2, dependeesForDepender1.size());
        assertTrue(dependeesForDepender1.contains("depA"));
        assertTrue(dependeesForDepender1.contains("depB"));

        // hasDependers true/false
        assertTrue(mic.hasDependers("depA"));
        assertFalse(mic.hasDependers("nonExisting"));

        // Passing null or empty string does not throw (the method only creates an exception instance)
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testNamedDependeeTracking() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.markStartOfNamedDependee("alpha");
        mic.markStartOfNamedDependee("beta");

        assertTrue(mic.isNamedDependeeStarted("alpha"));
        assertTrue(mic.isNamedDependeeStarted("beta"));
        assertFalse(mic.isNamedDependeeStarted("gamma"));
    }

    @Test
    public void testPropertyContainerDelegation() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addSubstitutionProperty("p1", "v1");
        mic.addSubstitutionProperty("p2", "v2");

        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
        assertNull(mic.getProperty("unknown"));

        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(2, copy.size());
        assertEquals("v1", copy.get("p1"));
        assertEquals("v2", copy.get("p2"));
    }

    @Test
    public void testImportMapBehaviour() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));
        assertEquals("java.util.Map", copy.get("Map"));

        // known stem
        assertEquals("java.util.List", mic.getImport("List"));
        // unknown stem returns the stem itself
        assertEquals("Set", mic.getImport("Set"));
        // null returns null
        assertNull(mic.getImport(null));
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // initially null
        assertNull(mic.getConfiguratorSupplier());

        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    @Test
    public void testCopyConstructorDuplicatesState() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext original = new ModelInterpretationContext(ctx);
        original.addImport("Foo", "com.example.Foo");
        original.addSubstitutionProperty("k", "v");
        original.markStartOfNamedDependee("named");
        original.setConfiguratorHint("hint");
        original.setTopModel(new Model());

        ModelInterpretationContext copy = new ModelInterpretationContext(original);

        // imports are duplicated
        assertEquals("com.example.Foo", copy.getImport("Foo"));

        // substitution properties are duplicated
        assertEquals("v", copy.getProperty("k"));

        // started dependees are duplicated
        assertTrue(copy.isNamedDependeeStarted("named"));

        // configurator hint is copied
        assertEquals("hint", copy.getConfiguratorHint());

        // top model is null (not copied by constructor)
        assertNull(copy.getTopModel());

        // object map contains appender bags (createAppenderBags called in copy ctor)
        assertTrue(copy.getObjectMap().containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(copy.getObjectMap().containsKey(JoranConstants.APPENDER_REF_BAG));
    }
}
