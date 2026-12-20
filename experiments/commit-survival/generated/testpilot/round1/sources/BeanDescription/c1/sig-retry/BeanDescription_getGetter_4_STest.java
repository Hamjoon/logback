package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_STest {

    // Simple bean used for testing getter discovery
    public static class SampleBean {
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

    /**
     * Build the getter map that {@link BeanDescription} expects.
     */
    private static Map<String, Method> buildGetterMap(Class<?> beanClass) {
        Map<String, Method> getters = new HashMap<>();
        for (Method m : beanClass.getMethods()) {
            // only consider no‑arg methods
            if (m.getParameterCount() != 0) {
                continue;
            }

            String name = m.getName();

            // standard "getXxx" getter (ignore getClass())
            if (name.startsWith("get") && name.length() > 3 && !"getClass".equals(name)) {
                String prop = Character.toLowerCase(name.charAt(3)) + name.substring(4);
                getters.put(prop, m);
                continue;
            }

            // boolean "isXxx" getter
            if (name.startsWith("is") && name.length() > 2 &&
                (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) {
                String prop = Character.toLowerCase(name.charAt(2)) + name.substring(3);
                getters.put(prop, m);
            }
        }
        return getters;
    }

    @Test
    public void testGetGetter() {
        // Build the maps required by the BeanDescription constructor
        Map<String, Method> getters = buildGetterMap(SampleBean.class);
        Map<String, Method> setters = new HashMap<>();          // not needed for this test
        Map<String, Method> other   = new HashMap<>();          // not needed for this test

        BeanDescription bd = new BeanDescription(SampleBean.class, getters, setters, other);

        // Existing property with standard "get" prefix
        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for 'name' should not be null", nameGetter);
        assertEquals("Getter method name for 'name' should be 'getName'", "getName", nameGetter.getName());

        // Existing boolean property with "is" prefix
        Method activeGetter = bd.getGetter("active");
        assertNotNull("Getter for 'active' should not be null", activeGetter);
        assertEquals("Getter method name for 'active' should be 'isActive'", "isActive", activeGetter.getName());

        // Non‑existent property should return null
        Method missingGetter = bd.getGetter("missing");
        assertNull("Getter for non‑existent property should be null", missingGetter);
    }
}
