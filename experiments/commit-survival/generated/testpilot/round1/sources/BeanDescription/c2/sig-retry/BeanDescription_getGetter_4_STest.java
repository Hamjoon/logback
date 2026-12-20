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

    @Test
    public void testGetGetter() {
        // BeanDescription requires three maps in its public constructor.
        // For the purpose of this test we can safely provide empty maps;
        // the implementation lazily populates them when getters are requested.
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> others = new HashMap<>();

        BeanDescription bd = new BeanDescription(SampleBean.class, getters, setters, others);

        // Existing property with standard "get" prefix
        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for property 'name' should not be null", nameGetter);
        assertEquals("getName", nameGetter.getName());

        // Existing boolean property with "is" prefix
        Method activeGetter = bd.getGetter("active");
        assertNotNull("Getter for boolean property 'active' should not be null", activeGetter);
        assertEquals("isActive", activeGetter.getName());

        // Non‑existent property should yield null
        Method missingGetter = bd.getGetter("missing");
        assertNull("Getter for non‑existent property should be null", missingGetter);
    }
}
