package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testGetGetter() {
        // Create a BeanDescription for the test bean class
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Verify getter for a standard property
        Method nameGetter = beanDescription.getGetter("name");
        assertNotNull("Getter for property 'name' should not be null", nameGetter);
        assertEquals("Getter method name for property 'name' should be 'getName'",
                "getName", nameGetter.getName());

        // Verify getter for a boolean property (isXxx convention)
        Method activeGetter = beanDescription.getGetter("active");
        assertNotNull("Getter for property 'active' should not be null", activeGetter);
        assertEquals("Getter method name for property 'active' should be 'isActive'",
                "isActive", activeGetter.getName());

        // Verify that a non‑existent property returns null
        Method missingGetter = beanDescription.getGetter("missing");
        assertNull("Getter for an unknown property should be null", missingGetter);
    }
}
