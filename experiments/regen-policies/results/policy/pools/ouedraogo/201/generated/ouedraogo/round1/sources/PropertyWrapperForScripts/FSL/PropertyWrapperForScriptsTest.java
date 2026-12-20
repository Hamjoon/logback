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
     * Simple in‑memory {@link PropertyContainer} implementation used only for the
     * purpose of these unit tests. It stores properties in a {@link HashMap}
     * and implements the three abstract methods of the interface.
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

        // The default method {@code addSubstitutionProperties(Properties)} is
        // already provided by the interface – we keep the default behaviour.
    }

    /**
     * Helper that creates a {@link PropertyWrapperForScripts} instance with the
     * supplied local and context containers already injected via
     * {@code setPropertyContainers}.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    @Test
    public void testSetPropertyContainers_AndLookupPrecedence() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("key", "localValue");
        context.addSubstitutionProperty("key", "contextValue");
        context.addSubstitutionProperty("onlyInContext", "cValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // Local container wins over context container
        assertEquals("localValue", wrapper.property("key"));
        assertEquals("localValue", wrapper.p("key")); // p() delegates to property()

        // When the key is absent from local, the context value is used
        assertEquals("cValue", wrapper.property("onlyInContext"));
        assertTrue(wrapper.isDefined("onlyInContext"));
        assertFalse(wrapper.isNull("onlyInContext"));
    }

    @Test
    public void testIsNullAndIsDefined_WithMissingKey() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // No property has been defined in either container
        assertTrue(wrapper.isNull("missing"));
        assertFalse(wrapper.isDefined("missing"));
        assertEquals("", wrapper.property("missing"));
    }

    @Test
    public void testIsNullAndIsDefined_WithNullContainers() {
        // Both containers are null – OptionHelper.propertyLookup should handle it
        PropertyWrapperForScripts wrapper = createWrapper(null, null);

        assertTrue(wrapper.isNull("anyKey"));
        assertFalse(wrapper.isDefined("anyKey"));
        assertEquals("", wrapper.property("anyKey"));
    }

    @Test
    public void testProperty_ReturnsEmptyStringWhenUndefined() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        // Explicitly verify that the method never returns null
        assertEquals("", wrapper.property("undef"));
        assertEquals("", wrapper.p("undef"));
    }

    @Test
    public void testProperty_EmptyStringValueIsReturnedAsIs() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("empty", ""); // empty string is a legitimate value

        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        // The property exists (isDefined) but its value is the empty string
        assertTrue(wrapper.isDefined("empty"));
        assertFalse(wrapper.isNull("empty"));
        assertEquals("", wrapper.property("empty"));
    }

    @Test
    public void testMixedLocalAndContextScenarios() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // Local contains two keys, context contains one overlapping and one distinct
        local.addSubstitutionProperty("a", "A_local");
        local.addSubstitutionProperty("b", "B_local");
        context.addSubstitutionProperty("b", "B_context");
        context.addSubstitutionProperty("c", "C_context");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // a -> only in local
        assertEquals("A_local", wrapper.property("a"));
        assertTrue(wrapper.isDefined("a"));
        assertFalse(wrapper.isNull("a"));

        // b -> defined in both, local should win
        assertEquals("B_local", wrapper.property("b"));
        assertTrue(wrapper.isDefined("b"));
        assertFalse(wrapper.isNull("b"));

        // c -> only in context
        assertEquals("C_context", wrapper.property("c"));
        assertTrue(wrapper.isDefined("c"));
        assertFalse(wrapper.isNull("c"));

        // d -> nowhere
        assertEquals("", wrapper.property("d"));
        assertFalse(wrapper.isDefined("d"));
        assertTrue(wrapper.isNull("d"));
    }
}
