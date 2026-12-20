package ch.qos.logback.core.joran.util.beans;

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
        // Obtain the factory instance (create() is an instance method)
        BeanDescriptionFactory factory = BeanDescriptionFactory.getInstance();

        // First creation – should return a non‑null description for MyBean
        BeanDescription desc1 = factory.create(MyBean.class);
        assertNotNull("BeanDescription should not be null", desc1);

        // Second creation – the factory caches descriptions, so the same instance should be returned
        BeanDescription desc2 = factory.create(MyBean.class);
        assertSame("Factory should return the cached BeanDescription instance", desc1, desc2);
    }
}
