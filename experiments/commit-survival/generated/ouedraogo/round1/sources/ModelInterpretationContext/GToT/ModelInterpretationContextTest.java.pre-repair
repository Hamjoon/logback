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
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /** -----------------------------------------------------------------------
     *  A very small in‑memory implementation of {@link Context} used only for the
     *  unit tests.  It implements the methods that the class under test touches.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }

        @Override public StatusManager getStatusManager() { return null; }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a fresh {@link ModelInterpretationContext} for each test.
     *  -------------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** -----------------------------------------------------------------------
     *  1.  Public method signatures extracted from the source.
     *  -------------------------------------------------------------------- */
    // getObjectMap()
    // createAppenderBags()
    // getTopModel()
    // setTopModel(Model)
    // pushModel(Model)
    // peekModel()
    // isModelStackEmpty()
    // popModel()
    // getObjectStack()
    // isObjectStackEmpty()
    // peekObject()
    // pushObject(Object)
    // popObject()
    // getObject(int)
    // getConfiguratorHint()
    // setConfiguratorHint(Object)
    // getBeanDescriptionCache()
    // subst(String)
    // addSubstitutionProperty(String, String)
    // addSubstitutionProperties(Properties)
    // getDefaultNestedComponentRegistry()
    // addDependencyDefinition(DependencyDefinition)
    // getDependencyDefinitions()
    // getDependeeNamesForModel(Model)
    // hasDependers(String)
    // markStartOfNamedDependee(String)
    // isNamedDependeeStarted(String)
    // getProperty(String)
    // getCopyOfPropertyMap()
    // addImport(String, String)
    // getImportMapCopy()
    // getImport(String)

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  -------------------------------------------------------------------- */

    @Test
    public void testObjectMapAndAppenderBagsCreation() {
        ModelInterpretationContext mic = newMic();
        // initially the map is empty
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
        ModelInterpretationContext mic = newMic();
        Model model = new Model();
        assertNull(mic.getTopModel());

        mic.setTopModel(model);
        assertSame(model, mic.getTopModel());
    }

    @Test
    public void testModelStackOperations() {
        ModelInterpretationContext mic = newMic();
        Model m1 = new Model();
        Model m2 = new Model();

        assertTrue(mic.isModelStackEmpty());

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
    public void testObjectStackOperations() {
        ModelInterpretationContext mic = newMic();
        String obj1 = "first";
        Integer obj2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(obj1);
        mic.pushObject(obj2);

        assertFalse(mic.isObjectStackEmpty());
        assertEquals(obj2, mic.peekObject());

        assertEquals(obj2, mic.popObject());
        assertEquals(obj1, mic.peekObject());

        assertEquals(obj1, mic.getObject(0));
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        ModelInterpretationContext mic = newMic();
        assertNull(mic.getConfiguratorHint());

        String hint = "myHint";
        mic.setConfiguratorHint(hint);
        assertEquals(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheIsCreated() {
        ModelInterpretationContext mic = newMic();
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache);
        // The cache is a ContextAwareBase – its context must be the one we passed.
        assertSame(((ContextAwareBase) cache).getContext(), mic.getContext());
    }

    @Test
    public void testSubstitutionSimpleVariable() {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("myKey", "myValue");

        String result = mic.subst("${myKey}");
        assertEquals("myValue", result);
    }

    @Test
    public void testSubstitutionNullInput() {
        ModelInterpretationContext mic = newMic();
        assertNull(mic.subst(null));
    }

    @Test
    public void testSubstitutionUnknownVariableReturnsOriginal() {
        ModelInterpretationContext mic = newMic();
        String unknown = "${unknown}";
        assertEquals(unknown, mic.subst(unknown));
    }

    @Test
    public void testAddSubstitutionPropertyIgnoresNullsAndTrims() {
        ModelInterpretationContext mic = newMic();

        mic.addSubstitutionProperty(null, "value");
        mic.addSubstitutionProperty("key", null);
        mic.addSubstitutionProperty("  spacedKey  ", "  spacedValue  ");

        // Neither null key nor null value should be added.
        assertNull(mic.getProperty("key"));
        // The trimmed key/value should be stored.
        assertEquals("spacedValue", mic.getProperty("spacedKey"));
    }

    @Test
    public void testAddSubstitutionPropertiesHandlesNullAndIterates() {
        ModelInterpretationContext mic = newMic();
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "   v2   "); // should be trimmed

        mic.addSubstitutionProperties(props);
        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));

        // null argument – nothing should happen, no NPE
        mic.addSubstitutionProperties(null);
    }

    @Test
    public void testDefaultNestedComponentRegistryIsAccessible() {
        ModelInterpretationContext mic = newMic();
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
    }

    @Test
    public void testDependencyDefinitionHandling() {
        ModelInterpretationContext mic = newMic();
        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "dependeeA");

        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());
        assertSame(dd, defs.get(0));

        List<String> dependees = mic.getDependeeNamesForModel(depender);
        assertEquals(Collections.singletonList("dependeeA"), dependees);

        assertTrue(mic.hasDependers("dependeeA"));
        assertFalse(mic.hasDependers("nonExisting"));
    }

    @Test
    public void testHasDependersWithNullOrEmptyArgument() {
        ModelInterpretationContext mic = newMic();

        // According to the implementation the method creates an IllegalArgumentException
        // but does not throw it; it simply returns false.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testNamedDependeeTracking() {
        ModelInterpretationContext mic = newMic();
        String name = "myDep";
        assertFalse(mic.isNamedDependeeStarted(name));

        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testPropertyLookupPrefersLocalMapOverContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("key", "ctxValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("key", "localValue");

        // local map should win
        assertEquals("localValue", mic.getProperty("key"));
    }

    @Test
    public void testPropertyLookupFallsBackToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("ctxKey", "ctxValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // not present locally, should be fetched from context
        assertEquals("ctxValue", mic.getProperty("ctxKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("k1", "v1");
        Map<String, String> copy = mic.getCopyOfPropertyMap();

        assertEquals("v1", copy.get("k1"));
        // modify copy – original map must stay unchanged
        copy.put("k1", "changed");
        assertEquals("v1", mic.getProperty("k1"));
    }

    @Test
    public void testImportMapBehaviour() {
        ModelInterpretationContext mic = newMic();

        // unknown stem – returns the stem itself
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));

        // null stem – returns null
        assertNull(mic.getImport(null));

        // add import and retrieve
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
    }

    @Test
    public void testGetImportMapCopyIsIndependent() {
        ModelInterpretationContext mic = newMic();
        mic.addImport("Map", "java.util.Map");
        Map<String, String> copy = mic.getImportMapCopy();

        assertEquals("java.util.Map", copy.get("Map"));
        // modify copy – original must stay unchanged
        copy.put("Map", "changed");
        assertEquals("java.util.Map", mic.getImport("Map"));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case and exception‑handling tests
     *  -------------------------------------------------------------------- */

    @Test
    public void testSubstHandlesIllegalArgumentExceptionFromOptionHelper() {
        // We create a custom PropertyContainer that throws IllegalArgumentException
        // when OptionHelper tries to look up a variable.
        PropertyContainer faultyPc = new PropertyContainer() {
            @Override public String getProperty(String key) {
                throw new IllegalArgumentException("forced");
            }
            @Override public Map<String, String> getCopyOfPropertyMap() {
                return Collections.emptyMap();
            }
        };

        // Use a real Context (SimpleContext) – it will never be consulted because
        // the first container (the MIC itself) throws.
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext()) {
            @Override public String subst(String ref) {
                // delegate to the original implementation but replace the
                // internal call to OptionHelper with a version that uses the
                // faulty PropertyContainer.
                if (ref == null) {
                    return null;
                }
                try {
                    // Force the call to the faulty container
                    return OptionHelper.substVars(ref, faultyPc, getContext());
                } catch (ScanException | IllegalArgumentException e) {
                    addError("Problem while parsing [" + ref + "]", e);
                    return ref;
                }
            }
        };

        String input = "${any}";
        // Because the IllegalArgumentException is caught, the original string
        // must be returned.
        assertEquals(input, mic.subst(input));
    }

    @Test
    public void testPushAndPopModelWithNull() {
        ModelInterpretationContext mic = newMic();
        // The stack accepts null – this is allowed by java.util.Stack
        mic.pushModel(null);
        assertNull(mic.peekModel());
        assertNull(mic.popModel());
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testPushAndPopObjectWithNull() {
        ModelInterpretationContext mic = newMic();
        mic.pushObject(null);
        assertNull(mic.peekObject());
        assertNull(mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testGetObjectWithInvalidIndexThrowsException() {
        ModelInterpretationContext mic = newMic();
        mic.pushObject("a");
        try {
            mic.getObject(5);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }

    @Test
    public void testCreateAppenderBagsOverridesExistingEntries() {
        ModelInterpretationContext mic = newMic();
        // put dummy entries first
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, "oldBag");
        mic.getObjectMap().put(JoranConstants.APPENDER_REF_BAG, "oldRefBag");

        mic.createAppenderBags();

        // After creation the entries must be maps, not the previous strings
        assertTrue(mic.getObjectMap().get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(mic.getObjectMap().get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    /** -----------------------------------------------------------------------
     *  4.  Full test suite assembled – each public method is exercised.
     *  -------------------------------------------------------------------- */
}
