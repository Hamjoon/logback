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

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        // Not a getter (different signature) – should be ignored
        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetPropertyNameToGetter() {
        // Arrange: create a BeanDescription for the test bean class.
        // The current BeanDescription constructor requires the bean class plus three
        // maps (getter, setter, field). Passing null for the maps lets the
        // implementation lazily initialise them.
        BeanDescription beanDescription = new BeanDescription(TestBean.class, null, null, null);

        // Act: retrieve the property‑name‑to‑getter map
        Map<String, Method> propertyNameToGetter = beanDescription.getPropertyNameToGetter();

        // Assert: map is not null and contains the expected entries
        assertNotNull("The map should not be null", propertyNameToGetter);
        // The bean has two getters: getName() and isActive()
        assertEquals("Unexpected number of getters discovered", 2, propertyNameToGetter.size());

        // Verify the 'name' property maps to getName()
        Method nameGetter = propertyNameToGetter.get("name");
        assertNotNull("Getter for property 'name' should be present", nameGetter);
        assertEquals("Getter method name for 'name' is incorrect", "getName", nameGetter.getName());

        // Verify the 'active' property maps to isActive()
        Method activeGetter = propertyNameToGetter.get("active");
        assertNotNull("Getter for property 'active' should be present", activeGetter);
        assertEquals("Getter method name for 'active' is incorrect", "isActive", activeGetter.getName());
    }
}
