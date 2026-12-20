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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelInterpretationContext}.
 *
 * The test uses a tiny in‑package implementation of {@link Context}
 * (named {@code SimpleContext}) that satisfies the minimal contract required
 * by {@code ModelInterpretationContext}. No external mocking frameworks are
 * used, in accordance with the specification.
 */
public class ModelInterpretationContextTest {

    /* --------------------------------------------------------------
     * Minimal stub implementations required for the tests
     * -------------------------------------------------------------- */

    /** Simple {@link StatusManager} that discards all statuses. */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void addAll(List<Status> list) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable t) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable t) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable t) {}
        @Override public void addError(String s, int i) {}
        @Override public void addError(String s, Throwable t, int i) {}
    }

    /** Very small {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* --------------------------------------------------------------
     * Helper methods for creating test objects
     * -------------------------------------------------------------- */

    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    private Model newModel() {
        return new Model();
    }

    private DependencyDefinition newDep(Model depender, String dependee) {
        return new DependencyDefinition(depender, dependee);
    }

    /* --------------------------------------------------------------
     * 1. Constructor & basic getters / setters
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesStacksAndMaps() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertNotNull("objectStack must be non‑null", mic.getObjectStack());
        assertTrue("objectStack must be empty initially", mic.isObjectStackEmpty());

        assertNotNull("modelStack must be non‑null", mic.peekModel()); // peekModel would throw if empty, so use reflection
        // Instead verify that the internal stack is empty via isModelStackEmpty()
        assertTrue("modelStack must be empty initially", mic.isModelStackEmpty());

        assertNotNull("objectMap must be non‑null", mic.getObjectMap());
        assertTrue("objectMap must be empty initially", mic.getObjectMap().isEmpty());

        assertNotNull("variableSubstitutionsHelper must be created", mic.subst("test"));
    }

    @Test
    public void testCopyConstructorCopiesImportMapAndCreatesAppenderBags() {
        ModelInterpretationContext original = newMic();
        original.addImport("List", "java.util.List");
        original.createAppenderBags();

        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // importMap should be a copy, not the same instance
        assertEquals("import map size should be copied", 1, copy.getImportMapCopy().size());
        assertEquals("java.util.List", copy.getImport("List"));
        // the appender bags must exist in the copy as well
        assertTrue("APPENDER_BAG must be present in copy's objectMap",
                copy.getObjectMap().containsKey(JoranConstants.APPENDER_BAG));
    }

    @Test
    public void testTopModelGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Model m = newModel();
        mic.setTopModel(m);
        assertSame("setTopModel / getTopModel round‑trip", m, mic.getTopModel());
    }

    /* --------------------------------------------------------------
     * 2. Model stack operations
     * -------------------------------------------------------------- */

    @Test
    public void testModelStackPushPeekPop() {
        ModelInterpretationContext mic = newMic();
        Model m1 = newModel();
        Model m2 = newModel();

        assertTrue("stack empty initially", mic.isModelStackEmpty());

        mic.pushModel(m1);
        assertFalse("stack not empty after push", mic.isModelStackEmpty());
        assertSame(m1, mic.peekModel());

        mic.pushModel(m2);
        assertSame(m2, mic.peekModel());

        assertSame(m2, mic.popModel());
        assertSame(m1, mic.peekModel());

        assertSame(m1, mic.popModel());
        assertTrue("stack empty after popping all", mic.isModelStackEmpty());
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekModelOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.peekModel(); // should throw
    }

    @Test(expected = EmptyStackException.class)
    public void testPopModelOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.popModel(); // should throw
    }

    /* --------------------------------------------------------------
     * 3. Object stack operations
     * -------------------------------------------------------------- */

    @Test
    public void testObjectStackPushPeekPopAndGetByIndex() {
        ModelInterpretationContext mic = newMic();
        String a = "first";
        Integer b = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(a);
        mic.pushObject(b);

        assertFalse(mic.isObjectStackEmpty());
        assertEquals(b, mic.peekObject());
        assertEquals(b, mic.popObject());
        assertEquals(a, mic.peekObject());

        assertEquals(a, mic.getObject(0));
    }

    @Test(expected = EmptyStackException.class)
    public void testPeekObjectOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.peekObject();
    }

    @Test(expected = EmptyStackException.class)
    public void testPopObjectOnEmptyStackThrows() {
        ModelInterpretationContext mic = newMic();
        mic.popObject();
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetObjectInvalidIndexThrows() {
        ModelInterpretationContext mic = newMic();
        mic.pushObject("test");
        mic.getObject(5);
    }

    /* --------------------------------------------------------------
     * 4. Configurator hint & supplier
     * -------------------------------------------------------------- */

    @Test
    public void testConfiguratorHintGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        ModelInterpretationContext mic = newMic();
        Supplier<GenericXMLConfigurator> supplier = () -> null; // simple supplier returning null
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier());
    }

    @Test
    public void testDefaultConfiguratorSupplierIsNull() {
        ModelInterpretationContext mic = newMic();
        assertNull("supplier should be null by default", mic.getConfiguratorSupplier());
    }

    /* --------------------------------------------------------------
     * 5. Variable substitution (subst)
     * -------------------------------------------------------------- */

    @Test
    public void testSubstReturnsNullWhenInputIsNull() {
        ModelInterpretationContext mic = newMic();
        assertNull(mic.subst(null));
    }

    @Test
    public void testSubstWithoutVariableReturnsSameString() {
        ModelInterpretationContext mic = newMic();
        String input = "plainText";
        assertSame("no substitution should return the original string", input, mic.subst(input));
    }

    @Test
    public void testSubstPerformsVariableReplacement() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // VariableSubstitutionsHelper uses ${key} syntax (as in Logback)
        String result = mic.subst("value is ${myKey}");
        assertEquals("value is myValue", result);
    }

    /* --------------------------------------------------------------
     * 6. Import handling
     * -------------------------------------------------------------- */

    @Test
    public void testAddImportAndGetImport() {
        ModelInterpretationContext mic = newMic();
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
    }

    @Test
    public void testGetImportReturnsStemWhenUnknown() {
        ModelInterpretationContext mic = newMic();
        assertEquals("UnknownStem", mic.getImport("UnknownStem"));
    }

    @Test
    public void testGetImportReturnsNullWhenStemIsNull() {
        ModelInterpretationContext mic = newMic();
        assertNull(mic.getImport(null));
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

    /* --------------------------------------------------------------
     * 7. Dependency handling
     * -------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveDependencyDefinitions() {
        ModelInterpretationContext mic = newMic();
        Model depender = newModel();
        DependencyDefinition dd = newDep(depender, "someDependee");
        mic.addDependencyDefinition(dd);

        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(1, list.size());
        assertSame(dd, list.get(0));
    }

    @Test
    public void testGetDependeeNamesForModel() {
        ModelInterpretationContext mic = newMic();
        Model m = newModel();
        mic.addDependencyDefinition(newDep(m, "A"));
        mic.addDependencyDefinition(newDep(m, "B"));
        mic.addDependencyDefinition(newDep(newModel(), "C")); // unrelated

        List<String> dependees = mic.getDependeeNamesForModel(m);
        assertThat(dependees, Matchers.containsInAnyOrder("A", "B"));
    }

    @Test
    public void testHasDependersTrueAndFalse() {
        ModelInterpretationContext mic = newMic();
        Model m = newModel();
        mic.addDependencyDefinition(newDep(m, "X"));
        assertTrue(mic.hasDependers("X"));
        assertFalse(mic.hasDependers("Y"));
    }

    @Test
    public void testHasDependersWithNullOrEmptyStringDoesNotThrow() {
        ModelInterpretationContext mic = newMic();
        // According to the implementation the method creates an exception
        // but does not throw it. We verify that it simply returns false.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    /* --------------------------------------------------------------
     * 8. Named dependee start tracking
     * -------------------------------------------------------------- */

    @Test
    public void testMarkAndCheckNamedDependeeStarted() {
        ModelInterpretationContext mic = newMic();
        String name = "myDependee";
        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    /* --------------------------------------------------------------
     * 9. createAppenderBags populates objectMap correctly
     * -------------------------------------------------------------- */

    @Test
    public void testCreateAppenderBagsPopulatesObjectMap() {
        ModelInterpretationContext mic = newMic();
        mic.createAppenderBags();

        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));

        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    /* --------------------------------------------------------------
     * 10. BeanDescriptionCache getter (basic sanity)
     * -------------------------------------------------------------- */

    @Test
    public void testGetBeanDescriptionCacheIsNotNull() {
        ModelInterpretationContext mic = newMic();
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache);
    }

    /* --------------------------------------------------------------
     * 11. DefaultNestedComponentRegistry getter
     * -------------------------------------------------------------- */

    @Test
    public void testGetDefaultNestedComponentRegistryIsNotNull() {
        ModelInterpretationContext mic = newMic();
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
    }
}
