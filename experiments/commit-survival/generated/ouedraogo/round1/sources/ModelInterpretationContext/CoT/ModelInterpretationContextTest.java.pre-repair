package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContextTest {

    private Context mockContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        // Minimal mock of Context – only the methods used by ModelInterpretationContext are stubbed.
        mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty(Mockito.anyString())).thenReturn(null);
        mic = new ModelInterpretationContext(mockContext);
    }

    // -------------------------------------------------------------------------
    // Public constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorWithContextOnly() {
        ModelInterpretationContext local = new ModelInterpretationContext(mockContext);
        assertNotNull(local);
        assertSame(mockContext, local.getContext());
        assertTrue(local.isObjectStackEmpty());
        assertTrue(local.isModelStackEmpty());
    }

    @Test
    public void testConstructorWithContextAndHint() {
        Object hint = new Object();
        ModelInterpretationContext local = new ModelInterpretationContext(mockContext, hint);
        assertEquals(hint, local.getConfiguratorHint());
    }

    @Test
    public void testCopyConstructorCopiesMapsAndRegistry() {
        mic.addImport("List", "java.util.List");
        mic.addSubstitutionProperty("key", "value");
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        assertEquals("java.util.List", copy.getImport("List"));
        assertEquals("value", copy.getProperty("key"));
        // ensure the registry was duplicated (no exception means success)
        assertNotNull(copy.getDefaultNestedComponentRegistry());
    }

    // -------------------------------------------------------------------------
    // Object map & appender bags
    // -------------------------------------------------------------------------

    @Test
    public void testCreateAppenderBagsCreatesTwoEntries() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));
        assertTrue(map.get(JoranConstants.APPENDER_BAG) instanceof Map);
        assertTrue(map.get(JoranConstants.APPENDER_REF_BAG) instanceof Map);
    }

    // -------------------------------------------------------------------------
    // Top model getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void testTopModelGetterSetter() {
        Model model = new Model();
        mic.setTopModel(model);
        assertSame(model, mic.getTopModel());
    }

    // -------------------------------------------------------------------------
    // Model stack operations
    // -------------------------------------------------------------------------

    @Test
    public void testModelStackPushPeekPop() {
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

    // -------------------------------------------------------------------------
    // Object stack operations
    // -------------------------------------------------------------------------

    @Test
    public void testObjectStackPushPeekPop() {
        String o1 = "first";
        Integer o2 = 42;
        mic.pushObject(o1);
        mic.pushObject(o2);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(o2, mic.peekObject());
        assertEquals(o2, mic.popObject());
        assertEquals(o1, mic.peekObject());
        assertEquals(o1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testGetObjectByIndex() {
        String a = "a";
        String b = "b";
        mic.pushObject(a);
        mic.pushObject(b);
        assertEquals(a, mic.getObject(0));
        assertEquals(b, mic.getObject(1));
    }

    // -------------------------------------------------------------------------
    // Configurator hint
    // -------------------------------------------------------------------------

    @Test
    public void testConfiguratorHintGetterSetter() {
        Object hint = "myHint";
        mic.setConfiguratorHint(hint);
        assertEquals(hint, mic.getConfiguratorHint());
    }

    // -------------------------------------------------------------------------
    // BeanDescriptionCache accessor
    // -------------------------------------------------------------------------

    @Test
    public void testGetBeanDescriptionCache() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache);
        assertSame(mockContext, cache.getContext());
    }

    // -------------------------------------------------------------------------
    // Variable substitution (subst)
    // -------------------------------------------------------------------------

    @Test
    public void testSubstNullInputReturnsNull() {
        assertNull(mic.subst(null));
    }

    @Test
    public void testSubstPerformsVariableSubstitution() {
        // Prepare context to return a value for key "name"
        Mockito.when(mockContext.getProperty("name")).thenReturn("Logback");
        String input = "Hello ${name}";
        String result = mic.subst(input);
        assertEquals("Hello Logback", result);
    }

    @Test
    public void testSubstWhenOptionHelperThrowsReturnsOriginal() {
        // Force OptionHelper.substVars to throw by passing an invalid variable syntax
        String badRef = "${unclosed";
        // OptionHelper will throw ScanException – the method should catch it and return the original string
        String result = mic.subst(badRef);
        assertEquals(badRef, result);
    }

    // -------------------------------------------------------------------------
    // Substitution property handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddSubstitutionPropertyNormal() {
        mic.addSubstitutionProperty("key", "  value  ");
        assertEquals("value", mic.getProperty("key"));
    }

    @Test
    public void testAddSubstitutionPropertyIgnoresNulls() {
        mic.addSubstitutionProperty(null, "value");
        mic.addSubstitutionProperty("key", null);
        assertNull(mic.getProperty("key"));
    }

    @Test
    public void testAddSubstitutionPropertiesWithNullDoesNothing() {
        Properties props = new Properties();
        props.setProperty("a", "1");
        mic.addSubstitutionProperties(null); // should be a no‑op
        assertNull(mic.getProperty("a"));
    }

    @Test
    public void testAddSubstitutionPropertiesCopiesAll() {
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", " v2 ");
        mic.addSubstitutionProperties(props);
        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
    }

    // -------------------------------------------------------------------------
    // DefaultNestedComponentRegistry getter
    // -------------------------------------------------------------------------

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
    }

    // -------------------------------------------------------------------------
    // Dependency handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndRetrieveDependencyDefinitions() {
        Model depender = new Model();
        DependencyDefinition dd1 = new DependencyDefinition(depender, "dep1");
        DependencyDefinition dd2 = new DependencyDefinition(depender, "dep2");
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertThat(list, hasSize(2));
        assertThat(list, containsInAnyOrder(dd1, dd2));
    }

    @Test
    public void testGetDependeeNamesForModel() {
        Model m = new Model();
        DependencyDefinition dd1 = new DependencyDefinition(m, "first");
        DependencyDefinition dd2 = new DependencyDefinition(m, "second");
        DependencyDefinition ddOther = new DependencyDefinition(new Model(), "other");
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(ddOther);
        List<String> dependees = mic.getDependeeNamesForModel(m);
        assertThat(dependees, containsInAnyOrder("first", "second"));
    }

    @Test
    public void testHasDependersTrueAndFalse() {
        Model m = new Model();
        DependencyDefinition dd = new DependencyDefinition(m, "target");
        mic.addDependencyDefinition(dd);
        assertTrue(mic.hasDependers("target"));
        assertFalse(mic.hasDependers("nonexistent"));
    }

    @Test
    public void testHasDependersWithNullOrEmptyStringDoesNotThrow() {
        // The method creates an IllegalArgumentException internally but does not throw it.
        // It should simply return false.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testMarkStartOfNamedDependeeAndCheck() {
        mic.markStartOfNamedDependee("myDep");
        assertTrue(mic.isNamedDependeeStarted("myDep"));
        assertFalse(mic.isNamedDependeeStarted("other"));
    }

    // -------------------------------------------------------------------------
    // Property handling (overriding Context)
    // -------------------------------------------------------------------------

    @Test
    public void testGetPropertyPrefersLocalMapOverContext() {
        mic.addSubstitutionProperty("localKey", "localValue");
        Mockito.when(mockContext.getProperty("localKey")).thenReturn("contextValue");
        assertEquals("localValue", mic.getProperty("localKey"));
    }

    @Test
    public void testGetPropertyDelegatesToContextWhenNotInLocalMap() {
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");
        assertEquals("ctxValue", mic.getProperty("ctxKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        mic.addSubstitutionProperty("k", "v");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals("v", copy.get("k"));
        copy.put("k", "changed");
        // original map must stay unchanged
        assertEquals("v", mic.getProperty("k"));
    }

    // -------------------------------------------------------------------------
    // Import handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddImportAndGetImport() {
        mic.addImport("List", "java.util.List");
        assertEquals("java.util.List", mic.getImport("List"));
    }

    @Test
    public void testGetImportUnknownStemReturnsStem() {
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
        copy.put("Map", "changed");
        // original map unchanged
        assertEquals("java.util.Map", mic.getImport("Map"));
    }
}
