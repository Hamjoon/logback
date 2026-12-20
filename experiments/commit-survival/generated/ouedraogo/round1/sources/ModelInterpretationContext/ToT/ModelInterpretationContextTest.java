package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /** A very small concrete Context implementation used only for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        // ---------- PropertyContainer ----------
        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        // ---------- Context ----------
        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op for test
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return this;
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /** Minimal StatusManager that discards all statuses. */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
    }

    private SimpleContext simpleContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        simpleContext = new SimpleContext();
        mic = new ModelInterpretationContext(simpleContext);
    }

    // -----------------------------------------------------------------------
    //  Tests for object‑map handling
    // -----------------------------------------------------------------------
    @Test
    public void testCreateAppenderBags_initializesBothBags() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));
        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof HashMap);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof HashMap);
    }

    // -----------------------------------------------------------------------
    //  Top model getter / setter
    // -----------------------------------------------------------------------
    @Test
    public void testTopModelGetterSetter() {
        Model m = new Model();
        mic.setTopModel(m);
        assertSame(m, mic.getTopModel());
    }

    // -----------------------------------------------------------------------
    //  Model stack operations
    // -----------------------------------------------------------------------
    @Test
    public void testModelStackPushPeekPopAndEmptyCheck() {
        assertTrue(mic.isModelStackEmpty());

        Model a = new Model();
        Model b = new Model();

        mic.pushModel(a);
        assertFalse(mic.isModelStackEmpty());
        assertSame(a, mic.peekModel());

        mic.pushModel(b);
        assertSame(b, mic.peekModel());

        assertSame(b, mic.popModel());
        assertSame(a, mic.peekModel());

        assertSame(a, mic.popModel());
        assertTrue(mic.isModelStackEmpty());
    }

    // -----------------------------------------------------------------------
    //  Object stack operations
    // -----------------------------------------------------------------------
    @Test
    public void testObjectStackOperations() {
        assertTrue(mic.isObjectStackEmpty());

        String obj1 = "first";
        Integer obj2 = 42;

        mic.pushObject(obj1);
        assertFalse(mic.isObjectStackEmpty());
        assertSame(obj1, mic.peekObject());

        mic.pushObject(obj2);
        assertSame(obj2, mic.peekObject());

        assertSame(obj2, mic.popObject());
        assertSame(obj1, mic.peekObject());

        assertSame(obj1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testGetObjectByIndex() {
        mic.pushObject("zero");
        mic.pushObject("one");
        mic.pushObject("two");

        assertEquals("zero", mic.getObject(0));
        assertEquals("one", mic.getObject(1));
        assertEquals("two", mic.getObject(2));
    }

    // -----------------------------------------------------------------------
    //  Configurator hint getter / setter
    // -----------------------------------------------------------------------
    @Test
    public void testConfiguratorHint() {
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    // -----------------------------------------------------------------------
    //  BeanDescriptionCache accessor
    // -----------------------------------------------------------------------
    @Test
    public void testGetBeanDescriptionCacheReturnsSameInstance() {
        BeanDescriptionCache cache1 = mic.getBeanDescriptionCache();
        BeanDescriptionCache cache2 = mic.getBeanDescriptionCache();
        assertSame(cache1, cache2);
    }

    // -----------------------------------------------------------------------
    //  Variable substitution (subst)
    // -----------------------------------------------------------------------
    @Test
    public void testSubstReplacesVariableUsingContextProperties() {
        simpleContext.putProperty("myVar", "myValue");
        String result = mic.subst("${myVar}");
        assertEquals("myValue", result);
    }

    @Test
    public void testSubstReturnsOriginalWhenVariableCannotBeResolved() {
        String input = "${unknown}";
        String result = mic.subst(input);
        assertEquals(input, result);
    }

    @Test
    public void testSubstHandlesNullInputGracefully() {
        assertNull(mic.subst(null));
    }

    // -----------------------------------------------------------------------
    //  Substitution properties handling
    // -----------------------------------------------------------------------
    @Test
    public void testAddSubstitutionPropertyTrimsAndOverwrites() {
        mic.addSubstitutionProperty(" key ", "  value  ");
        assertEquals("value", mic.getProperty(" key "));
        // overwrite
        mic.addSubstitutionProperty(" key ", "new");
        assertEquals("new", mic.getProperty(" key "));
    }

    @Test
    public void testAddSubstitutionPropertyIgnoresNullKeyOrValue() {
        mic.addSubstitutionProperty(null, "v");
        mic.addSubstitutionProperty("k", null);
        // map stays empty
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddSubstitutionPropertiesFromPropertiesObject() {
        Properties props = new Properties();
        props.setProperty("a", " 1 ");
        props.setProperty("b", "2");
        mic.addSubstitutionProperties(props);
        assertEquals("1", mic.getProperty("a"));
        assertEquals("2", mic.getProperty("b"));
    }

    // -----------------------------------------------------------------------
    //  Dependency handling
    // -----------------------------------------------------------------------
    @Test
    public void testAddAndRetrieveDependencyDefinitions() {
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "myDependee");
        mic.addDependencyDefinition(dd);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());
        assertSame(dd, defs.get(0));

        // verify unmodifiable
        try {
            defs.add(dd);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
        }
    }

    @Test
    public void testGetDependeeNamesForModel() {
        Model m1 = new Model();
        Model m2 = new Model();

        mic.addDependencyDefinition(new DependencyDefinition(m1, "A"));
        mic.addDependencyDefinition(new DependencyDefinition(m1, "B"));
        mic.addDependencyDefinition(new DependencyDefinition(m2, "C"));

        List<String> dependees = mic.getDependeeNamesForModel(m1);
        assertThat(dependees, Matchers.containsInAnyOrder("A", "B"));
        assertEquals(0, mic.getDependeeNamesForModel(new Model()).size());
    }

    @Test
    public void testHasDependersBehaviour() {
        Model m = new Model();
        mic.addDependencyDefinition(new DependencyDefinition(m, "X"));

        assertTrue(mic.hasDependers("X"));
        assertFalse(mic.hasDependers("Y"));
        // null / empty should simply return false (the method does not throw)
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testMarkAndCheckNamedDependeeStarted() {
        assertFalse(mic.isNamedDependeeStarted("foo"));
        mic.markStartOfNamedDependee("foo");
        assertTrue(mic.isNamedDependeeStarted("foo"));
    }

    // -----------------------------------------------------------------------
    //  Property retrieval – MIC overrides Context
    // -----------------------------------------------------------------------
    @Test
    public void testGetPropertyPrefersLocalPropertiesOverContext() {
        simpleContext.putProperty("key", "contextValue");
        mic.addSubstitutionProperty("key", "micValue");
        assertEquals("micValue", mic.getProperty("key"));
    }

    @Test
    public void testGetPropertyFallsBackToContext() {
        simpleContext.putProperty("onlyInContext", "cVal");
        assertEquals("cVal", mic.getProperty("onlyInContext"));
    }

    // -----------------------------------------------------------------------
    //  Import handling
    // -----------------------------------------------------------------------
    @Test
    public void testAddAndRetrieveImport() {
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
        // unknown stem returns the stem itself
        assertEquals("Unknown", mic.getImport("Unknown"));
        // null handling
        assertNull(mic.getImport(null));
    }

    @Test
    public void testGetImportMapCopyIsIndependent() {
        mic.addImport("Map", "java.util.Map");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals("java.util.Map", copy.get("Map"));
        // modify original map – copy must stay unchanged
        mic.addImport("Set", "java.util.Set");
        assertNull(copy.get("Set"));
    }

    // -----------------------------------------------------------------------
    //  getCopyOfPropertyMap returns a defensive copy
    // -----------------------------------------------------------------------
    @Test
    public void testGetCopyOfPropertyMapIsDefensive() {
        mic.addSubstitutionProperty("p", "v");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals("v", copy.get("p"));
        // modify the returned map – original must stay unchanged
        copy.put("p", "changed");
        assertEquals("v", mic.getProperty("p"));
    }
}
