package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

public class BeanDescription_getPropertyNameToAdder_6_STest {

    // Simple bean with two adder methods and one non‑adder method.
    public static class TestBean {
        public void addItem(String item) { /* no‑op */ }
        public void addAnotherItem(int value) { /* no‑op */ }
        public void setFoo(String foo) { /* no‑op */ }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // Create a BeanDescription for the test bean.
        BeanDescription bd = new BeanDescription(TestBean.class);

        // Retrieve the map of property name → adder method.
        Map<String, Method> adderMap = bd.getPropertyNameToAdder();

        // Expected methods obtained via reflection.
        Method addItemMethod = TestBean.class.getMethod("addItem", String.class);
        Method addAnotherItemMethod = TestBean.class.getMethod("addAnotherItem", int.class);

        // Verify the map contains exactly the two adder entries.
        assertEquals("Map should contain exactly two entries", 2, adderMap.size());
        assertTrue("Map should contain key 'item'", adderMap.containsKey("item"));
        assertTrue("Map should contain key 'anotherItem'", adderMap.containsKey("anotherItem"));

        // Verify that the methods associated with the keys are the correct ones.
        assertEquals("Adder for 'item' should be addItem(String)", addItemMethod, adderMap.get("item"));
        assertEquals("Adder for 'anotherItem' should be addAnotherItem(int)", addAnotherItemMethod,
                adderMap.get("anotherItem"));
    }
}
