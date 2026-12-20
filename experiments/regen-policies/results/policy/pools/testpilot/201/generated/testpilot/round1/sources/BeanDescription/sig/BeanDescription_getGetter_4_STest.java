package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_STest {

    // Simple bean used for testing getter discovery
    public static class TestBean {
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
    public void testGetGetter() {
        BeanDescription bd = new BeanDescription(TestBean.class);

        // Test standard getter
        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for property 'name' should not be null", nameGetter);
        assertEquals("getName", nameGetter.getName());

        // Test boolean getter (isXxx)
        Method activeGetter = bd.getGetter("active");
        assertNotNull("Getter for property 'active' should not be null", activeGetter);
        assertEquals("isActive", activeGetter.getName());

        // Test non‑existent property returns null
        Method missingGetter = bd.getGetter("missing");
        assertNull("Getter for unknown property should be null", missingGetter);
    }
}
