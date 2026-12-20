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
     * Very small concrete implementation of {@link PropertyContainer} used only for testing.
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

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public methods of PropertyWrapperForScripts
     * --------------------------------------------------------------
     *
     *  public void setPropertyContainers(PropertyContainer local,
     *                                    PropertyContainer context)
     *
     *  public boolean isNull(String k)
     *
     *  public boolean isDefined(String k)
     *
     *  public String p(String k)
     *
     *  public String property(String k)
     *
     * -------------------------------------------------------------- */

    /**
     * Helper that creates a wrapper with two containers already set.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local,
                                                    PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    /* --------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetPropertyContainersAssignsContainers() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // after setting, the wrapper should see properties from both containers
        local.addSubstitutionProperty("localKey", "localValue");
        context.addSubstitutionProperty("ctxKey", "ctxValue");

        assertTrue(wrapper.isDefined("localKey"));
        assertTrue(wrapper.isDefined("ctxKey"));
    }

    @Test
    public void testIsNullWhenPropertyAbsent() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);
        assertTrue(wrapper.isNull("nonExisting"));
    }

    @Test
    public void testIsNullWhenPropertyPresent() {
        PropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("foo", "bar");

        PropertyWrapperForScripts wrapper = createWrapper(local, new SimplePropertyContainer());
        assertFalse(wrapper.isNull("foo"));
    }

    @Test
    public void testIsDefined() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("a", "A");
        context.addSubstitutionProperty("b", "B");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue(wrapper.isDefined("a"));
        assertTrue(wrapper.isDefined("b"));
        assertFalse(wrapper.isDefined("c"));
    }

    @Test
    public void testPropertyReturnsValueOrEmptyString() {
        PropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("present", "value");

        PropertyWrapperForScripts wrapper = createWrapper(local, new SimplePropertyContainer());

        assertEquals("value", wrapper.property("present"));
        assertEquals("", wrapper.property("absent"));
    }

    @Test
    public void testPDelegatesToProperty() {
        PropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("x", "y");

        PropertyWrapperForScripts wrapper = createWrapper(local, new SimplePropertyContainer());

        assertEquals("y", wrapper.p("x"));
        assertEquals("", wrapper.p("missing"));
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testLocalOverridesContext() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        // same key in both containers, different values
        local.addSubstitutionProperty("dup", "localValue");
        context.addSubstitutionProperty("dup", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // According to OptionHelper.propertyLookup the first non‑null value wins,
        // and the implementation checks the first container (local) before the second.
        assertEquals("localValue", wrapper.property("dup"));
        assertTrue(wrapper.isDefined("dup"));
        assertFalse(wrapper.isNull("dup"));
    }

    @Test
    public void testNullKeyHandledGracefully() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // OptionHelper.propertyLookup returns null for a null key – we expect
        // isNull to be true and property/p to return empty string, not NPE.
        assertTrue(wrapper.isNull(null));
        assertTrue(wrapper.isDefined(null) == false);
        assertEquals("", wrapper.property(null));
        assertEquals("", wrapper.p(null));
    }

    @Test
    public void testSetPropertyContainersAcceptsNullContainers() {
        // The class does not guard against null arguments; the test verifies that
        // no NullPointerException is thrown and that subsequent calls behave as if
        // the containers are simply absent.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(null, null);

        // All look‑ups should yield null → isNull true, isDefined false, property empty.
        assertTrue(wrapper.isNull("any"));
        assertFalse(wrapper.isDefined("any"));
        assertEquals("", wrapper.property("any"));
    }

    @Test
    public void testPropertyLookupWhenBothContainersAreNull() {
        // Directly call the wrapper after setPropertyContainers(null, null)
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(null, null);

        // The OptionHelper implementation safely returns null when both containers are null.
        assertTrue(wrapper.isNull("key"));
        assertEquals("", wrapper.property("key"));
    }
}
