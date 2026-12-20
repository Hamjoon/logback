package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_STest {

    // A simple bean used for introspection in the test.
    public static class TestBean {
        private String foo;
        private int bar;
        private boolean active;

        public String getFoo() {
            return foo;
        }

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public int getBar() {
            return bar;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Boolean property with both is/get and setter
        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        // Not a setter – should be ignored
        public void notASetter() {
        }

        // Setter with non‑standard name – should be ignored because it does not start with "set"
        public void configureSomething(String s) {
        }
    }

    @Test
    public void testGetPropertyNameToSetter() {
        // Create a BeanDescription for the TestBean class.
        // The constructor requires three mutable maps that BeanDescription will populate.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                new HashMap<>(), // property name -> getter (unused in this test)
                new HashMap<>(), // property name -> setter (populated by BeanDescription)
                new HashMap<>()  // property name -> adder (unused in this test)
        );

        // Retrieve the map of property names to setter methods
        Map<String, Method> propToSetter = bd.getPropertyNameToSetter();

        // Verify that the map contains exactly the three expected properties
        assertEquals("Expected exactly three setter entries", 3, propToSetter.size());
        assertTrue("Map should contain property 'foo'", propToSetter.containsKey("foo"));
        assertTrue("Map should contain property 'bar'", propToSetter.containsKey("bar"));
        assertTrue("Map should contain property 'active'", propToSetter.containsKey("active"));

        // Verify that each entry points to the correct Method instance
        Method fooSetter = propToSetter.get("foo");
        assertNotNull("Setter for 'foo' should not be null", fooSetter);
        assertEquals("Setter method name for 'foo' should be setFoo", "setFoo", fooSetter.getName());
        assertEquals("Setter for 'foo' should accept a single String argument",
                String.class, fooSetter.getParameterTypes()[0]);

        Method barSetter = propToSetter.get("bar");
        assertNotNull("Setter for 'bar' should not be null", barSetter);
        assertEquals("Setter method name for 'bar' should be setBar", "setBar", barSetter.getName());
        assertEquals("Setter for 'bar' should accept a single int argument",
                int.class, barSetter.getParameterTypes()[0]);

        Method activeSetter = propToSetter.get("active");
        assertNotNull("Setter for 'active' should not be null", activeSetter);
        assertEquals("Setter method name for 'active' should be setActive", "setActive", activeSetter.getName());
        assertEquals("Setter for 'active' should accept a single boolean argument",
                boolean.class, activeSetter.getParameterTypes()[0]);

        // Ensure that non‑setter methods are not present in the map
        assertFalse("Map should not contain a key for 'notASetter'",
                propToSetter.containsKey("notASetter"));
        assertFalse("Map should not contain a key for 'configureSomething'",
                propToSetter.containsKey("configureSomething"));
    }
}
