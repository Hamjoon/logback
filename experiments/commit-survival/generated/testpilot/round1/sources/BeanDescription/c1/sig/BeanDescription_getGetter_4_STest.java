package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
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
        BeanDescription bd = new BeanDescription(SampleBean.class);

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
