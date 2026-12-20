package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String name;
        private boolean active;
        private int value;

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        public int getValue() {
            return value;
        }

        // Not a getter (different signature) – should be ignored
        public void getIgnored(String param) { }

        // Not a getter (no "get"/"is" prefix) – should be ignored
        public String fetchSomething() {
            return "something";
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // -----------------------------------------------------------------
        // Build the maps required by the BeanDescription constructor.
        // Only the property‑name‑to‑getter map is relevant for this test;
        // the setter and adder maps can be empty.
        // -----------------------------------------------------------------
        Map<String, Method> propertyNameToGetter = new HashMap<>();
        propertyNameToGetter.put("name", TestBean.class.getMethod("getName"));
        propertyNameToGetter.put("active", TestBean.class.getMethod("isActive"));
        propertyNameToGetter.put("value", TestBean.class.getMethod("getValue"));

        Map<String, Method> propertyNameToSetter = new HashMap<>(); // not used in this test
        Map<String, Method> propertyNameToAdder = new HashMap<>();  // not used in this test

        // Create the BeanDescription instance using the constructor that matches the
        // library's API (Class + three maps).
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                propertyNameToGetter,
                propertyNameToSetter,
                propertyNameToAdder
        );

        // Act: retrieve the property‑name‑to‑getter map from the BeanDescription
        Map<String, Method> propertyToGetter = beanDescription.getPropertyNameToGetter();

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        // The map should contain exactly the three expected getters.
        assertEquals("Unexpected number of getters discovered", 3, propertyToGetter.size());

        // Expected getter methods (cached for readability)
        Method expectedGetName = TestBean.class.getMethod("getName");
        Method expectedIsActive = TestBean.class.getMethod("isActive");
        Method expectedGetValue = TestBean.class.getMethod("getValue");

        // Verify each property name maps to the correct Method instance
        assertSame("Getter for property 'name' is incorrect", expectedGetName,
                propertyToGetter.get("name"));
        assertSame("Getter for property 'active' is incorrect", expectedIsActive,
                propertyToGetter.get("active"));
        assertSame("Getter for property 'value' is incorrect", expectedGetValue,
                propertyToGetter.get("value"));

        // Ensure non‑getter methods are not present
        assertFalse("Non‑getter method 'getIgnored' should not be present",
                propertyToGetter.containsKey("ignored"));
        assertFalse("Non‑getter method 'fetchSomething' should not be present",
                propertyToGetter.containsKey("something"));
    }
}
