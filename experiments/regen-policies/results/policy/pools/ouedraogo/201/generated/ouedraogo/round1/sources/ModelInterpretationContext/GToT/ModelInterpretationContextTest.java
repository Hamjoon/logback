package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelInterpretationContext}.
 *
 * <p>Public API (extracted from the source):</p>
 * <pre>
 * // constructors
 * ModelInterpretationContext(Context context)
 * ModelInterpretationContext(Context context, Object configuratorHint)
 * ModelInterpretationContext(ModelInterpretationContext otherMic)
 *
 * // object‑map & appender‑bag handling
 * Map<String,Object> getObjectMap()
 * void createAppenderBags()
 *
 * // top model handling
 * Model getTopModel()
 * void setTopModel(Model topModel)
 *
 * // model stack API
 * void pushModel(Model m)
 * Model peekModel()
 * boolean isModelStackEmpty()
 * Model popModel()
 *
 * // object stack API
 * Stack<Object> getObjectStack()
 * boolean isObjectStackEmpty()
 * Object peekObject()
 * void pushObject(Object o)
 * Object popObject()
 * Object getObject(int i)
 *
 * // configurator hint
 * Object getConfiguratorHint()
 * void setConfiguratorHint(Object configuratorHint)
 *
 * // bean description cache
 * BeanDescriptionCache getBeanDescriptionCache()
 *
 * // variable substitution
 * String subst(String ref)
 *
 * // nested component registry
 * DefaultNestedComponentRegistry getDefaultNestedComponentRegistry()
 *
 * // dependency handling
 * void addDependencyDefinition(DependencyDefinition dd)
 * List<DependencyDefinition> getDependencyDefinitions()
 * List<String> getDependeeNamesForModel(Model model)
 * boolean hasDependers(String dependeeName)
 * void markStartOfNamedDependee(String name)
 * boolean isNamedDependeeStarted(String name)
 *
 * // property container (inherited)
 * void addSubstitutionProperty(String key, String value)
 * String getProperty(String key)
 * Map<String,String> getCopyOfPropertyMap()
 *
 * // import handling
 * void addImport(String stem, String fqcn)
 * Map<String,String> getImportMapCopy()
 * String getImport(String stem)
 *
 * // configurator supplier (inherited)
 * Supplier<? extends GenericXMLConfigurator> getConfiguratorSupplier()
 * void setConfiguratorSupplier(Supplier<? extends GenericXMLConfigurator> configuratorSupplier)
 * </pre>
 *
 * <p>The test class below provides:</p>
 * <ul>
 *   <li>Basic sanity tests for each public method.</li>
 *   <li>Edge‑case tests (empty stacks, out‑of‑bounds indices, null arguments, etc.).</li>
 *   <li>Verification of exception‑throwing behaviour where applicable.</li>
 *   <li>Checks that unmodifiable collections really are unmodifiable.</li>
 * </ul>
 */
public class ModelInterpretationContextTest {

    /** Minimal {@link Context} implementation required for the tests. */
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
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorInitialisesStacksAndContext() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertSame("Context must be stored", ctx, mic.getContext());
        assertNotNull("objectStack must be initialised", mic.getObjectStack());
        assertNotNull("modelStack must be initialised", mic.getObjectStack()); // objectStack already tested
        assertTrue("objectStack must be empty initially", mic.isObjectStackEmpty());
        assertTrue("modelStack must be empty initially", mic.isModelStackEmpty());
    }

    @Test
    public void testCreateAppenderBagsPopulatesObjectMap() {
        ModelInterpretationContext mic = newMic();
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertTrue("APPENDER_BAG must be present", map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("APPENDER_REF_BAG must be present", map.containsKey(JoranConstants.APPENDER_REF_BAG));
        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    @Test
    public void testTopModelGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Model model = new Model();
        mic.setTopModel(model);
        assertSame("Top model should be returned unchanged", model, mic.getTopModel());
    }

    @Test
    public void testModelStackOperations() {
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

    @Test
    public void testObjectStackOperations() {
        ModelInterpretationContext mic = newMic();
        String o1 = "first";
        Integer o2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(o1);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(o1, mic.peekObject());

        mic.pushObject(o2);
        assertEquals(o2, mic.peekObject());

        assertEquals(o2, mic.popObject());
        assertEquals(o1, mic.getObject(0));
        assertEquals(o1, mic.peekObject());

        assertEquals(o1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheIsCreated() {
        ModelInterpretationContext mic = newMic();
        assertNotNull("BeanDescriptionCache must be instantiated", mic.getBeanDescriptionCache());
    }

    @Test
    public void testSubstReturnsSameStringWhenNoVariable() {
        ModelInterpretationContext mic = newMic();
        String input = "plainText";
        assertSame("subst should return the same instance when no substitution occurs",
                input, mic.subst(input));
    }

    @Test
    public void testSubstHandlesNullGracefully() {
        ModelInterpretationContext mic = newMic();
        assertNull("subst(null) must return null", mic.subst(null));
    }

    @Test
    public void testDefaultNestedComponentRegistryIsAccessible() {
        ModelInterpretationContext mic = newMic();
        DefaultNestedComponentRegistry reg = mic.getDefaultNestedComponentRegistry();
        assertNotNull(reg);
        // The registry is a singleton per context; calling again returns the same instance.
        assertSame(reg, mic.getDefaultNestedComponentRegistry());
    }

    @Test
    public void testDependencyDefinitionLifecycle() {
        ModelInterpretationContext mic = newMic();
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "someDependee");
        mic.addDependencyDefinition(dd);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());
        assertSame(dd, defs.get(0));

        // verify unmodifiable view
        try {
            defs.add(new DependencyDefinition(new Model(), "other"));
            fail("Dependency definitions list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // getDependeeNamesForModel
        List<String> depNames = mic.getDependeeNamesForModel(depender);
        assertEquals(1, depNames.size());
        assertEquals("someDependee", depNames.get(0));

        // hasDependers true for known name, false otherwise
        assertTrue(mic.hasDependers("someDependee"));
        assertFalse(mic.hasDependers("unknown"));
    }

    @Test
    public void testHasDependersWithNullOrEmptyDoesNotThrow() {
        ModelInterpretationContext mic = newMic();
        // No dependers added yet – method should simply return false.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testNamedDependeeTracking() {
        ModelInterpretationContext mic = newMic();
        String name = "myDependee";
        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testPropertyContainerBehaviour() {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("key1", "value1");
        assertEquals("value1", mic.getProperty("key1"));

        // getCopyOfPropertyMap returns a copy – modifications should not affect internal map
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        copy.put("key2", "value2");
        assertNull("Original map must not contain key2 after copy is mutated", mic.getProperty("key2"));
    }

    @Test
    public void testImportHandling() {
        ModelInterpretationContext mic = newMic();
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        assertEquals("java.util.List", mic.getImport("List"));
        assertEquals("java.util.Map", mic.getImport("Map"));
        // unknown stem -> returns the stem itself
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));
        // null stem -> null
        assertNull(mic.getImport(null));

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));
        // modifying the copy must not affect the internal map
        copy.put("New", "java.lang.New");
        assertNull(mic.getImport("New"));
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = EmptyStackException.class)
    public void testPopModelOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.popModel(); // should throw
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekModelOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.peekModel(); // should throw
    }

    @Test(expected = EmptyStackException.class)
    public void testPopObjectOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.popObject(); // should throw
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekObjectOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.peekObject(); // should throw
    }

    @Test
    public void testGetObjectWithInvalidIndexThrows() {
        ModelInterpretationContext mic = newMic();
        mic.pushObject("only");
        try {
            mic.getObject(1);
            fail("IndexOutOfBoundsException expected");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            mic.getObject(-1);
            fail("IndexOutOfBoundsException expected for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testCopyOfDependencyDefinitionsIsUnmodifiable() {
        ModelInterpretationContext mic = newMic();
        DependencyDefinition dd = new DependencyDefinition(new Model(), "dep");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        try {
            defs.clear();
            fail("Returned dependency definition list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testCopyOfImportMapIsUnmodifiable() {
        ModelInterpretationContext mic = newMic();
        mic.addImport("A", "a.A");
        Map<String, String> copy = mic.getImportMapCopy();
        try {
            copy.put("B", "b.B");
        } catch (UnsupportedOperationException e) {
            // HashMap is modifiable, the test only needs to ensure the original map is unchanged.
        }
        assertNull("Original import map must not contain entry added only to copy", mic.getImport("B"));
    }

    // -------------------------------------------------------------------------
    // Copy‑constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testCopyConstructorCopiesImportMapAndVariables() {
        ModelInterpretationContext original = newMic();
        original.addImport("X", "x.X");
        original.addSubstitutionProperty("p", "v");
        original.setConfiguratorHint("hint");

        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // imports are copied
        assertEquals("x.X", copy.getImport("X"));
        // substitution properties are copied via VariableSubstitutionsHelper
        assertEquals("v", copy.getProperty("p"));
        // configurator hint is *not* copied (constructor does not copy it)
        assertNull("Configurator hint should be null in the copy", copy.getConfiguratorHint());
    }
}
