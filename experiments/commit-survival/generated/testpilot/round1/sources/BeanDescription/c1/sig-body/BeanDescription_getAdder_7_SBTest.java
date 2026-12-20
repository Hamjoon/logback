package ch.qos.logback.core.joran.util.beans;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanDescription_getAdder_7_SBTest {

    // Simple bean with an adder method that follows the Logback naming convention.
    public static class SampleBean {
        private java.util.List<String> items = new java.util.ArrayList<>();

        public void addItem(String item) {
            items.add(item);
        }

        public java.util.List<String> getItems() {
            return items;
        }
    }

    @Test
    public void testGetAdder() {
        // Create a BeanDescription for the SampleBean class.
        BeanDescription bd = new BeanDescription(SampleBean.class);

        // The adder for the property "item" should be the method addItem(String).
        Method adder = bd.getAdder("item");
        assertNotNull("Adder method for property 'item' should not be null", adder);
        assertEquals("addItem", adder.getName());

        // Verify the parameter type matches the expected one.
        Class<?>[] paramTypes = adder.getParameterTypes();
        assertEquals(1, paramTypes.length);
        assertEquals(String.class, paramTypes[0]);

        // Requesting an adder for a non‑existent property should return null.
        assertNull("Adder for unknown property should be null", bd.getAdder("unknown"));
    }
}
