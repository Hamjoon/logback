package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescription#getSetter(String)}.
 */
public class BeanDescription_getSetter_5_STest {

    // Simple bean used for the test
    public static class SimpleBean {
        private String name;
        private int age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        // note: intentionally no setter for "age" to test the null case
    }

    @Test
    public void testGetSetter() throws Exception {
        // Create a BeanDescription for the test bean
        BeanDescription bd = new BeanDescription(SimpleBean.class);

        // Existing setter: "name"
        Method nameSetter = bd.getSetter("name");
        assertNotNull("Setter for property 'name' should not be null", nameSetter);
        assertEquals("Setter method name should be 'setName'", "setName", nameSetter.getName());
        // Verify the parameter type matches the bean property type
        Class<?>[] paramTypes = nameSetter.getParameterTypes();
        assertEquals("Setter should have exactly one parameter", 1, paramTypes.length);
        assertEquals("Parameter type should be String", String.class, paramTypes[0]);

        // Non‑existent setter: "age" (no setAge method defined)
        Method ageSetter = bd.getSetter("age");
        assertNull("Setter for property 'age' should be null because no setter exists", ageSetter);

        // Null or empty property name should also yield null (defensive check)
        assertNull("Setter for null property name should be null", bd.getSetter(null));
        assertNull("Setter for empty property name should be null", bd.getSetter(""));
    }
}
