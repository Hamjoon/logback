package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    /** Simple concrete implementation of {@link PropertyContainer} used in the tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        SimplePropertyContainer(Map<String, String> init) {
            if (init != null) {
                map.putAll(init);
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
    }

    /** Helper to create a PropertyWrapperForScripts instance with given containers. */
    private PropertyWrapperForScripts createWrapper(Map<String, String> localMap,
                                                    Map<String, String> contextMap) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        PropertyContainer local = new SimplePropertyContainer(localMap);
        PropertyContainer context = new SimplePropertyContainer(contextMap);
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testLocalContainerTakesPrecedence() {
        Map<String, String> local = new HashMap<>();
        local.put("key", "localValue");
        Map<String, String> context = new HashMap<>();
        context.put("key", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Key should be defined", wrapper.isDefined("key"));
        assertFalse("Key should not be null", wrapper.isNull("key"));
        assertEquals("localValue", wrapper.property("key"));
        assertEquals("localValue", wrapper.p("key"));
    }

    @Test
    public void testContextUsedWhenLocalMissing() {
        Map<String, String> local = new HashMap<>();
        Map<String, String> context = new HashMap<>();
        context.put("onlyInContext", "ctxVal");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue(wrapper.isDefined("onlyInContext"));
        assertFalse(wrapper.isNull("onlyInContext"));
        assertEquals("ctxVal", wrapper.property("onlyInContext"));
    }

    @Test
    public void testUndefinedKeyReturnsEmptyString() {
        PropertyWrapperForScripts wrapper = createWrapper(null, null);

        assertFalse(wrapper.isDefined("missing"));
        assertTrue(wrapper.isNull("missing"));
        assertEquals("", wrapper.property("missing"));
        assertEquals("", wrapper.p("missing"));
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests
    // ----------------------------------------------------------------------

    @Test
    public void testNullKeyHandledGracefully() {
        PropertyWrapperForScripts wrapper = createWrapper(null, null);

        // According to OptionHelper.propertyLookup, a null key yields null.
        assertTrue(wrapper.isNull(null));
        assertFalse(wrapper.isDefined(null));
        assertEquals("", wrapper.property(null));
    }

    @Test
    public void testEmptyStringKeyHandledGracefully() {
        Map<String, String> local = new HashMap<>();
        local.put("", "emptyKeyValue");
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertTrue(wrapper.isDefined(""));
        assertFalse(wrapper.isNull(""));
        assertEquals("emptyKeyValue", wrapper.property(""));
    }

    @Test
    public void testSetPropertyContainersUpdatesInternalState() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Initially containers are null → any lookup returns null.
        assertTrue(wrapper.isNull("any"));
        assertEquals("", wrapper.property("any"));

        // Set first pair of containers.
        wrapper.setPropertyContainers(
                new SimplePropertyContainer(Map.of("k1", "v1")),
                new SimplePropertyContainer(Map.of("k2", "v2")));

        assertEquals("v1", wrapper.property("k1"));
        assertEquals("v2", wrapper.property("k2"));
        assertEquals("", wrapper.property("k3"));

        // Change containers to new instances.
        wrapper.setPropertyContainers(
                new SimplePropertyContainer(Map.of("k3", "v3")),
                new SimplePropertyContainer(Map.of("k4", "v4")));

        assertEquals("v3", wrapper.property("k3"));
        assertEquals("v4", wrapper.property("k4"));
        assertEquals("", wrapper.property("k1"));
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks for the public alias method `p`
    // ----------------------------------------------------------------------

    @Test
    public void testAliasMethodPBehavesExactlyLikeProperty() {
        Map<String, String> local = Map.of("alpha", "A");
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertEquals(wrapper.property("alpha"), wrapper.p("alpha"));
        assertEquals(wrapper.property("beta"), wrapper.p("beta")); // both should be ""
    }
}
