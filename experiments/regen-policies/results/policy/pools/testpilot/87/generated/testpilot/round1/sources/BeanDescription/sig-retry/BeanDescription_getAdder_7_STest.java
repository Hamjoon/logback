package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_STest {

    @Test
    public void testGetAdder() throws Exception {
        // Create a BeanDescription for the test bean.
        // The constructor of BeanDescription requires the bean class and three
        // maps (property, getter, and adder descriptors). For this test we can
        // safely provide empty maps – the implementation will populate the adder
        // map lazily when getAdder is called.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        // 1. Verify that an existing adder is found
        Method adder = bd.getAdder("foo");
        assertNotNull("Adder method should be found for property 'foo'", adder);
        assertEquals("addFoo", adder.getName());

        // 2. Invoke the adder and verify it works as expected
        TestBean bean = new TestBean();
        adder.invoke(bean, "hello");
        assertEquals(1, bean.getFoos().size());
        assertEquals("hello", bean.getFoos().get(0));

        // 3. Verify that a non‑existent property returns null
        Method missing = bd.getAdder("nonexistent");
        assertNull("Adder method should be null for an unknown property", missing);
    }

    // Simple bean used for the test
    public static class TestBean {
        private final List<String> foos = new ArrayList<>();

        public void addFoo(String foo) {
            foos.add(foo);
        }

        public List<String> getFoos() {
            return foos;
        }
    }
}
