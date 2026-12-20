package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionFactory_create_1_STest {

    // Simple bean used for the test
    public static class MyBean {
        private String name;
        private int age;

        public MyBean() {}

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }

    @Test
    public void testCreate() {
        // First creation – should return a non‑null description for MyBean
        BeanDescription desc1 = BeanDescriptionFactory.create(MyBean.class);
        assertNotNull("BeanDescription should not be null", desc1);
        assertEquals("Bean class should match", MyBean.class, desc1.getBeanClass());

        // Verify that expected property descriptors are present
        assertNotNull("Property descriptor for 'name' should exist",
                desc1.getPropertyDescriptor("name"));
        assertNotNull("Property descriptor for 'age' should exist",
                desc1.getPropertyDescriptor("age"));

        // Second creation – the factory caches descriptions, so the same instance should be returned
        BeanDescription desc2 = BeanDescriptionFactory.create(MyBean.class);
        assertSame("Factory should return the cached BeanDescription instance", desc1, desc2);
    }
}
