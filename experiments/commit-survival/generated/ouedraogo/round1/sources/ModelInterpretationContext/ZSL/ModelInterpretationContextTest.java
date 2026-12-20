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
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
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
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;

public class ModelInterpretationContextTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the methods
     *  required by the tests are fully implemented; the rest either return
     *  default values or throw {@link UnsupportedOperationException}.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return "SimpleContext";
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
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /** --------------------------------------------------------------
     *  Helper to create a fresh {@link ModelInterpretationContext}
     *  with a simple context.
     *  ------------------------------------------------------------ */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    @Test
    public void testObjectStackOperations() {
        ModelInterpretationContext mic = newMic();
        assertTrue(mic.isObjectStackEmpty());

        String obj1 = "first";
        Integer obj2 = 42;

        mic.pushObject(obj1);
        mic.pushObject(obj2);

        assertFalse(mic.isObjectStackEmpty());
        assertEquals(obj2, mic.peekObject());
        assertEquals(obj1, mic.getObject(0));
        assertEquals(obj2, mic.popObject());
        assertEquals(obj1, mic.peekObject());
        assertEquals(obj1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testModelStackOperations() {
        ModelInterpretationContext mic = newMic();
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
    public void testCreateAppenderBags() {
        ModelInterpretationContext mic = newMic();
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
        Model top = new Model();
        mic.setTopModel(top);
        assertSame(top, mic.getTopModel());
    }

    @Test
    public void testConfiguratorHint() {
        ModelInterpretationContext mic = newMic();
        assertNull(mic.getConfiguratorHint());

        String hint = "myHint";
        mic.setConfiguratorHint(hint);
        assertEquals(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheIsInstantiated() {
        ModelInterpretationContext mic = newMic();
        assertNotNull(mic.getBeanDescriptionCache());
        // BeanDescriptionCache extends ContextAwareBase, its constructor does not throw.
    }

    @Test
    public void testAddSubstitutionPropertyAndSubst() {
        ModelInterpretationContext mic = newMic();

        mic.addSubstitutionProperty("key", "  valueWithSpaces  ");
        // the value should be trimmed
        assertEquals("valueWithSpaces", mic.getProperty("key"));

        // substitution using ${...}
        String result = mic.subst("${key}");
        assertEquals("valueWithSpaces", result);

        // null reference should return null
        assertNull(mic.subst(null));
    }

    @Test
    public void testAddSubstitutionProperties() {
        ModelInterpretationContext mic = newMic();

        Properties props = new Properties();
        props.setProperty("a", "  A  ");
        props.setProperty("b", "B");

        mic.addSubstitutionProperties(props);

        assertEquals("A", mic.getProperty("a"));
        assertEquals("B", mic.getProperty("b"));
    }

    @Test
    public void testGetPropertyPrecedence() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("common", "fromContext");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // property set directly on MIC overrides context property
        mic.addSubstitutionProperty("common", "fromMIC");
        assertEquals("fromMIC", mic.getProperty("common"));

        // property only in context is returned
        mic.addSubstitutionProperty("onlyMic", null); // should be ignored
        assertEquals("fromContext", mic.getProperty("common"));
        assertNull(mic.getProperty("nonexistent"));
    }

    @Test
    public void testCopyOfPropertyMapIsIndependent() {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("x", "1");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals("1", copy.get("x"));

        // modify original, copy should stay unchanged
        mic.addSubstitutionProperty("x", "2");
        assertEquals("1", copy.get("x"));
    }

    @Test
    public void testDependencyDefinitions() {
        ModelInterpretationContext mic = newMic();

        Model depender = new Model();
        DependencyDefinition dd = new DependencyDefinition(depender, "myDependee");
        mic.addDependencyDefinition(dd);

        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(1, list.size());
        assertSame(dd, list.get(0));

        List<String> dependees = mic.getDependeeNamesForModel(depender);
        assertEquals(1, dependees.size());
        assertEquals("myDependee", dependees.get(0));

        assertTrue(mic.hasDependers("myDependee"));
        assertFalse(mic.hasDependers("unknown"));

        // null/empty name should not throw but simply return false
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testNamedDependeeTracking() {
        ModelInterpretationContext mic = newMic();
        String name = "serviceA";

        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testImportMethods() {
        ModelInterpretationContext mic = newMic();

        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        assertEquals("java.util.List", mic.getImport("List"));
        assertEquals("java.util.Map", mic.getImport("Map"));

        // unknown stem returns stem itself
        assertEquals("Unknown", mic.getImport("Unknown"));

        // null returns null
        assertNull(mic.getImport(null));

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));

        // ensure the returned map is a copy
        copy.put("New", "java.lang.Object");
        assertNull(mic.getImport("New"));
    }

    @Test
    public void testCopyConstructorCopiesStateButIsIndependent() {
        // original MIC with some state
        ModelInterpretationContext original = newMic();
        original.addSubstitutionProperty("p1", "v1");
        original.addImport("A", "a.b.C");
        Model model = new Model();
        original.setTopModel(model);
        original.markStartOfNamedDependee("dep1");
        original.createAppenderBags();

        // copy
        ModelInterpretationContext copy = new ModelInterpretationContext(original);

        // properties map copy
        assertEquals("v1", copy.getProperty("p1"));
        copy.addSubstitutionProperty("p1", "v2");
        assertEquals("v2", copy.getProperty("p1"));
        // original unchanged
        assertEquals("v1", original.getProperty("p1"));

        // import map copy
        assertEquals("a.b.C", copy.getImport("A"));
        copy.addImport("B", "b.c.D");
        assertEquals("b.c.D", copy.getImport("B"));
        assertNull(original.getImport("B"));

        // top model reference should be the same instance
        assertSame(model, copy.getTopModel());

        // started dependees list should be copied (independent)
        assertTrue(copy.isNamedDependeeStarted("dep1"));
        copy.markStartOfNamedDependee("dep2");
        assertTrue(copy.isNamedDependeeStarted("dep2"));
        assertFalse(original.isNamedDependeeStarted("dep2"));

        // appender bags must exist in the copy as well
        assertTrue(copy.getObjectMap().containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(copy.getObjectMap().containsKey(JoranConstants.APPENDER_REF_BAG));
    }

    @Test
    public void testObjectMapInitialState() {
        ModelInterpretationContext mic = newMic();
        // By default the object map is empty
        assertTrue(mic.getObjectMap().isEmpty());

        // After calling createAppenderBags it contains the two expected keys
        mic.createAppenderBags();
        assertEquals(2, mic.getObjectMap().size());
    }

    @Test
    public void testSubstHandlesScanExceptionGracefully() {
        // Force a ScanException by using a malformed variable reference.
        // OptionHelper.substVars throws ScanException when a variable is not closed.
        ModelInterpretationContext mic = newMic();
        String malformed = "${unclosed";
        String result = mic.subst(malformed);
        // In case of exception the original string is returned
        assertEquals(malformed, result);
    }
}
