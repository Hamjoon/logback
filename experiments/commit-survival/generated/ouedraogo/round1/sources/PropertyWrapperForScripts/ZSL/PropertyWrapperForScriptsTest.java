package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyWrapperForScripts}.
 *
 * The tests use a tiny concrete {@link PropertyContainer} implementation
 * ( {@code SimplePropertyContainer}) that stores properties in a {@link HashMap}.
 * This allows us to exercise the real {@link OptionHelper#propertyLookup(String, PropertyContainer, PropertyContainer)}
 * logic without any mocking or subclassing of library classes.
 */
public class PropertyWrapperForScriptsTest {

    /**
     * Minimal {@link PropertyContainer} implementation used only for testing.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        SimplePropertyContainer() {
        }

        SimplePropertyContainer(Map<String, String> initial) {
            if (initial != null) {
                map.putAll(initial);
            }
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(map));
        }

        void put(String key, String value) {
            map.put(key, value);
        }
    }

    /**
     * Helper to create a {@link PropertyWrapperForScripts} instance with the
     * supplied local and context containers.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    @Test
    public void testSetPropertyContainers_StoresContainersCorrectly() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The only way to verify that the containers are stored is to call a method that uses them.
        // The key is absent in both containers → isDefined should be false.
        assertFalse(wrapper.isDefined("anyKey"));
    }

    @Test
    public void testIsNull_ReturnsTrueWhenKeyIsAbsentInBothContainers() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Key not present anywhere should be considered null", wrapper.isNull("missing"));
    }

    @Test
    public void testIsNull_ReturnsFalseWhenKeyExistsInLocalContainer() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.put("present", "value");
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertFalse("Key present in local container must not be null", wrapper.isNull("present"));
    }

    @Test
    public void testIsDefined_ReturnsTrueWhenKeyExistsInContextOnly() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();
        context.put("onlyInContext", "ctxValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertTrue("Key present only in context container must be defined", wrapper.isDefined("onlyInContext"));
    }

    @Test
    public void testProperty_ReturnsValueFromLocalContainer() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.put("key", "localValue");
        SimplePropertyContainer context = new SimplePropertyContainer();
        context.put("key", "contextValue"); // should be ignored because local wins

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertEquals("localValue", wrapper.property("key"));
    }

    @Test
    public void testProperty_ReturnsValueFromContextWhenLocalIsEmpty() {
        SimplePropertyContainer local = new SimplePropertyContainer(); // no entry for "key"
        SimplePropertyContainer context = new SimplePropertyContainer();
        context.put("key", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertEquals("contextValue", wrapper.property("key"));
    }

    @Test
    public void testProperty_ReturnsEmptyStringWhenKeyIsUndefined() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertEquals("Undefined key must yield empty string", "", wrapper.property("nonexistent"));
    }

    @Test
    public void testP_MethodIsAliasForProperty() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.put("alpha", "A");
        SimplePropertyContainer context = new SimplePropertyContainer();
        context.put("beta", "B");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // p delegates to property, so both must give identical results
        assertEquals(wrapper.property("alpha"), wrapper.p("alpha"));
        assertEquals(wrapper.property("beta"), wrapper.p("beta"));
        assertEquals(wrapper.property("unknown"), wrapper.p("unknown"));
    }

    @Test
    public void testBehaviorWhenBothContainersAreNull() {
        // According to OptionHelper.propertyLookup, passing null containers is allowed.
        PropertyWrapperForScripts wrapper = createWrapper(null, null);

        // Any key lookup should behave as if the property does not exist.
        assertTrue(wrapper.isNull("any"));
        assertFalse(wrapper.isDefined("any"));
        assertEquals("", wrapper.property("any"));
        assertEquals("", wrapper.p("any"));
    }

    @Test
    public void testIsNull_WithNullKey() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // OptionHelper.propertyLookup returns null when the key itself is null.
        assertTrue("Null key must be considered null", wrapper.isNull(null));
        assertFalse("Null key must be considered not defined", wrapper.isDefined(null));
        assertEquals("Null key must return empty string", "", wrapper.property(null));
    }
}
