package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    /**
     * Simple concrete implementation of {@link PropertyContainer} used only for testing.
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
     * Helper to create a PropertyWrapperForScripts with supplied containers.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetPropertyContainers_andLocalOverridesContext() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.put("key", "localValue");
        context.put("key", "contextValue");
        context.put("onlyInContext", "ctxOnly");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // key exists in both – local should win
        assertTrue(wrapper.isDefined("key"));
        assertEquals("localValue", wrapper.property("key"));
        assertEquals("localValue", wrapper.p("key"));

        // key exists only in context – should be visible
        assertTrue(wrapper.isDefined("onlyInContext"));
        assertEquals("ctxOnly", wrapper.property("onlyInContext"));
    }

    @Test
    public void testIsNullWhenKeyMissing() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue(wrapper.isNull("nonExisting"));
        assertFalse(wrapper.isDefined("nonExisting"));
        assertEquals("", wrapper.property("nonExisting"));
    }

    @Test
    public void testIsDefinedWhenKeyExistsInContextOnly() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();
        context.put("cKey", "cValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue(wrapper.isDefined("cKey"));
        assertFalse(wrapper.isNull("cKey"));
        assertEquals("cValue", wrapper.property("cKey"));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenMissing() {
        PropertyWrapperForScripts wrapper = createWrapper(null, null);
        assertEquals("", wrapper.property("missing"));
        assertEquals("", wrapper.p("missing"));
    }

    @Test
    public void testPMethodDelegatesToProperty() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.put("someKey", "someValue");
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertEquals(wrapper.property("someKey"), wrapper.p("someKey"));
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNullContainersBehaviour() {
        // Both containers are null – all look‑ups should behave as if the key is absent
        PropertyWrapperForScripts wrapper = createWrapper(null, null);
        assertTrue(wrapper.isNull("anyKey"));
        assertFalse(wrapper.isDefined("anyKey"));
        assertEquals("", wrapper.property("anyKey"));
    }

    @Test
    public void testNullKeyBehaviour() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // According to OptionHelper.propertyLookup, a null key results in null return.
        assertTrue(wrapper.isNull(null));
        assertFalse(wrapper.isDefined(null));
        assertEquals("", wrapper.property(null));
    }

    @Test
    public void testEmptyStringKeyBehaviour() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.put("", "emptyKeyValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertFalse(wrapper.isNull(""));
        assertTrue(wrapper.isDefined(""));
        assertEquals("emptyKeyValue", wrapper.property(""));
    }

    @Test
    public void testKeyWithNullValueInContainer() {
        // Simulate a container that returns null for a key (explicit null value)
        SimplePropertyContainer local = new SimplePropertyContainer() {
            @Override
            public String getProperty(String key) {
                // Return null explicitly even if the map contains the key
                return null;
            }

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                return Collections.emptyMap();
            }
        };
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        // Even though the key exists conceptually, the lookup yields null
        assertTrue(wrapper.isNull("anyKey"));
        assertFalse(wrapper.isDefined("anyKey"));
        assertEquals("", wrapper.property("anyKey"));
    }
}
