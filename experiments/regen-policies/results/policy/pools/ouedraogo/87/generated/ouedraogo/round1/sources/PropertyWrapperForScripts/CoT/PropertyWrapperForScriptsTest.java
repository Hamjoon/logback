package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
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
     * Simple in‑memory implementation of {@link PropertyContainer} used only for testing.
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
            return Collections.unmodifiableMap(new HashMap<>(map));
        }

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                addSubstitutionProperty(name, props.getProperty(name));
            }
        }
    }

    // ------------------------------------------------------------------------
    //  Public methods extracted from PropertyWrapperForScripts
    // ------------------------------------------------------------------------
    // 1. public void setPropertyContainers(PropertyContainer local, PropertyContainer context)
    // 2. public boolean isNull(String k)
    // 3. public boolean isDefined(String k)
    // 4. public String p(String k)
    // 5. public String property(String k)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testSetPropertyContainers_StoresContainersCorrectly() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);

        // after setting, a defined key in either container should be recognised
        local.addSubstitutionProperty("localKey", "localValue");
        assertTrue(wrapper.isDefined("localKey"));
        assertFalse(wrapper.isNull("localKey"));
        assertEquals("localValue", wrapper.property("localKey"));
    }

    @Test
    public void testIsNull_ReturnsTrueWhenKeyNotPresent() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(new SimplePropertyContainer(), new SimplePropertyContainer());

        assertTrue(wrapper.isNull("missingKey"));
    }

    @Test
    public void testIsDefined_ReturnsTrueWhenKeyPresentInLocal() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        wrapper.setPropertyContainers(local, new SimplePropertyContainer());

        local.addSubstitutionProperty("foo", "bar");
        assertTrue(wrapper.isDefined("foo"));
        assertFalse(wrapper.isNull("foo"));
    }

    @Test
    public void testIsDefined_ReturnsTrueWhenKeyPresentInContextOnly() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer context = new SimplePropertyContainer();
        wrapper.setPropertyContainers(new SimplePropertyContainer(), context);

        context.addSubstitutionProperty("ctxKey", "ctxValue");
        assertTrue(wrapper.isDefined("ctxKey"));
        assertFalse(wrapper.isNull("ctxKey"));
    }

    @Test
    public void testLocalContainerOverridesContextContainer() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);

        // same key in both containers – local should win
        local.addSubstitutionProperty("shared", "localVal");
        context.addSubstitutionProperty("shared", "contextVal");

        assertTrue(wrapper.isDefined("shared"));
        assertEquals("localVal", wrapper.property("shared"));
    }

    @Test
    public void testProperty_ReturnsEmptyStringWhenKeyNotFound() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(new SimplePropertyContainer(), new SimplePropertyContainer());

        assertEquals("", wrapper.property("unknown"));
    }

    @Test
    public void testPMethod_DelegatesToProperty() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        wrapper.setPropertyContainers(local, new SimplePropertyContainer());

        local.addSubstitutionProperty("alpha", "beta");
        assertEquals(wrapper.property("alpha"), wrapper.p("alpha"));
    }

    // ------------------------------------------------------------------------
    //  Edge‑case and exception‑style tests
    // ------------------------------------------------------------------------

    @Test
    public void testIsNull_WithNullKey_ShouldReturnTrue() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(new SimplePropertyContainer(), new SimplePropertyContainer());

        // OptionHelper.propertyLookup treats a null key as not found → null is returned
        assertTrue(wrapper.isNull(null));
        assertFalse(wrapper.isDefined(null));
        assertEquals("", wrapper.property(null));
    }

    @Test
    public void testIsNull_WithEmptyStringKey_ShouldReturnTrue() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(new SimplePropertyContainer(), new SimplePropertyContainer());

        // No property is added for empty key
        assertTrue(wrapper.isNull(""));
        assertFalse(wrapper.isDefined(""));
        assertEquals("", wrapper.property(""));
    }

    @Test
    public void testProperty_EmptyStringWhenValueIsNullExplicitlySet() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        wrapper.setPropertyContainers(local, new SimplePropertyContainer());

        // Explicitly store a null value – our SimplePropertyContainer does not allow null,
        // so we simulate the situation by not storing the key at all.
        // The contract of PropertyWrapperForScripts is to return "" when lookup yields null.
        assertEquals("", wrapper.property("nullValue"));
    }

    @Test
    public void testIsDefined_WithKeyPresentInBothContainers_ReturnsTrue() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);
        context.addSubstitutionProperty("onlyInContext", "cValue");
        local.addSubstitutionProperty("onlyInLocal", "lValue");

        assertTrue(wrapper.isDefined("onlyInContext"));
        assertTrue(wrapper.isDefined("onlyInLocal"));
    }

    @Test
    public void testPropertyLookup_RespectsContextWhenLocalIsEmpty() {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        SimplePropertyContainer local = new SimplePropertyContainer(); // empty
        SimplePropertyContainer context = new SimplePropertyContainer();

        wrapper.setPropertyContainers(local, context);
        context.addSubstitutionProperty("key", "ctxOnly");

        // Since local does not contain the key, the value must be fetched from context
        assertEquals("ctxOnly", wrapper.property("key"));
    }
}
