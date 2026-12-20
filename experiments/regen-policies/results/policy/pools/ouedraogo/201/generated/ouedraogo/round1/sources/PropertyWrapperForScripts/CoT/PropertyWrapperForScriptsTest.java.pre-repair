package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    /**
     * Simple concrete implementation of {@link PropertyContainer} used only for testing.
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

        // default method addSubstitutionProperties(Properties) is already provided by the interface
    }

    /**
     * Helper to create a PropertyWrapperForScripts instance with the given local and context containers.
     */
    private PropertyWrapperForScripts createWrapper(Map<String, String> localProps, Map<String, String> contextProps) {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        localProps.forEach(local::addSubstitutionProperty);
        contextProps.forEach(context::addSubstitutionProperty);

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // 1. List of public methods (extracted from the class under test)
    // -------------------------------------------------------------------------
    // public void setPropertyContainers(PropertyContainer local, PropertyContainer context)
    // public boolean isNull(String k)
    // public boolean isDefined(String k)
    // public String p(String k)
    // public String property(String k)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetPropertyContainers_assignsContainers() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("key", "localValue");
        context.addSubstitutionProperty("key", "contextValue");

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // The wrapper should now resolve the key from the *local* container (precedence rule)
        assertEquals("localValue", wrapper.property("key"));
    }

    @Test
    public void testIsNull_returnsTrueWhenKeyMissingInBothContainers() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        assertTrue("Key should be reported as null when absent", wrapper.isNull("missingKey"));
    }

    @Test
    public void testIsNull_returnsFalseWhenKeyExistsInLocal() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("present", "value"),
                Collections.emptyMap()
        );

        assertFalse("Key present in local container must not be null", wrapper.isNull("present"));
    }

    @Test
    public void testIsNull_returnsFalseWhenKeyExistsOnlyInContext() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.emptyMap(),
                Collections.singletonMap("present", "value")
        );

        assertFalse("Key present in context container must not be null", wrapper.isNull("present"));
    }

    @Test
    public void testIsDefined_isOppositeOfIsNull() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("a", "1"),
                Collections.singletonMap("b", "2")
        );

        assertTrue(wrapper.isDefined("a"));
        assertTrue(wrapper.isDefined("b"));
        assertFalse(wrapper.isDefined("c"));
    }

    @Test
    public void testProperty_returnsValueWhenDefined() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("k1", "v1"),
                Collections.singletonMap("k2", "v2")
        );

        assertEquals("v1", wrapper.property("k1"));
        assertEquals("v2", wrapper.property("k2"));
    }

    @Test
    public void testProperty_returnsEmptyStringWhenUndefined() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        assertEquals("", wrapper.property("unknown"));
    }

    @Test
    public void testP_delegatesToProperty() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("key", "value"),
                Collections.emptyMap()
        );

        assertEquals(wrapper.property("key"), wrapper.p("key"));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception‑handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testLookupWithNullKey_returnsNullAndIsHandledGracefully() {
        // OptionHelper.propertyLookup treats a null key as a lookup that yields null.
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("some", "value"),
                Collections.emptyMap()
        );

        // No NullPointerException should be thrown; isNull should be true.
        assertTrue(wrapper.isNull(null));
        assertFalse(wrapper.isDefined(null));
        assertEquals("", wrapper.property(null));
    }

    @Test
    public void testEmptyStringKey_isTreatedLikeAnyOtherKey() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("", "emptyKeyValue"),
                Collections.emptyMap()
        );

        assertFalse(wrapper.isNull(""));
        assertTrue(wrapper.isDefined(""));
        assertEquals("emptyKeyValue", wrapper.property(""));
    }

    @Test
    public void testLocalOverridesContextWhenBothContainSameKey() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("dup", "localValue"),
                Collections.singletonMap("dup", "contextValue")
        );

        // According to OptionHelper.propertyLookup precedence, local wins.
        assertEquals("localValue", wrapper.property("dup"));
        assertFalse(wrapper.isNull("dup"));
        assertTrue(wrapper.isDefined("dup"));
    }

    @Test
    public void testMultiplePropertiesDoNotInterfere() {
        PropertyWrapperForScripts wrapper = createWrapper(
                Collections.singletonMap("a", "A"),
                Collections.singletonMap("b", "B")
        );

        assertEquals("A", wrapper.property("a"));
        assertEquals("B", wrapper.property("b"));
        assertEquals("", wrapper.property("c")); // not defined
    }

    // -------------------------------------------------------------------------
    // 4. Verification that the wrapper does not expose internal state accidentally
    // -------------------------------------------------------------------------

    @Test
    public void testPropertyDoesNotModifyContainers() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("k", "v");
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // Call property – it must be a pure read operation.
        wrapper.property("k");

        // Verify containers are unchanged.
        assertEquals("v", local.getProperty("k"));
        assertNull(context.getProperty("k"));
    }
}
