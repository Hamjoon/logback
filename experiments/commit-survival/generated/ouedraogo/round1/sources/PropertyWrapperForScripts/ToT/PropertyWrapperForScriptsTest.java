package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyWrapperForScriptsTest {

    /**
     * Simple concrete implementation of {@link PropertyContainer} used only for testing.
     */
    private static class SimplePropertyContainer implements PropertyContainer {

        private final Map<String, String> map = new HashMap<>();

        SimplePropertyContainer() { }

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
            return new HashMap<>(map);
        }

        void setProperty(String key, String value) {
            map.put(key, value);
        }
    }

    /**
     * Helper creates a {@link PropertyWrapperForScripts} with the given local and context containers.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    @Test
    public void testSetPropertyContainers_and_isDefined_isNull_basic() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.setProperty("localKey", "localValue");
        context.setProperty("contextKey", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // key present only in local
        assertTrue("localKey should be defined", wrapper.isDefined("localKey"));
        assertFalse("localKey should not be null", wrapper.isNull("localKey"));
        assertEquals("localValue", wrapper.property("localKey"));

        // key present only in context
        assertTrue("contextKey should be defined", wrapper.isDefined("contextKey"));
        assertFalse("contextKey should not be null", wrapper.isNull("contextKey"));
        assertEquals("contextValue", wrapper.property("contextKey"));

        // absent key
        assertFalse("missingKey should not be defined", wrapper.isDefined("missingKey"));
        assertTrue("missingKey should be null", wrapper.isNull("missingKey"));
        assertEquals("", wrapper.property("missingKey"));
    }

    @Test
    public void testLocalOverridesContext() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // same key in both containers, different values
        local.setProperty("sharedKey", "localOnly");
        context.setProperty("sharedKey", "contextOnly");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // According to OptionHelper.propertyLookup the first non‑null value wins,
        // therefore the local container should win.
        assertTrue(wrapper.isDefined("sharedKey"));
        assertEquals("localOnly", wrapper.property("sharedKey"));
    }

    @Test
    public void testPMethod_isJustADelegate() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.setProperty("alpha", "A");
        context.setProperty("beta", "B");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // p() should behave exactly like property()
        assertEquals(wrapper.property("alpha"), wrapper.p("alpha"));
        assertEquals(wrapper.property("beta"), wrapper.p("beta"));
        assertEquals(wrapper.property("nonexistent"), wrapper.p("nonexistent"));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenNotFound() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // key does not exist anywhere
        assertEquals("", wrapper.property("unknown"));
    }

    @Test
    public void testNullKeyBehaviour() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // Even though we never store a null key, we pass null to the wrapper
        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // OptionHelper.propertyLookup returns null for a null key, so:
        assertTrue("null key should be considered null", wrapper.isNull(null));
        assertFalse("null key should not be considered defined", wrapper.isDefined(null));
        assertEquals("property(null) should return empty string", "", wrapper.property(null));
        assertEquals("p(null) should return empty string", "", wrapper.p(null));
    }
}
