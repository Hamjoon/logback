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
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContextTest {

    /**
     * Minimal {@link Context} implementation needed for the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return "simple";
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
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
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
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                properties.put(name, props.getProperty(name));
            }
        }
    }

    // ----------------------------------------------------------------------
    // List of public methods (extracted from the source)
    // ----------------------------------------------------------------------
    // Constructors
    //   ModelInterpretationContext(Context)
    //   ModelInterpretationContext(Context, Object)
    //   ModelInterpretationContext(ModelInterpretationContext)
    // Instance methods
    //   Map<String,Object> getObjectMap()
    //   void createAppenderBags()
    //   Model getTopModel()
    //   void setTopModel(Model)
    //   void pushModel(Model)
    //   Model peekModel()
    //   boolean isModelStackEmpty()
    //   Model popModel()
    //   Stack<Object> getObjectStack()
    //   boolean isObjectStackEmpty()
    //   Object peekObject()
    //   void pushObject(Object)
    //   Object popObject()
    //   Object getObject(int)
    //   Object getConfiguratorHint()
    //   void setConfiguratorHint(Object)
    //   BeanDescriptionCache getBeanDescriptionCache()
    //   String subst(String)
    //   DefaultNestedComponentRegistry getDefaultNestedComponentRegistry()
    //   void addDependencyDefinition(DependencyDefinition)
    //   List<DependencyDefinition> getDependencyDefinitions()
    //   List<String> getDependeeNamesForModel(Model)
    //   boolean hasDependers(String)
    //   void markStartOfNamedDependee(String)
    //   boolean isNamedDependeeStarted(String)
    //   void addSubstitutionProperty(String,String)               // from interface
    //   String getProperty(String)
    //   Map<String,String> getCopyOfPropertyMap()
    //   void addImport(String,String)
    //   Map<String,String> getImportMapCopy()
    //   String getImport(String)
    //   Supplier<? extends GenericXMLConfigurator> getConfiguratorSupplier()
    //   void setConfiguratorSupplier(Supplier<? extends GenericXMLConfigurator>)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorAndBasicFields() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        assertNotNull(mic.getObjectMap());
        assertTrue(mic.isObjectStackEmpty());
        assertTrue(mic.isModelStackEmpty());
        assertNull(mic.getTopModel());
        assertNull(mic.getConfiguratorHint());
        assertNotNull(mic.getBeanDescriptionCache());
        assertNotNull(mic.getDefaultNestedComponentRegistry());
    }

    @Test
    public void testCreateAppenderBagsPopulatesObjectMap() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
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
        String obj1 = "first";
        Integer obj2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(obj1);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(obj1, mic.peekObject());

        mic.pushObject(obj2);
        assertEquals(obj2, mic.peekObject());

        assertEquals(obj2, mic.popObject());
        assertEquals(obj1, mic.getObject(0));
        assertEquals(obj1, mic.popObject());

        assertTrue(mic.isObjectStackEmpty());
    }

    @Test(expected = EmptyStackException.class)
    public void testObjectStackPeekWhenEmptyThrows() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.peekObject(); // should throw EmptyStackException
    }

    @Test(expected = EmptyStackException.class)
    public void testModelStackPeekWhenEmptyThrows() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.peekModel(); // should throw EmptyStackException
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
    public void testSubstitutionHelper() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // No substitution
        String unchanged = mic.subst("plainText");
        assertEquals("plainText", unchanged);

        // Substitution occurs
        String substituted = mic.subst("${myKey}");
        assertEquals("myValue", substituted);
    }

    @Test
    public void testSubstWithNullInput() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertNull(mic.subst(null));
    }

    @Test
    public void testDependencyDefinitionWorkflow() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model depender = new Model();

        DependencyDefinition dd1 = new DependencyDefinition(depender, "A");
        DependencyDefinition dd2 = new DependencyDefinition(depender, "B");
        DependencyDefinition dd3 = new DependencyDefinition(new Model(), "C"); // different depender

        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);

        // getDependencyDefinitions returns an unmodifiable list
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(3, defs.size());
        assertThat(defs, hasItems(dd1, dd2, dd3));
        try {
            defs.add(new DependencyDefinition(new Model(), "X"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // getDependeeNamesForModel returns only the dependee names for the given depender
        List<String> dependeesForDepender = mic.getDependeeNamesForModel(depender);
        assertEquals(2, dependeesForDepender.size());
        assertTrue(dependeesForDepender.containsAll(Arrays.asList("A", "B")));

        // hasDependers
        assertTrue(mic.hasDependers("A"));
        assertTrue(mic.hasDependers("C"));
        assertFalse(mic.hasDependers("UNKNOWN"));
    }

    @Test
    public void testHasDependersWithNullOrEmpty() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // According to the implementation, null or empty strings simply return false
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testNamedDependeeTracking() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String name = "myDependee";

        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testImportMapBehaviour() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // initially empty
        assertTrue(mic.getImportMapCopy().isEmpty());

        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));
        assertEquals("java.util.Map", copy.get("Map"));

        // known stem
        assertEquals("java.util.List", mic.getImport("List"));
        // unknown stem returns the stem itself
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));
        // null stem returns null
        assertNull(mic.getImport(null));
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertNull(mic.getConfiguratorSupplier());

        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    // ----------------------------------------------------------------------
    // Edge cases and exceptional behaviour
    // ----------------------------------------------------------------------

    @Test
    public void testGetObjectWithInvalidIndexThrowsException() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject("onlyOne");
        try {
            mic.getObject(5);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // ok
        }
    }

    @Test
    public void testCopyOfPropertyMapReflectsAddedProperties() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("k1", "v1");
        mic.addSubstitutionProperty("k2", "v2");

        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(2, copy.size());
        assertEquals("v1", copy.get("k1"));
        assertEquals("v2", copy.get("k2"));
    }

    @Test
    public void testAddImportDoesNotModifyOriginalMapWhenCopyRequested() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("A", "alpha");
        Map<String, String> copy1 = mic.getImportMapCopy();
        mic.addImport("B", "beta");
        Map<String, String> copy2 = mic.getImportMapCopy();

        assertFalse(copy1.containsKey("B"));
        assertTrue(copy2.containsKey("B"));
    }

    @Test
    public void testDependencyDefinitionsListIsUnmodifiable() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DependencyDefinition dd = new DependencyDefinition(new Model(), "X");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testCopyConstructorCopiesImportMapAndVariableSubstitutions() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("p1", "v1");
        ModelInterpretationContext original = new ModelInterpretationContext(ctx);
        original.addImport("S", "fully.Qualified.S");
        original.addSubstitutionProperty("subKey", "subValue");

        ModelInterpretationContext copy = new ModelInterpretationContext(original);

        // import map should be a copy
        assertEquals("fully.Qualified.S", copy.getImport("S"));
        copy.addImport("T", "fully.Qualified.T");
        assertNull(original.getImport("T")); // original unchanged

        // substitution properties should be copied
        assertEquals("subValue", copy.getProperty("subKey"));
        copy.addSubstitutionProperty("subKey2", "subValue2");
        assertNull(original.getProperty("subKey2"));
    }

    @Test
    public void testGetObjectMapReturnsLiveReference() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Map<String, Object> map = mic.getObjectMap();
        map.put("myKey", "myVal");
        assertEquals("myVal", mic.getObjectMap().get("myKey"));
    }
}
