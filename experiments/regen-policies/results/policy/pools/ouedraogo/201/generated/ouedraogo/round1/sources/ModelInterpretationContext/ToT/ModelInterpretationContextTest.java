package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /** A very small stub implementation of {@link Context}. Only the methods required by the
     *  class under test are implemented. All other methods return harmless defaults. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return "simple"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
    }

    // ----------------------------------------------------------------------
    // Constructor & basic fields
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorInitialisesStacksAndMaps() {
        assertNotNull("objectStack must be created", mic.getObjectStack());
        assertTrue("objectStack should start empty", mic.isObjectStackEmpty());

        assertNotNull("modelStack must be created", mic.peekModel()); // peekModel would throw if empty, so we test isModelStackEmpty instead
        assertTrue("modelStack should start empty", mic.isModelStackEmpty());

        assertNotNull("objectMap must be instantiated", mic.getObjectMap());
        assertTrue("objectMap should be empty initially", mic.getObjectMap().isEmpty());

        assertNotNull("variableSubstitutionsHelper must be non‑null", mic.variableSubstitutionsHelper);
        assertNotNull("importMap must be non‑null", mic.importMap);
        assertNotNull("beanDescriptionCache must be non‑null", mic.getBeanDescriptionCache());
    }

    // ----------------------------------------------------------------------
    // createAppenderBags
    // ----------------------------------------------------------------------
    @Test
    public void testCreateAppenderBagsAddsExpectedEntries() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertTrue("APPENDER_BAG key must be present", map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("APPENDER_REF_BAG key must be present", map.containsKey(JoranConstants.APPENDER_REF_BAG));

        assertTrue("APPENDER_BAG must be a Map", map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue("APPENDER_REF_BAG must be a Map", map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    // ----------------------------------------------------------------------
    // Top model getter / setter
    // ----------------------------------------------------------------------
    @Test
    public void testTopModelGetterSetter() {
        Model dummy = new Model();
        mic.setTopModel(dummy);
        assertSame("setTopModel / getTopModel round‑trip", dummy, mic.getTopModel());
    }

    // ----------------------------------------------------------------------
    // Model stack operations
    // ----------------------------------------------------------------------
    @Test
    public void testModelStackOperations() {
        Model m1 = new Model();
        Model m2 = new Model();

        assertTrue("stack should be empty initially", mic.isModelStackEmpty());

        mic.pushModel(m1);
        assertFalse("stack not empty after push", mic.isModelStackEmpty());
        assertSame("peekModel returns last pushed", m1, mic.peekModel());

        mic.pushModel(m2);
        assertSame("peekModel now returns m2", m2, mic.peekModel());

        assertSame("popModel returns m2", m2, mic.popModel());
        assertSame("peekModel after pop returns m1", m1, mic.peekModel());

        assertSame("popModel returns m1", m1, mic.popModel());
        assertTrue("stack empty after popping all", mic.isModelStackEmpty());
    }

    // ----------------------------------------------------------------------
    // Object stack operations
    // ----------------------------------------------------------------------
    @Test
    public void testObjectStackOperations() {
        String o1 = "first";
        Integer o2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(o1);
        assertFalse(mic.isObjectStackEmpty());
        assertSame(o1, mic.peekObject());
        assertSame(o1, mic.getObject(0));

        mic.pushObject(o2);
        assertSame(o2, mic.peekObject());
        assertSame(o2, mic.getObject(1));

        assertSame(o2, mic.popObject());
        assertSame(o1, mic.peekObject());

        assertSame(o1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    // ----------------------------------------------------------------------
    // Configurator hint getter / setter
    // ----------------------------------------------------------------------
    @Test
    public void testConfiguratorHintGetterSetter() {
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());

        mic.setConfiguratorHint(null);
        assertNull(mic.getConfiguratorHint());
    }

    // ----------------------------------------------------------------------
    // Variable substitution (subst)
    // ----------------------------------------------------------------------
    @Test
    public void testSubstitutionWorks() {
        // add a property and verify substitution
        mic.addSubstitutionProperty("key", "value");
        String result = mic.subst("${key}");
        assertEquals("value", result);

        // when no substitution occurs the original string is returned unchanged
        String unchanged = mic.subst("plain");
        assertEquals("plain", unchanged);
    }

    // ----------------------------------------------------------------------
    // DefaultNestedComponentRegistry accessor
    // ----------------------------------------------------------------------
    @Test
    public void testGetDefaultNestedComponentRegistry() {
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
        // the registry is mutable – we can add a dummy entry and read it back
        registry.add(String.class, "dummy", Integer.class);
        assertEquals(Integer.class, registry.findDefaultComponentType(String.class, "dummy"));
    }

    // ----------------------------------------------------------------------
    // Dependency handling
    // ----------------------------------------------------------------------
    @Test
    public void testDependencyDefinitionLifecycle() {
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "myDependee");

        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(1, list.size());
        assertSame(dd, list.get(0));

        // the returned list must be unmodifiable
        try {
            list.add(dd);
            fail("Dependency list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // getDependeeNamesForModel
        List<String> dependees = mic.getDependeeNamesForModel(depender);
        assertEquals(Collections.singletonList("myDependee"), dependees);

        // hasDependers positive case
        assertTrue(mic.hasDependers("myDependee"));

        // hasDependers negative case
        assertFalse(mic.hasDependers("unknown"));
    }

    @Test
    public void testHasDependersInvalidArgumentsDoNotThrow() {
        // According to the implementation the method constructs an exception but does not throw it.
        // Verify that null or empty strings simply return false.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    // ----------------------------------------------------------------------
    // Named dependee start tracking
    // ----------------------------------------------------------------------
    @Test
    public void testNamedDependeeTracking() {
        String name = "someDep";
        assertFalse(mic.isNamedDependeeStarted(name));

        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));

        // marking again does not cause duplication issues
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    // ----------------------------------------------------------------------
    // Property container delegation
    // ----------------------------------------------------------------------
    @Test
    public void testPropertyContainerDelegation() {
        mic.addSubstitutionProperty("p1", "v1");
        assertEquals("v1", mic.getProperty("p1"));

        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(1, copy.size());
        assertEquals("v1", copy.get("p1"));
    }

    // ----------------------------------------------------------------------
    // Import handling
    // ----------------------------------------------------------------------
    @Test
    public void testImportHandling() {
        // null stem returns null
        assertNull(mic.getImport(null));

        // unknown stem returns the stem itself
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));

        // add an import and retrieve it
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));

        // overriding an existing import
        mic.addImport("List", "java.awt.List");
        assertEquals("java.awt.List", mic.getImport("List"));

        // getImportMapCopy is a defensive copy
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals("java.awt.List", copy.get("List"));
        copy.put("Foo", "bar");
        assertNull(mic.getImport("Foo"));
    }

    // ----------------------------------------------------------------------
    // Configurator supplier getter / setter
    // ----------------------------------------------------------------------
    @Test
    public void testConfiguratorSupplierGetterSetter() {
        // supplier returning a dummy configurator
        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());

        mic.setConfiguratorSupplier(null);
        assertNull(mic.getConfiguratorSupplier());
    }

    // ----------------------------------------------------------------------
    // BeanDescriptionCache accessor
    // ----------------------------------------------------------------------
    @Test
    public void testBeanDescriptionCacheIsCreated() {
        assertNotNull("BeanDescriptionCache must be instantiated in constructor", mic.getBeanDescriptionCache());
    }
}
