package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyWrapperForScriptsTest {

    private PropertyWrapperForScripts wrapper;
    private SimplePropertyContainer localContainer;
    private SimplePropertyContainer contextContainer;

    /** Simple concrete implementation of {@link PropertyContainer} used only for testing. */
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
                map.put(name, props.getProperty(name));
            }
        }
    }

    @Before
    public void setUp() {
        wrapper = new PropertyWrapperForScripts();
        localContainer = new SimplePropertyContainer();
        contextContainer = new SimplePropertyContainer();
        wrapper.setPropertyContainers(localContainer, contextContainer);
    }

    @Test
    public void testSetPropertyContainers_assignsContainers() {
        // Create fresh containers and set them
        SimplePropertyContainer newLocal = new SimplePropertyContainer();
        SimplePropertyContainer newContext = new SimplePropertyContainer();

        wrapper.setPropertyContainers(newLocal, newContext);
        // after setting, a defined key in the new local container must be found
        newLocal.addSubstitutionProperty("foo", "bar");
        assertTrue(wrapper.isDefined("foo"));
        assertEquals("bar", wrapper.property("foo"));
    }

    @Test
    public void testIsNull_whenKeyUndefined_returnsTrue() {
        assertTrue("Undefined key should be reported as null", wrapper.isNull("nonexistent"));
    }

    @Test
    public void testIsNull_whenKeyDefined_returnsFalse() {
        localContainer.addSubstitutionProperty("present", "value");
        assertFalse("Defined key should not be reported as null", wrapper.isNull("present"));
    }

    @Test
    public void testIsDefined_whenKeyDefined_returnsTrue() {
        contextContainer.addSubstitutionProperty("ctxKey", "ctxValue");
        assertTrue("Key defined in context should be reported as defined", wrapper.isDefined("ctxKey"));
    }

    @Test
    public void testIsDefined_whenKeyUndefined_returnsFalse() {
        assertFalse("Undefined key should not be reported as defined", wrapper.isDefined("missing"));
    }

    @Test
    public void testProperty_returnsValue_whenDefined() {
        localContainer.addSubstitutionProperty("myKey", "myValue");
        assertEquals("myValue", wrapper.property("myKey"));
    }

    @Test
    public void testProperty_returnsEmptyString_whenUndefined() {
        assertEquals("Undefined key must yield empty string", "", wrapper.property("unknown"));
    }

    @Test
    public void testProperty_returnsEmptyString_whenValueIsEmpty() {
        // Empty string is a legitimate value – the method should return it unchanged.
        contextContainer.addSubstitutionProperty("emptyKey", "");
        assertEquals("Empty string value should be returned as empty string", "", wrapper.property("emptyKey"));
    }

    @Test
    public void testP_delegatesToProperty() {
        localContainer.addSubstitutionProperty("delegated", "yes");
        assertEquals("p() should delegate to property()", wrapper.property("delegated"), wrapper.p("delegated"));
    }

    @Test
    public void testBehaviorWhenContainersNotSet() {
        // Create a fresh wrapper without calling setPropertyContainers()
        PropertyWrapperForScripts noContainers = new PropertyWrapperForScripts();

        // According to the implementation, null containers are passed to OptionHelper;
        // OptionHelper.propertyLookup returns null for unknown keys, so the wrapper should behave as if the key is missing.
        assertTrue(noContainers.isNull("anyKey"));
        assertFalse(noContainers.isDefined("anyKey"));
        assertEquals("", noContainers.property("anyKey"));
    }
}
