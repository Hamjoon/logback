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
     * Simple concrete {@link PropertyContainer} used in the tests.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            // defensive copy – the container must not be affected by external modifications
            this.map = new HashMap<>(map);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(map));
        }
    }

    @Test
    public void testSetPropertyContainersAndBasicLookup() {
        // local container has one property, context container has another
        SimplePropertyContainer local = new SimplePropertyContainer(
                Collections.singletonMap("localKey", "localValue"));
        SimplePropertyContainer context = new SimplePropertyContainer(
                Collections.singletonMap("ctxKey", "ctxValue"));

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // property defined in local
        assertTrue("localKey should be defined", wrapper.isDefined("localKey"));
        assertFalse("localKey should not be null", wrapper.isNull("localKey"));
        assertEquals("localValue", wrapper.property("localKey"));
        assertEquals("localValue", wrapper.p("localKey")); // p() delegates to property()

        // property defined only in context
        assertTrue("ctxKey should be defined", wrapper.isDefined("ctxKey"));
        assertFalse("ctxKey should not be null", wrapper.isNull("ctxKey"));
        assertEquals("ctxValue", wrapper.property("ctxKey"));

        // missing property
        assertFalse("missing should not be defined", wrapper.isDefined("missing"));
        assertTrue("missing should be null", wrapper.isNull("missing"));
        assertEquals("", wrapper.property("missing"));
    }

    @Test
    public void testLocalOverridesContext() {
        // Same key present in both containers with different values
        SimplePropertyContainer local = new SimplePropertyContainer(
                Collections.singletonMap("shared", "localFirst"));
        SimplePropertyContainer context = new SimplePropertyContainer(
                Collections.singletonMap("shared", "contextSecond"));

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // The value from the local container must win
        assertEquals("localFirst", wrapper.property("shared"));
        assertTrue(wrapper.isDefined("shared"));
        assertFalse(wrapper.isNull("shared"));
    }

    @Test
    public void testNullKeyHandling() {
        SimplePropertyContainer local = new SimplePropertyContainer(
                Collections.singletonMap("someKey", "someValue"));
        SimplePropertyContainer context = new SimplePropertyContainer(
                Collections.emptyMap());

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // According to OptionHelper.propertyLookup, a null key yields null
        assertTrue("null key should be considered null", wrapper.isNull(null));
        assertFalse("null key should not be considered defined", wrapper.isDefined(null));
        assertEquals("property(null) must return empty string", "", wrapper.property(null));
    }

    @Test
    public void testEmptyStringValueIsNotNull() {
        SimplePropertyContainer local = new SimplePropertyContainer(
                Collections.singletonMap("empty", ""));
        SimplePropertyContainer context = new SimplePropertyContainer(
                Collections.emptyMap());

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // The key exists but its value is an empty string – not null
        assertFalse("empty string value should not be null", wrapper.isNull("empty"));
        assertTrue("empty string value should be defined", wrapper.isDefined("empty"));
        assertEquals("property should return the empty string as‑is", "", wrapper.property("empty"));
    }

    @Test
    public void testNullLocalContainerOnlyContextIsUsed() {
        // local container is null, context contains a property
        SimplePropertyContainer context = new SimplePropertyContainer(
                Collections.singletonMap("onlyInContext", "ctxVal"));

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(null, context);

        assertTrue(wrapper.isDefined("onlyInContext"));
        assertEquals("ctxVal", wrapper.property("onlyInContext"));
        assertFalse(wrapper.isNull("onlyInContext"));
    }

    @Test
    public void testBothContainersNullTreatsAllKeysAsMissing() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(null, null);

        assertFalse("no key should be defined when both containers are null", wrapper.isDefined("any"));
        assertTrue("no key should be null when both containers are null", wrapper.isNull("any"));
        assertEquals("property should return empty string when no containers are present", "", wrapper.property("any"));
    }
}
