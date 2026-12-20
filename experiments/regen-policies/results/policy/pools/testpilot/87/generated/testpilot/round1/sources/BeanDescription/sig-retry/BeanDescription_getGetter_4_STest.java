package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_STest {

    // Simple bean used for the test
    public static class SampleBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testGetGetter() throws Exception {
        // BeanDescription now requires the three maps (getters, setters, property descriptors)
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> propertyDescriptors = new HashMap<>();

        BeanDescription bd = new BeanDescription(SampleBean.class, getters, setters, propertyDescriptors);

        // getter for a standard property
        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for 'name' should not be null", nameGetter);
        assertEquals("Expected getter method name for 'name' is getName",
                "getName", nameGetter.getName());

        // getter for a boolean property (isXxx convention)
        Method activeGetter = bd.getGetter("active");
        assertNotNull("Getter for 'active' should not be null", activeGetter);
        assertEquals("Expected getter method name for 'active' is isActive",
                "isActive", activeGetter.getName());

        // non‑existent property should return null
        Method missingGetter = bd.getGetter("missing");
        assertNull("Getter for a non‑existent property should be null", missingGetter);
    }
}
