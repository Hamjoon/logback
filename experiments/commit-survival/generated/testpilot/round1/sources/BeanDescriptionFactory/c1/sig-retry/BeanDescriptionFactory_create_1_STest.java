package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.beans.PropertyDescriptor;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_STest {

    // Simple bean used for introspection
    public static class MyBean {
        private String name;
        private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testCreate() throws Exception {
        // BeanDescriptionFactory#create is an instance method, so we need an instance.
        BeanDescriptionFactory factory = new BeanDescriptionFactory();

        // First creation – should return a non‑null description
        Object bd1 = factory.create(MyBean.class);
        assertNotNull("BeanDescription should not be null", bd1);

        // Second creation for the same class – should return the cached instance
        Object bd2 = factory.create(MyBean.class);
        assertSame("BeanDescription should be cached and identical for the same class", bd1, bd2);

        // Verify that the description contains the expected property descriptors
        Method getPropertyDescriptors = bd1.getClass().getMethod("getPropertyDescriptors");
        PropertyDescriptor[] descriptors = (PropertyDescriptor[]) getPropertyDescriptors.invoke(bd1);
        assertNotNull("Property descriptors array must not be null", descriptors);
        assertTrue("At least one property descriptor should be present", descriptors.length > 0);

        boolean hasName = false;
        boolean hasAge = false;
        for (PropertyDescriptor pd : descriptors) {
            String propName = pd.getName();
            if ("name".equals(propName)) {
                hasName = true;
            }
            if ("age".equals(propName)) {
                hasAge = true;
            }
        }
        assertTrue("BeanDescription should contain property 'name'", hasName);
        assertTrue("BeanDescription should contain property 'age'", hasAge);
    }
}
