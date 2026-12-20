package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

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
        // Arrange: create a BeanDescription for the TestBean class
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Act: retrieve the property‑name‑to‑getter map
        Map<String, Method> propertyToGetter = beanDescription.getPropertyNameToGetter();

        // Assert: the map contains exactly the expected entries
        assertEquals("Unexpected number of getters discovered", 3, propertyToGetter.size());

        // Expected getter methods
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
