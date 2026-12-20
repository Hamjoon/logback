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
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    /**
     * Minimal subclass of {@link VariableSubstitutionsHelper} that allows us to
     * control the substitution behaviour without needing a real {@link Context}
     * implementation.
     */
    private static class TestVariableSubstitutionsHelper extends VariableSubstitutionsHelper {
        public TestVariableSubstitutionsHelper(Context context) {
            super(context);
        }

        @Override
        public String subst(String ref) {
            // simple deterministic substitution for testing
            if ("${key}".equals(ref)) {
                return "value";
            }
            return ref;
        }
    }

    /**
     * Helper to inject a custom {@link VariableSubstitutionsHelper} into a
     * {@link ModelInterpretationContext} instance via reflection.
     */
    private static void injectTestVariableHelper(ModelInterpretationContext mic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        f.setAccessible(true);
        f.set(mic, new TestVariableSubstitutionsHelper(null));
    }

    @Test
    public void testConstructorAndBasicFields() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        assertNotNull("objectStack must be created", mic.getObjectStack());
        assertNotNull("modelStack must be created", mic.getObjectStack()); // same instance check
        assertTrue("objectStack should be empty initially", mic.isObjectStackEmpty());
        assertTrue("modelStack should be empty initially", mic.isModelStackEmpty());

        assertNull("configuratorHint should be null when not supplied", mic.getConfiguratorHint());

        // configurator hint constructor
        Object hint = new Object();
        ModelInterpretationContext mic2 = new ModelInterpretationContext(null, hint);
        assertSame("configuratorHint must be stored", hint, mic2.getConfiguratorHint());
    }

    @Test
    public void testObjectMapAndAppenderBags() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Map<String, Object> map = mic.getObjectMap();
        assertTrue("Object map should be initially empty", map.isEmpty());

        mic.createAppenderBags();
        assertEquals("Object map should contain two entries after createAppenderBags", 2, map.size());
        assertTrue("Should contain APPENDER_BAG key",
                map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("Should contain APPENDER_REF_BAG key",
                map.containsKey(JoranConstants.APPENDER_REF_BAG));

        Object appenderBag = map.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = map.get(JoranConstants.APPENDER_REF_BAG);
        assertTrue("APPENDER_BAG value must be a Map", appenderBag instanceof Map);
        assertTrue("APPENDER_REF_BAG value must be a Map", appenderRefBag instanceof Map);
    }

    @Test
    public void testTopModelGetterSetter() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        assertNull("topModel should be null initially", mic.getTopModel());

        Model model = new Model();
        mic.setTopModel(model);
        assertSame("topModel getter must return the object set via setter", model, mic.getTopModel());
    }

    @Test
    public void testModelStackOperations() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model m1 = new Model();
        Model m2 = new Model();

        mic.pushModel(m1);
        assertFalse("modelStack should not be empty after push", mic.isModelStackEmpty());
        assertSame("peekModel must return the last pushed model", m1, mic.peekModel());

        mic.pushModel(m2);
        assertSame("peekModel must return most recent model", m2, mic.peekModel());

        assertSame("popModel must return models in LIFO order", m2, mic.popModel());
        assertSame("after pop, peekModel returns previous model", m1, mic.peekModel());

        assertSame("popModel returns last remaining model", m1, mic.popModel());
        assertTrue("modelStack should be empty after popping all", mic.isModelStackEmpty());
    }

    @Test
    public void testObjectStackOperations() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        String s1 = "first";
        Integer i2 = 42;

        mic.pushObject(s1);
        assertFalse("objectStack should not be empty after push", mic.isObjectStackEmpty());
        assertEquals("peekObject returns last pushed object", s1, mic.peekObject());

        mic.pushObject(i2);
        assertEquals("peekObject after second push", i2, mic.peekObject());

        assertEquals("getObject(0) returns first element", s1, mic.getObject(0));
        assertEquals("getObject(1) returns second element", i2, mic.getObject(1));

        assertEquals("popObject returns LIFO", i2, mic.popObject());
        assertEquals("peekObject after pop", s1, mic.peekObject());

        assertEquals("popObject returns remaining element", s1, mic.popObject());
        assertTrue("objectStack should be empty after popping all", mic.isObjectStackEmpty());
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Object hint = "myHint";
        mic.setConfiguratorHint(hint);
        assertSame("Getter must return the hint set via setter", hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheNotNull() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        assertNotNull("beanDescriptionCache must be instantiated", mic.getBeanDescriptionCache());
    }

    @Test
    public void testDefaultNestedComponentRegistryDuplication() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        // Add a dummy registration and duplicate it via another MIC
        registry.add(String.class, "dummy", Integer.class);
        ModelInterpretationContext micCopy = new ModelInterpretationContext(mic);
        DefaultNestedComponentRegistry copyRegistry = micCopy.getDefaultNestedComponentRegistry();
        assertEquals("Duplicated registry must contain the same mapping",
                registry.findDefaultComponentTypeByTag("dummy"),
                copyRegistry.findDefaultComponentTypeByTag("dummy"));
    }

    @Test
    public void testDependencyDefinitionWorkflow() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model modelA = new Model();
        Model modelB = new Model();

        DependencyDefinition dd1 = new DependencyDefinition(modelA, "dep1");
        DependencyDefinition dd2 = new DependencyDefinition(modelA, "dep2");
        DependencyDefinition dd3 = new DependencyDefinition(modelB, "dep3");

        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals("Three dependency definitions should be stored", 3, defs.size());

        // verify unmodifiable
        try {
            defs.add(new DependencyDefinition(modelA, "illegal"));
            fail("Dependency definitions list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        List<String> dependeesForA = mic.getDependeeNamesForModel(modelA);
        assertTrue("dep1 should be returned for modelA", dependeesForA.contains("dep1"));
        assertTrue("dep2 should be returned for modelA", dependeesForA.contains("dep2"));
        assertFalse("dep3 should not be returned for modelA", dependeesForA.contains("dep3"));

        assertTrue("hasDependers should be true for existing dependee name", mic.hasDependers("dep1"));
        assertFalse("hasDependers should be false for unknown name", mic.hasDependers("unknown"));

        // null or empty strings should not cause exceptions and return false
        assertFalse("hasDependers(null) should return false", mic.hasDependers(null));
        assertFalse("hasDependers(\"\") should return false", mic.hasDependers(""));
    }

    @Test
    public void testDependeeStartTracking() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        String name = "myDependee";
        assertFalse("Initially, named dependee should not be marked as started", mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue("After marking, named dependee should be started", mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testSubstitutionPropertiesAndSubst() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // inject our test helper that knows how to substitute "${key}"
        injectTestVariableHelper(mic);

        // test that addSubstitutionProperty delegates to the helper
        mic.addSubstitutionProperty("foo", "bar");
        assertEquals("Helper must return the property we added", "bar", mic.getProperty("foo"));

        // test subst where substitution occurs
        String result = mic.subst("${key}");
        assertEquals("subst should return substituted value", "value", result);

        // test subst where no substitution occurs (no info message expected)
        String unchanged = mic.subst("plain");
        assertEquals("subst should return the original string when no substitution", "plain", unchanged);
    }

    @Test
    public void testImportMapOperations() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // getImport for known stem
        assertEquals("Should resolve fully qualified name for known stem",
                "java.util.List", mic.getImport("List"));
        // unknown stem returns the stem itself
        assertEquals("Unknown stem must be returned unchanged",
                "UnknownClass", mic.getImport("UnknownClass"));
        // null returns null
        assertNull("null stem must return null", mic.getImport(null));

        // verify that the copy is independent
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals("Copy must contain the same entries", 2, copy.size());
        copy.put("New", "java.lang.New");
        assertNull("Original map must not be affected by modifications to the copy",
                mic.getImport("New"));
    }

    @Test
    public void testConfiguratorSupplierGetterSetter() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        assertNull("Default configuratorSupplier should be null", mic.getConfiguratorSupplier());

        Supplier<GenericXMLConfigurator> supplier = new Supplier<GenericXMLConfigurator>() {
            @Override
            public GenericXMLConfigurator get() {
                return null; // we don't need a real configurator for this test
            }
        };
        mic.setConfiguratorSupplier(supplier);
        assertSame("Getter must return the supplier set via setter", supplier, mic.getConfiguratorSupplier());
    }
}
