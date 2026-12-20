package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_STest {

    // Simple bean with a collection property and a matching adder method.
    public static class TestBean {
        private final List<String> items = new ArrayList<>();

        public List<String> getItems() {
            return items;
        }

        // The adder method that BeanDescription should discover.
        public void addItem(String item) {
            items.add(item);
        }

        // A method that does NOT follow the adder naming convention.
        public void setItem(String item) {
            // no‑op
        }
    }

    @Test
    public void testGetAdder() throws Exception {
        // Use the factory method that performs the necessary introspection.
        BeanDescription bd = BeanDescription.getBeanDescription(TestBean.class);
        TestBean bean = new TestBean();

        // The adder for the collection property "item" should be discovered.
        Method adder = bd.getAdder("item");
        assertNotNull("Adder method should be found for property 'item'", adder);
        assertEquals("addItem", adder.getName());

        // Invoke the discovered adder and verify it modifies the bean as expected.
        adder.invoke(bean, "first");
        assertEquals(1, bean.getItems().size());
        assertEquals("first", bean.getItems().get(0));

        // A non‑existent property should yield a null result.
        assertNull("No adder should be found for unknown property", bd.getAdder("unknown"));
    }
}
