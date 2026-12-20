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

    /** -----------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the
     *  methods required by {@link ModelInterpretationContext} are
     *  implemented.  All other methods throw
     *  {@link UnsupportedOperationException}.
     *  ----------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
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

        // ----- PropertyContainer default methods -----
        @Override public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                putProperty(name, props.getProperty(name));
            }
        }
    }

    private ModelInterpretationContext mic;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
    }

    /** -----------------------------------------------------------
     *  1.  Public constructor tests
     *  ----------------------------------------------------------- */
    @Test
    public void testConstructorWithContextOnly() {
        ModelInterpretationContext m = new ModelInterpretContext(context);
        assertNotNull(m);
        assertSame(context, m.getContext());
        assertNull(m.getConfiguratorHint());
    }

    @Test
    public void testConstructorWithContextAndHint() {
        Object hint = new Object();
        ModelInterpretationContext m = new ModelInterpretationContext(context, hint);
        assertSame(hint, m.getConfiguratorHint());
    }

    @Test
    public void testCopyConstructorCopiesImportMapAndVariableSubstitutions() {
        mic.addImport("List", "java.util.List");
        mic.addSubstitutionProperty("key", "value");

        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        assertEquals("java.util.List", copy.getImport("List"));
        assertEquals("value", copy.getProperty("key"));
    }

    /** -----------------------------------------------------------
     *  2.  Stack handling tests
     *  ----------------------------------------------------------- */
    @Test
    public void testObjectStackPushPeekPop() {
        assertTrue(mic.isObjectStackEmpty());

        String obj = "testObject";
        mic.pushObject(obj);
        assertFalse(mic.isObjectStackEmpty());
        assertSame(obj, mic.peekObject());

        Object popped = mic.popObject();
        assertSame(obj, popped);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekObjectOnEmptyStackThrows() {
        mic.peekObject(); // should throw EmptyStackException
    }

    @Test(expected = EmptyStackException.class)
    public void testPopObjectOnEmptyStackThrows() {
        mic.popObject(); // should throw EmptyStackException
    }

    @Test
    public void testObjectStackGetByIndex() {
        mic.pushObject("first");
        mic.pushObject("second");
        assertEquals("first", mic.getObject(0));
        assertEquals("second", mic.getObject(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetObjectWithInvalidIndexThrows() {
        mic.pushObject("only");
        mic.getObject(5); // out of range
    }

    @Test
    public void testModelStackPushPeekPop() {
        Model model = new Model();
        mic.pushModel(model);
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());

        Model popped = mic.popModel();
        assertSame(model, popped);
        assertTrue(mic.isModelStackEmpty());
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekModelOnEmptyStackThrows() {
        mic.peekModel();
    }

    @Test(expected = EmptyStackException.class)
    public void testPopModelOnEmptyStackThrows() {
        mic.popModel();
    }

    /** -----------------------------------------------------------
     *  3.  Top model getter / setter
     *  ----------------------------------------------------------- */
    @Test
    public void testTopModelAccessors() {
        Model top = new Model();
        mic.setTopModel(top);
        assertSame(top, mic.getTopModel());
    }

    /** -----------------------------------------------------------
     *  4.  Appender bag creation
     *  ----------------------------------------------------------- */
    @Test
    public void testCreateAppenderBagsPopulatesObjectMap() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();

        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));

        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    /** -----------------------------------------------------------
     *  5.  Dependency handling
     *  ----------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveDependencyDefinitions() {
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "myDependee");
        mic.addDependencyDefinition(dd);

        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(1, list.size());
        assertSame(dd, list.get(0));

        // unmodifiable list – attempt to modify should fail
        try {
            list.add(dd);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetDependeeNamesForModel() {
        Model m1 = new Model();
        Model m2 = new Model();
        mic.addDependencyDefinition(new DependencyDefinition(m1, "A"));
        mic.addDependencyDefinition(new DependencyDefinition(m1, "B"));
        mic.addDependencyDefinition(new DependencyDefinition(m2, "C"));

        List<String> depNames = mic.getDependeeNamesForModel(m1);
        assertEquals(2, depNames.size());
        assertTrue(depNames.containsAll(Arrays.asList("A", "B")));
        assertFalse(depNames.contains("C"));
    }

    @Test
    public void testHasDependersNormalAndEdgeCases() {
        Model m = new Model();
        mic.addDependencyDefinition(new DependencyDefinition(m, "exists"));

        // normal case
        assertTrue(mic.hasDependers("exists"));

        // non‑existing name
        assertFalse(mic.hasDependers("notThere"));

        // null – per implementation a new IllegalArgumentException is created but not thrown
        assertFalse(mic.hasDependers(null));

        // empty string – same behaviour
        assertFalse(mic.hasDependers(""));
    }

    /** -----------------------------------------------------------
     *  6.  Named dependee start tracking
     *  ----------------------------------------------------------- */
    @Test
    public void testMarkAndCheckNamedDependee() {
        String name = "myDependee";
        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    /** -----------------------------------------------------------
     *  7.  Import handling
     *  ----------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveImport() {
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
    }

    @Test
    public void testGetImportUnknownStemReturnsStemItself() {
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));
    }

    @Test
    public void testGetImportWithNullReturnsNull() {
        assertNull(mic.getImport(null));
    }

    @Test
    public void testGetImportMapCopyIsIndependent() {
        mic.addImport("Map", "java.util.Map");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals("java.util.Map", copy.get("Map"));

        // modify the copy – original map must stay unchanged
        copy.put("Map", "changed");
        assertEquals("java.util.Map", mic.getImport("Map"));
    }

    /** -----------------------------------------------------------
     *  8.  Configurator hint and supplier
     *  ----------------------------------------------------------- */
    @Test
    public void testConfiguratorHintGetterSetter() {
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    /** -----------------------------------------------------------
     *  9.  Variable substitution (subst)
     *  ----------------------------------------------------------- */
    @Test
    public void testSubstWithoutSubstitutionReturnsOriginal() {
        String input = "plainText";
        assertSame(input, mic.subst(input));
    }

    @Test
    public void testSubstWithVariableReplaced() {
        // VariableSubstitutionsHelper expects the ${key} syntax
        mic.addSubstitutionProperty("myKey", "myValue");
        String result = mic.subst("${myKey}");
        assertEquals("myValue", result);
    }

    /** -----------------------------------------------------------
     *  10.  BeanDescriptionCache accessor
     *  ----------------------------------------------------------- */
    @Test
    public void testGetBeanDescriptionCacheIsNotNull() {
        assertNotNull(mic.getBeanDescriptionCache());
    }

    /** -----------------------------------------------------------
     *  11.  DefaultNestedComponentRegistry accessor
     *  ----------------------------------------------------------- */
    @Test
    public void testGetDefaultNestedComponentRegistryIsNotNull() {
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
    }

    /** -----------------------------------------------------------
     *  12.  Property container methods (delegated to VariableSubstitutionsHelper)
     *  ----------------------------------------------------------- */
    @Test
    public void testAddAndGetSubstitutionPropertyViaInterface() {
        mic.addSubstitutionProperty("propKey", "propValue");
        assertEquals("propValue", mic.getProperty("propKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        mic.addSubstitutionProperty("k1", "v1");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals("v1", copy.get("k1"));
        copy.put("k1", "changed");
        // original map must remain unchanged
        assertEquals("v1", mic.getProperty("k1"));
    }
}
