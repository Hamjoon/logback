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
     * Minimal concrete implementation of {@link PropertyContainer} for testing purposes.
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

    /**
     * Helper creates a {@link PropertyWrapperForScripts} with the supplied local
     * and context containers already injected.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    @Test
    public void testIsNullAndIsDefinedWhenKeyMissing() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // key is absent everywhere
        assertTrue("Missing key should be reported as null", wrapper.isNull("missingKey"));
        assertFalse("Missing key should not be reported as defined", wrapper.isDefined("missingKey"));
    }

    @Test
    public void testIsNullAndIsDefinedWhenKeyPresentInLocal() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("myKey", "localValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertFalse("Key present in local must not be null", wrapper.isNull("myKey"));
        assertTrue("Key present in local must be defined", wrapper.isDefined("myKey"));
    }

    @Test
    public void testIsNullAndIsDefinedWhenKeyPresentInContextOnly() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        context.addSubstitutionProperty("ctxKey", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertFalse("Key present in context must not be null", wrapper.isNull("ctxKey"));
        assertTrue("Key present in context must be defined", wrapper.isDefined("ctxKey"));
    }

    @Test
    public void testPropertyReturnsCorrectValueFromLocal() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("key", "localValue");
        context.addSubstitutionProperty("key", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // local container has precedence
        assertEquals("localValue", wrapper.property("key"));
    }

    @Test
    public void testPropertyReturnsCorrectValueFromContextWhenLocalMissing() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        context.addSubstitutionProperty("onlyInContext", "ctxValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertEquals("ctxValue", wrapper.property("onlyInContext"));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenKeyMissing() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertEquals("", wrapper.property("nonExisting"));
    }

    @Test
    public void testPMethodDelegatesToProperty() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("delegated", "valueViaP");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The p() method simply forwards to property()
        assertEquals("valueViaP", wrapper.p("delegated"));
    }

    @Test
    public void testSetPropertyContainersEffectivelyUpdatesLookup() {
        SimplePropertyContainer local1 = new SimplePropertyContainer();
        SimplePropertyContainer context1 = new SimplePropertyContainer();

        local1.addSubstitutionProperty("k", "v1");
        context1.addSubstitutionProperty("k2", "v2");

        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        // first injection
        wrapper.setPropertyContainers(local1, context1);

        assertEquals("v1", wrapper.property("k"));
        assertEquals("v2", wrapper.property("k2"));
        assertTrue(wrapper.isNull("unknown"));

        // second injection with different containers
        SimplePropertyContainer local2 = new SimplePropertyContainer();
        SimplePropertyContainer context2 = new SimplePropertyContainer();

        local2.addSubstitutionProperty("k", "newLocal");
        context2.addSubstitutionProperty("k2", "newContext");

        wrapper.setPropertyContainers(local2, context2);

        // values must reflect the newly set containers
        assertEquals("newLocal", wrapper.property("k"));
        assertEquals("newContext", wrapper.property("k2"));
    }

    @Test
    public void testPropertyLookupRespectsNullKey() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // According to OptionHelper.propertyLookup contract, a null key yields null.
        assertTrue("Null key should be treated as null", wrapper.isNull(null));
        assertFalse("Null key should not be considered defined", wrapper.isDefined(null));
        assertEquals("Empty string expected for null key", "", wrapper.property(null));
    }
}
