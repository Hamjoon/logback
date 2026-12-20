package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_SBTest {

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

        // setters are irrelevant for this test
        public void setName(String name) {
            this.name = name;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Create a BeanDescription for the test bean
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Retrieve the map of property names to getter methods
        Map<String, Method> propertyNameToGetter = beanDescription.getPropertyNameToGetter();

        // Basic sanity checks
        assertNotNull("The map should not be null", propertyNameToGetter);
        assertEquals("The map should contain exactly two entries", 2, propertyNameToGetter.size());

        // Expected getter methods obtained via reflection
        Method expectedNameGetter = TestBean.class.getMethod("getName");
        Method expectedActiveGetter = TestBean.class.getMethod("isActive");

        // Verify that the map contains the correct mappings
        assertSame("Getter for property 'name' should be getName()", expectedNameGetter,
                propertyNameToGetter.get("name"));
        assertSame("Getter for property 'active' should be isActive()", expectedActiveGetter,
                propertyNameToGetter.get("active"));
    }
}
