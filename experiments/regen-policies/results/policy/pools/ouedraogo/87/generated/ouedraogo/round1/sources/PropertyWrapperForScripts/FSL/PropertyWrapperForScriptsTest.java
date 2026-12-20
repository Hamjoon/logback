package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    /**
     * Simple in‑memory implementation of {@link PropertyContainer}
     * used only for the purpose of these unit tests.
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
    }

    @Test
    public void testSetPropertyContainersAndLookupLocal() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("foo", "bar"); // only in local

        // act
        wrapper.setPropertyContainers(local, context);

        // assert
        assertTrue("Key \"foo\" should be defined", wrapper.isDefined("foo"));
        assertFalse("Key \"foo\" should not be null", wrapper.isNull("foo"));
        assertEquals("bar", wrapper.property("foo"));
        assertEquals("bar", wrapper.p("foo"));
    }

    @Test
    public void testLookupFallsBackToContextWhenLocalMissing() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        context.addSubstitutionProperty("baz", "qux"); // only in context

        wrapper.setPropertyContainers(local, context);

        // act & assert
        assertTrue(wrapper.isDefined("baz"));
        assertFalse(wrapper.isNull("baz"));
        assertEquals("qux", wrapper.property("baz"));
        assertEquals("qux", wrapper.p("baz"));
    }

    @Test
    public void testLocalOverridesContextWhenBothContainSameKey() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("shared", "localValue");
        context.addSubstitutionProperty("shared", "contextValue");

        wrapper.setPropertyContainers(local, context);

        // act & assert
        assertTrue(wrapper.isDefined("shared"));
        assertFalse(wrapper.isNull("shared"));
        // local must win
        assertEquals("localValue", wrapper.property("shared"));
    }

    @Test
    public void testIsNullAndIsDefinedWhenKeyMissingEverywhere() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);

        // act & assert
        assertFalse(wrapper.isDefined("absent"));
        assertTrue(wrapper.isNull("absent"));
        assertEquals("", wrapper.property("absent"));
        assertEquals("", wrapper.p("absent"));
    }

    @Test
    public void testNullKeyIsHandledGracefully() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);

        // act & assert
        assertFalse(wrapper.isDefined(null));
        assertTrue(wrapper.isNull(null));
        assertEquals("", wrapper.property(null));
        assertEquals("", wrapper.p(null));
    }

    @Test
    public void testAddingPropertiesAfterSettingContainersIsReflected() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);

        // initially absent
        assertTrue(wrapper.isNull("dynamic"));
        assertEquals("", wrapper.property("dynamic"));

        // add property later
        local.addSubstitutionProperty("dynamic", "nowHere");

        // act & assert
        assertFalse(wrapper.isNull("dynamic"));
        assertTrue(wrapper.isDefined("dynamic"));
        assertEquals("nowHere", wrapper.property("dynamic"));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenLookupYieldsNull() {
        // arrange
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        // both containers contain the key but with null values (simulating a missing entry)
        local.addSubstitutionProperty("emptyKey", null);
        context.addSubstitutionProperty("emptyKey", null);

        wrapper.setPropertyContainers(local, context);

        // act & assert
        assertTrue(wrapper.isNull("emptyKey"));
        assertFalse(wrapper.isDefined("emptyKey"));
        assertEquals("", wrapper.property("emptyKey"));
    }
}
