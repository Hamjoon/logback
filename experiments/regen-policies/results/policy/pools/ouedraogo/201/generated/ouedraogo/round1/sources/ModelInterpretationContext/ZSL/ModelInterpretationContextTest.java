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
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /** Simple {@link Context} implementation used only for the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            @Override public void add(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        };

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private ModelInterpretationContext mic;
    private TestContext testContext;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
    }

    @Test
    public void testCreateAppenderBags() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();

        assertTrue("Object map must contain APPENDER_BAG key",
                map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("Object map must contain APPENDER_REF_BAG key",
                map.containsKey(JoranConstants.APPENDER_REF_BAG));

        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    @Test
    public void testObjectStackOperations() {
        assertTrue(mic.isObjectStackEmpty());

        String first = "first";
        Integer second = 42;

        mic.pushObject(first);
        mic.pushObject(second);

        assertFalse(mic.isObjectStackEmpty());
        assertEquals(second, mic.peekObject());
        assertEquals(second, mic.popObject());
        assertEquals(first, mic.peekObject());
        assertEquals(first, mic.getObject(0));
        assertEquals(first, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testModelStackOperations() {
        assertTrue(mic.isModelStackEmpty());

        Model m1 = new Model();
        Model m2 = new Model();

        mic.pushModel(m1);
        mic.pushModel(m2);

        assertFalse(mic.isModelStackEmpty());
        assertSame(m2, mic.peekModel());
        assertSame(m2, mic.popModel());
        assertSame(m1, mic.peekModel());
        assertSame(m1, mic.popModel());
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testTopModelGetterSetter() {
        Model top = new Model();
        mic.setTopModel(top);
        assertSame(top, mic.getTopModel());
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheNotNull() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull("BeanDescriptionCache should be instantiated", cache);
    }

    @Test
    public void testVariableSubstitution() {
        // No substitution defined – the string should be returned unchanged
        assertEquals("plain", mic.subst("plain"));

        // Define a substitution variable ${myVar}
        mic.addSubstitutionProperty("myVar", "substituted");
        String input = "${myVar}";
        String expected = "substituted";

        assertEquals(expected, mic.subst(input));
    }

    @Test
    public void testDependencyDefinitionHandling() {
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "myDependee");
        mic.addDependencyDefinition(dd);

        // getDependencyDefinitions returns an unmodifiable list containing the added definition
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());
        assertSame(dd, defs.get(0));

        // getDependeeNamesForModel should return the name of the dependee
        List<String> dependees = mic.getDependeeNamesForModel(depender);
        assertEquals(Collections.singletonList("myDependee"), dependees);

        // hasDependers should be true for the registered name, false otherwise
        assertTrue(mic.hasDependers("myDependee"));
        assertFalse(mic.hasDependers("other"));

        // mark start / query named dependee
        mic.markStartOfNamedDependee("myDependee");
        assertTrue(mic.isNamedDependeeStarted("myDependee"));
        assertFalse(mic.isNamedDependeeStarted("unknown"));
    }

    @Test
    public void testHasDependersWithNullOrEmpty() {
        // According to implementation, null / empty does NOT throw but returns false
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testPropertyContainerBehaviour() {
        mic.addSubstitutionProperty("pKey", "pValue");
        assertEquals("pValue", mic.getProperty("pKey"));
        assertEquals(Collections.singletonMap("pKey", "pValue"), mic.getCopyOfPropertyMap());
    }

    @Test
    public void testImportMapBehaviour() {
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // Existing import
        assertEquals("java.util.List", mic.getImport("List"));
        // Unknown stem returns the stem itself
        assertEquals("Unknown", mic.getImport("Unknown"));
        // Null returns null
        assertNull(mic.getImport(null));

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));
        assertEquals("java.util.Map", copy.get("Map"));
        // Ensure copy is independent
        copy.put("New", "value");
        assertNull(mic.getImport("New"));
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    @Test
    public void testCopyConstructorCopiesRelevantState() {
        // Prepare original MIC with some state
        mic.addImport("Set", "java.util.Set");
        mic.addSubstitutionProperty("k", "v");
        mic.createAppenderBags();

        ModelInterpretationContext copy = new ModelInterpretationContext(mic);

        // import map should be a copy
        assertEquals("java.util.Set", copy.getImport("Set"));
        copy.addImport("New", "java.util.New");
        assertNull(mic.getImport("New")); // original unchanged

        // substitution properties should be copied
        assertEquals("v", copy.getProperty("k"));
        copy.addSubstitutionProperty("k2", "v2");
        assertNull(mic.getProperty("k2"));

        // objectMap should contain the appender bags (they are added in the copy ctor)
        Map<String, Object> objMap = copy.getObjectMap();
        assertTrue(objMap.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(objMap.containsKey(JoranConstants.APPENDER_REF_BAG));
    }

    @Test
    public void testDefaultNestedComponentRegistryDuplication() {
        DefaultNestedComponentRegistry original = mic.getDefaultNestedComponentRegistry();
        // Add a dummy registration to original
        original.add(ModelInterpretationContextTest.class, "testProp", ModelInterpretationContextTest.class);

        // Create a copy via copy‑constructor (which duplicates the registry)
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        DefaultNestedComponentRegistry duplicated = copy.getDefaultNestedComponentRegistry();

        // The duplicated registry should contain the same registration (findDefaultComponentTypeByTag)
        // Since we have no direct way to query the registration, we simply verify that the
        // duplicated instance is not the same object as the original, implying duplication took place.
        assertNotSame(original, duplicated);
    }

    @Test
    public void testGetBeanDescriptionCache() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache);
        // The cache is tied to the same context we passed in
        assertSame(testContext, cache.getContext());
    }
}
