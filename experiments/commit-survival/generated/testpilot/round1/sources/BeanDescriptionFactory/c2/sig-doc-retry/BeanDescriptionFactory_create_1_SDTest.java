package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.beans.PropertyDescriptor;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionFactory_create_1_SDTest {

    /**
     * Simple POJO used for the test. It follows the JavaBeans conventions
     * so that {@link BeanDescriptionFactory#create(Class)} can discover its
     * properties via introspection.
     */
    public static class SimpleBean {
        private String name;
        private int age;

        public SimpleBean() {}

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
        // BeanDescriptionFactory needs a Context instance.
        Context context = new ContextBase();
        BeanDescriptionFactory factory = new BeanDescriptionFactory(context);

        // First creation – should produce a non‑null description with the expected class.
        BeanDescription bd1 = factory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null", bd1);
        assertEquals("Bean class should match the supplied class",
                SimpleBean.class, bd1.getBeanClass());

        // Verify that the property descriptor map contains the expected properties.
        Map<String, PropertyDescriptor> props = bd1.getPropertyDescriptorMap();
        assertNotNull("Property descriptor map must not be null", props);
        assertTrue("Should contain 'name' property", props.containsKey("name"));
        assertTrue("Should contain 'age' property", props.containsKey("age"));

        // Second creation with the same class – the factory is expected to cache
        // the description, therefore the same instance should be returned.
        BeanDescription bd2 = factory.create(SimpleBean.class);
        assertSame("Factory should return the cached BeanDescription instance", bd1, bd2);
    }
}
