package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_SBTest {

    // Simple bean used for the test – it contains an adder method following the
    // JavaBeans “addX” convention.
    public static class TestBean {
        private List<String> items = new ArrayList<>();

        public void addItem(String item) {
            items.add(item);
        }

        public List<String> getItems() {
            return items;
        }

        public void setItems(List<String> items) {
            this.items = items;
        }
    }

    @Test
    public void testGetAdder() {
        // Create a BeanDescription for the test bean.
        BeanDescription beanDesc = new BeanDescription(TestBean.class);

        // The adder method for the property "item" should be discovered.
        Method adderMethod = beanDesc.getAdder("item");
        assertNotNull("Adder method for property 'item' should not be null", adderMethod);
        assertEquals("addItem", adderMethod.getName());

        // Verify the signature – it must accept a single argument of type String.
        Class<?>[] paramTypes = adderMethod.getParameterTypes();
        assertEquals("Adder should have exactly one parameter", 1, paramTypes.length);
        assertEquals("Adder parameter type should be String", String.class, paramTypes[0]);

        // Asking for a non‑existent adder should return null.
        assertNull("Non‑existent property should yield null adder", beanDesc.getAdder("nonexistent"));
    }
}
