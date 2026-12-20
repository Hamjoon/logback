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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementations required for the tests
     * ----------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods of StatusManager are not needed for the current
        // test suite; they are provided as no‑op/default implementations.
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void clear() {}
        @Override public boolean contains(Status status) { return false; }
        @Override public int getCount() { return statusList.size(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public int getMaxLevel() { return 0; }
        @Override public void setMaxLevel(int maxLevel) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
    }

    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return statusManager; }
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
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  1. Constructor & basic map handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateAppenderBagsAndObjectMap() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // initially the object map is empty
        assertTrue(mic.getObjectMap().isEmpty());

        // after calling createAppenderBags the required entries must exist
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();

        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));

        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    /** -----------------------------------------------------------------------
     *  2. Model stack operations
     * ----------------------------------------------------------------------- */
    @Test
    public void testModelStackOperations() {
        Context ctx = new SimpleContext();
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

    /** -----------------------------------------------------------------------
     *  3. Object stack operations
     * ----------------------------------------------------------------------- */
    @Test
    public void testObjectStackOperations() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String s = "testString";
        Integer i = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(s);
        mic.pushObject(i);

        assertFalse(mic.isObjectStackEmpty());
        assertSame(i, mic.peekObject());
        assertSame(s, mic.getObject(0));
        assertSame(i, mic.getObject(1));

        assertSame(i, mic.popObject());
        assertSame(s, mic.peekObject());

        assertSame(s, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------------
     *  4. Property substitution (VariableSubstitutionsHelper)
     * ----------------------------------------------------------------------- */
    @Test
    public void testSubstitution() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addSubstitutionProperty("myKey", "realValue");
        String result = mic.subst("${myKey}");
        assertEquals("realValue", result);
    }

    /** -----------------------------------------------------------------------
     *  5. Dependency handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testDependencyDefinitions() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Model depender = new Model();
        DependencyDefinition dd1 = new DependencyDefinition(depender, "dep1");
        DependencyDefinition dd2 = new DependencyDefinition(depender, "dep2");

        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);

        // the returned list must be unmodifiable
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(2, deps.size());
        assertTrue(deps.contains(dd1));
        assertTrue(deps.contains(dd2));
        try {
            deps.add(dd1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // getDependeeNamesForModel should return the correct names
        List<String> names = mic.getDependeeNamesForModel(depender);
        assertTrue(names.containsAll(Arrays.asList("dep1", "dep2")));

        // hasDependers should detect existing and non‑existing entries
        assertTrue(mic.hasDependers("dep1"));
        assertFalse(mic.hasDependers("nonexistent"));
        // passing null must not throw (the method only creates an exception instance)
        assertFalse(mic.hasDependers(null));
    }

    /** -----------------------------------------------------------------------
     *  6. Named dependee start/stop tracking
     * ----------------------------------------------------------------------- */
    @Test
    public void testNamedDependeeTracking() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        assertFalse(mic.isNamedDependeeStarted("myDep"));
        mic.markStartOfNamedDependee("myDep");
        assertTrue(mic.isNamedDependeeStarted("myDep"));
    }

    /** -----------------------------------------------------------------------
     *  7. Import handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testImportMap() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // getImportMapCopy must be a shallow copy
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));

        // modifications to the copy must not affect the original map
        copy.put("Set", "java.util.Set");
        assertNull(mic.getImport("Set"));

        // getImport behavior
        assertEquals("java.util.List", mic.getImport("List"));
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));
        assertNull(mic.getImport(null));
    }

    /** -----------------------------------------------------------------------
     *  8. Configurator supplier getter/setter
     * ----------------------------------------------------------------------- */
    @Test
    public void testConfiguratorSupplier() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Supplier<GenericXMLConfigurator> supplier = () -> null;
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    /** -----------------------------------------------------------------------
     *  9. Property map isolation (copy of map)
     * ----------------------------------------------------------------------- */
    @Test
    public void testCopyOfPropertyMapIsolation() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addSubstitutionProperty("a", "1");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));

        // modify the copy and ensure the original stays unchanged
        copy.put("a", "2");
        assertEquals("1", mic.getProperty("a"));
    }

    /** -----------------------------------------------------------------------
     * 10. BeanDescriptionCache and DefaultNestedComponentRegistry are non‑null
     * ----------------------------------------------------------------------- */
    @Test
    public void testAuxiliaryObjectsExist() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        assertNotNull(mic.getBeanDescriptionCache());
        assertNotNull(mic.getDefaultNestedComponentRegistry());
    }

    /** -----------------------------------------------------------------------
     * 11. Top model getter/setter
     * ----------------------------------------------------------------------- */
    @Test
    public void testTopModelAccessors() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Model top = new Model();
        mic.setTopModel(top);
        assertSame(top, mic.getTopModel());
    }

    /** -----------------------------------------------------------------------
     * 12. Configurator hint getter/setter
     * ----------------------------------------------------------------------- */
    @Test
    public void testConfiguratorHint() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx, "initialHint");
        assertEquals("initialHint", mic.getConfiguratorHint());

        mic.setConfiguratorHint(12345);
        assertEquals(12345, mic.getConfiguratorHint());
    }
}
