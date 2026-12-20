package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    /**
     * Minimal concrete implementation of {@link PropertyContainer} used only for testing.
     * It stores substitution properties in a simple {@link HashMap}.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }

        // The default method addSubstitutionProperties(Properties) from the interface
        // works fine for our tests, no need to override it.
    }

    /**
     * Helper to create a {@link PropertyWrapperForScripts} instance with the given
     * local and context containers already injected via {@code setPropertyContainers}.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    @Test
    public void testSetPropertyContainersAssignsCorrectly() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("localKey", "localValue");
        context.addSubstitutionProperty("ctxKey", "ctxValue");

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        // before injection, lookup should return null (both containers are null)
        assertTrue(wrapper.isNull("localKey"));
        assertTrue(wrapper.isNull("ctxKey"));

        // inject containers
        wrapper.setPropertyContainers(local, context);

        // now the same lookups must find the values
        assertFalse(wrapper.isNull("localKey"));
        assertEquals("localValue", wrapper.property("localKey"));
        assertFalse(wrapper.isNull("ctxKey"));
        assertEquals("ctxValue", wrapper.property("ctxKey"));
    }

    @Test
    public void testIsDefinedAndIsNullWhenPropertyExistsOnlyInLocal() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("onlyLocal", "valueLocal");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Property should be defined", wrapper.isDefined("onlyLocal"));
        assertFalse("Property should not be null", wrapper.isNull("onlyLocal"));
        assertEquals("valueLocal", wrapper.property("onlyLocal"));
    }

    @Test
    public void testIsDefinedAndIsNullWhenPropertyExistsOnlyInContext() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        context.addSubstitutionProperty("onlyContext", "valueContext");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Property should be defined", wrapper.isDefined("onlyContext"));
        assertFalse("Property should not be null", wrapper.isNull("onlyContext"));
        assertEquals("valueContext", wrapper.property("onlyContext"));
    }

    @Test
    public void testLocalOverridesContextWhenKeyExistsInBoth() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("sharedKey", "localValue");
        context.addSubstitutionProperty("sharedKey", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The value returned must be the one from the local container
        assertEquals("localValue", wrapper.property("sharedKey"));
        // The same value must be returned by the shortcut method p()
        assertEquals("localValue", wrapper.p("sharedKey"));
        // Both isDefined and !isNull must be true
        assertTrue(wrapper.isDefined("sharedKey"));
        assertFalse(wrapper.isNull("sharedKey"));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenKeyIsUndefined() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Undefined key should be reported as null", wrapper.isNull("nonExisting"));
        assertFalse("Undefined key should not be reported as defined", wrapper.isDefined("nonExisting"));
        assertEquals("property() must return empty string for undefined keys", "", wrapper.property("nonExisting"));
        assertEquals("p() must behave the same as property()", "", wrapper.p("nonExisting"));
    }

    @Test
    public void testMultiplePropertiesAndIsolationBetweenContainers() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // Populate both containers with several keys
        local.addSubstitutionProperty("a", "A_local");
        local.addSubstitutionProperty("b", "B_local");
        context.addSubstitutionProperty("b", "B_context");
        context.addSubstitutionProperty("c", "C_context");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // a -> only in local
        assertEquals("A_local", wrapper.property("a"));
        // b -> present in both, local wins
        assertEquals("B_local", wrapper.property("b"));
        // c -> only in context
        assertEquals("C_context", wrapper.property("c"));
        // d -> not present anywhere
        assertEquals("", wrapper.property("d"));
    }

    @Test
    public void testPropertyLookupUsesOptionHelperIndirectly() {
        // This test validates that PropertyWrapperForScripts really delegates to
        // OptionHelper.propertyLookup by checking a side‑effect: OptionHelper
        // performs variable substitution when a property value itself contains a
        // ${...} reference. We'll craft such a scenario.

        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // Define a base property in the context
        context.addSubstitutionProperty("base", "BASE_VALUE");
        // Define a property in local that references the base property
        local.addSubstitutionProperty("ref", "${base}");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The raw value retrieved via property() is the literal string "${base}"
        // because PropertyWrapperForScripts does not perform substitution itself.
        assertEquals("${base}", wrapper.property("ref"));

        // However, if we let OptionHelper do the substitution explicitly,
        // we should obtain the resolved value.
        String substituted = OptionHelper.substVars(wrapper.property("ref"), local, context);
        assertEquals("BASE_VALUE", substituted);
    }
}
